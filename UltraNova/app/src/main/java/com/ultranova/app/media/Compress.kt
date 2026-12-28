package com.ultranova.app.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.exifinterface.media.ExifInterface
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.ultranova.app.Config
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.min

class CompressException(message: String) : Exception(message)

/** Same idea as the website: hard 10 MB limit, everything is re-encoded as small as possible. */
object Compress {

    // ---------------- photos: max 1280 px, WebP ----------------
    suspend fun image(ctx: Context, uri: Uri, onProgress: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        onProgress(0.1f)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw CompressException("Cannot read image")
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > 2560) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        var bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: throw CompressException("Cannot decode image")

        // respect EXIF orientation
        val rotation = try {
            ctx.contentResolver.openInputStream(uri)?.use { s ->
                when (ExifInterface(s).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (e: Exception) { 0f }
        if (rotation != 0f) {
            val m = Matrix().apply { postRotate(rotation) }
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        }

        val out = File(ctx.cacheDir, "img_${System.currentTimeMillis()}.webp")
        val tiers = listOf(1280 to 62, 1080 to 50, 900 to 40, 720 to 35)
        for ((i, t) in tiers.withIndex()) {
            val scale = min(1f, t.first.toFloat() / max(bmp.width, bmp.height))
            val scaled = if (scale < 1f)
                Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true)
            else bmp
            FileOutputStream(out).use { scaled.compress(webp(), t.second, it) }
            onProgress(0.3f + 0.7f * (i + 1) / tiers.size)
            if (out.length() <= Config.MAX_UPLOAD_BYTES) break
        }
        if (out.length() > Config.MAX_UPLOAD_BYTES) throw CompressException("too_big_out")
        onProgress(1f)
        out
    }

    @Suppress("DEPRECATION")
    private fun webp(): Bitmap.CompressFormat =
        if (Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP

    // ---------------- videos: H.264, <= 720p, <= 0.9 Mbit/s, retried smaller until <= 10 MB ----------------
    suspend fun video(ctx: Context, uri: Uri, onProgress: (Float) -> Unit): File {
        var durMs = 0L
        var shortSide = 720
        var tallness = 1f // height / short side, above 1 for portrait video
        withContext(Dispatchers.IO) {
            val r = MediaMetadataRetriever()
            try {
                r.setDataSource(ctx, uri)
                durMs = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                val w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                val h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                if (w > 0 && h > 0) {
                    shortSide = min(w, h)
                    val rot = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                    val shownH = if (rot == 90 || rot == 270) w else h
                    tallness = shownH.toFloat() / shortSide
                }
            } finally {
                r.release()
            }
        }
        if (durMs <= 0L) throw CompressException("Cannot read video")
        if (durMs > 5 * 60 * 1000L) throw CompressException("Video is longer than 5 minutes")
        val durSec = max(1L, durMs / 1000L)
        val vbr = ((Config.MAX_UPLOAD_BYTES * 8 * 0.85) / durSec - 48_000).toInt().coerceIn(120_000, 900_000)

        val out = File(ctx.cacheDir, "vid_${System.currentTimeMillis()}.mp4")
        val factors = listOf(1.0, 0.65, 0.4)
        for ((i, f) in factors.withIndex()) {
            val bitrate = max(100_000, (vbr * f).toInt())
            val target = when {
                bitrate >= 700_000 -> 720
                bitrate >= 400_000 -> 540
                bitrate >= 220_000 -> 480
                else -> 360
            }
            if (out.exists()) out.delete()
            val base = i.toFloat() / factors.size
            withContext(Dispatchers.Main) {
                val height = (min(target, shortSide) * max(1f, tallness)).toInt() / 2 * 2
                transformOnce(ctx, uri, out, bitrate, height) { p ->
                    onProgress(base + p / factors.size)
                }
            }
            if (out.length() <= Config.MAX_UPLOAD_BYTES) {
                onProgress(1f)
                return out
            }
        }
        throw CompressException("too_big_out")
    }

    var music: Uri? = null
    var trimStartMs = 0L
    var trimEndMs = 0L // 0 = to the end

    private suspend fun transformOnce(
        ctx: Context, uri: Uri, out: File, bitrate: Int, height: Int, onProgress: (Float) -> Unit
    ): Unit = suspendCancellableCoroutine { cont ->
        val encoder = DefaultEncoderFactory.Builder(ctx)
            .setRequestedVideoEncoderSettings(VideoEncoderSettings.Builder().setBitrate(bitrate).build())
            .build()
        val handler = Handler(Looper.getMainLooper())
        val holder = ProgressHolder()
        lateinit var transformer: Transformer
        val poll = object : Runnable {
            override fun run() {
                if (!cont.isActive) return
                val state = transformer.getProgress(holder)
                if (state != Transformer.PROGRESS_STATE_NOT_STARTED) onProgress(holder.progress / 100f)
                handler.postDelayed(this, 300)
            }
        }
        transformer = Transformer.Builder(ctx)
            .setVideoMimeType(MimeTypes.VIDEO_H264)
            .setAudioMimeType(MimeTypes.AUDIO_AAC)
            .setEncoderFactory(encoder)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    handler.removeCallbacks(poll)
                    if (cont.isActive) cont.resume(Unit)
                }

                override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                    handler.removeCallbacks(poll)
                    if (cont.isActive) cont.resumeWithException(exportException)
                }
            })
            .build()
        val track = music
        val clip = MediaItem.ClippingConfiguration.Builder().setStartPositionMs(trimStartMs)
        if (trimEndMs > trimStartMs) clip.setEndPositionMs(trimEndMs)
        val item = EditedMediaItem.Builder(MediaItem.Builder().setUri(uri).setClippingConfiguration(clip.build()).build())
            .setRemoveAudio(track != null)
            .setEffects(Effects(emptyList<AudioProcessor>(), listOf<Effect>(Presentation.createForHeight(height))))
            .build()
        if (track == null) transformer.start(item, out.absolutePath)
        else {
            // the chosen mp3 replaces the sound, loops to the video length and is re-encoded to AAC
            val sound = EditedMediaItem.Builder(MediaItem.fromUri(track)).build()
            transformer.start(
                Composition.Builder(EditedMediaItemSequence(listOf(item)), EditedMediaItemSequence(listOf(sound), true)).build(),
                out.absolutePath
            )
        }
        handler.postDelayed(poll, 300)
        cont.invokeOnCancellation {
            handler.removeCallbacks(poll)
            handler.post { transformer.cancel() }
        }
    }
}
