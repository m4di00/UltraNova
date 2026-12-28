package com.ultranova.app.data

import android.content.Context
import android.content.SharedPreferences
import com.ultranova.app.Config
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer
import okio.BufferedSink
import okio.source
import org.json.JSONArray
import org.json.JSONObject

// ======================================================================
// Store.kt
// ======================================================================
/** Tiny SharedPreferences wrapper (session, language, design, daily bonus ...). */
object Store {
    private lateinit var sp: SharedPreferences

    fun init(ctx: Context) {
        sp = ctx.applicationContext.getSharedPreferences("ultranova", Context.MODE_PRIVATE)
    }

    fun str(key: String, def: String = ""): String = sp.getString(key, def) ?: def
    fun long(key: String, def: Long = 0L): Long = sp.getLong(key, def)
    fun bool(key: String, def: Boolean): Boolean = sp.getBoolean(key, def)
    fun int(key: String, def: Int = 0): Int = sp.getInt(key, def)

    fun put(key: String, value: String) = sp.edit().putString(key, value).apply()
    fun put(key: String, value: Long) = sp.edit().putLong(key, value).apply()
    fun put(key: String, value: Boolean) = sp.edit().putBoolean(key, value).apply()
    fun put(key: String, value: Int) = sp.edit().putInt(key, value).apply()
    fun remove(vararg keys: String) {
        val e = sp.edit()
        keys.forEach { e.remove(it) }
        e.apply()
    }
}

// ======================================================================
// Models.kt
// ======================================================================
fun JSONObject.str(key: String): String = if (isNull(key)) "" else optString(key, "")
fun JSONObject.int(key: String): Int = if (isNull(key)) 0 else optInt(key, 0)

private val PHOTO_RE = Regex("""\.(webp|jpe?g|png|gif|avif)(\?|$)""", RegexOption.IGNORE_CASE)

data class Video(
    val id: String,
    val url: String,
    val userId: String,
    val username: String,
    val email: String,
    val caption: String,
    val mod: String,
    val likes: Int,
    val comments: Int
) {
    val isPhoto: Boolean get() = PHOTO_RE.containsMatchIn(url)
}

fun JSONObject.toVideo() = Video(
    id = str("id"), url = str("url"), userId = str("user_id"), username = str("username"),
    email = str("user_email"), caption = str("caption"), mod = str("mod_status"),
    likes = int("likes_count"), comments = int("comments_count")
)

fun JSONArray.toVideos(): List<Video> = (0 until length()).map { getJSONObject(it).toVideo() }

data class Comment(
    val id: String, val userId: String, val username: String, val text: String, val isGift: Boolean
)

fun JSONObject.toComment() = Comment(
    id = str("id"), userId = str("user_id"), username = str("username"),
    text = str("text"), isGift = optBoolean("is_gift", false)
)

data class Me(
    val id: String,
    val email: String,
    val name: String,
    val avatar: String?,
    val coins: Int,
    val verified: Boolean
)

data class Gift(val emoji: String, val nameKey: String, val price: Int)

val GIFTS = listOf(
    Gift("🌹", "gift_rose", 10), Gift("❤️", "gift_heart", 25), Gift("🚀", "gift_rocket", 50),
    Gift("💎", "gift_diamond", 100), Gift("👑", "gift_crown", 250), Gift("🦄", "gift_unicorn", 500)
)

val AVATARS = listOf(
    "😀", "😎", "🤩", "🥳", "😈", "👻", "🤖", "👽", "🦊", "🐱", "🐼", "🦁",
    "🐸", "🐵", "🦄", "🐲", "🔥", "⚡", "🌈", "🍕", "🎮", "🎧", "🚀", "💎"
)

// ======================================================================
// I18n.kt
// ======================================================================
/** Translations exported from the website (assets/i18n.json). Fallback chain: language -> English -> Russian. */
object I18n {
    private var data: Map<String, Map<String, String>> = emptyMap()
    var langs: List<Pair<String, String>> = emptyList()
        private set

    fun load(ctx: Context) {
        val text = ctx.assets.open("i18n.json").bufferedReader().use { it.readText() }
        val root = JSONObject(text)
        val map = HashMap<String, Map<String, String>>()
        val it = root.keys()
        while (it.hasNext()) {
            val code = it.next()
            if (code == "_langs") continue
            val obj = root.getJSONObject(code)
            val m = HashMap<String, String>()
            val ks = obj.keys()
            while (ks.hasNext()) {
                val k = ks.next()
                m[k] = obj.getString(k)
            }
            map[code] = m
        }
        data = map
        val arr = root.getJSONArray("_langs")
        langs = (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            o.getString("code") to o.getString("name")
        }
    }

    fun t(lang: String, key: String): String =
        data[lang]?.get(key) ?: data["en"]?.get(key) ?: data["ru"]?.get(key) ?: key
}

// ======================================================================
// Api.kt
// ======================================================================
class ApiException(message: String, val code: Int = 0) : Exception(message)

data class Resp(val code: Int, val body: String) {
    val ok: Boolean get() = code in 200..299
}

/** Minimal Supabase client: Auth + PostgREST + RPC + Storage over plain HTTPS. */
object Supa {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(180, TimeUnit.SECONDS)
        .build()
    private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()
    private val mutex = Mutex()

    @Volatile var accessToken: String? = null
    @Volatile var refreshToken: String? = null
    @Volatile var expiresAt: Long = 0L
    @Volatile var userId: String? = null
    @Volatile var email: String = ""

    // ---------- session persistence ----------
    fun restore() {
        accessToken = Store.str("access").ifEmpty { null }
        refreshToken = Store.str("refresh").ifEmpty { null }
        expiresAt = Store.long("expires")
        userId = Store.str("uid").ifEmpty { null }
        email = Store.str("email")
    }

    private fun save() {
        Store.put("access", accessToken ?: "")
        Store.put("refresh", refreshToken ?: "")
        Store.put("expires", expiresAt)
        Store.put("uid", userId ?: "")
        Store.put("email", email)
    }

    fun clear() {
        accessToken = null; refreshToken = null; expiresAt = 0; userId = null; email = ""
        Store.remove("access", "refresh", "expires", "uid", "email")
    }

    val loggedIn: Boolean get() = userId != null && refreshToken != null

    suspend fun acceptTokens(access: String, refresh: String) {
        accessToken = access
        refreshToken = refresh
        expiresAt = System.currentTimeMillis() / 1000 + 3000
        val u = JSONObject(check(exec(request("/auth/v1/user", "GET", null))).body)
        userId = u.str("id")
        email = u.str("email")
        save()
    }

    private fun applySession(j: JSONObject) {
        accessToken = j.getString("access_token")
        refreshToken = j.str("refresh_token").ifEmpty { refreshToken }
        expiresAt = System.currentTimeMillis() / 1000 + j.optLong("expires_in", 3600L)
        val u = j.optJSONObject("user")
        if (u != null) {
            userId = u.str("id")
            email = u.str("email")
        }
        save()
    }

    // ---------- low level ----------
    private fun request(
        path: String, method: String, body: String? = null,
        extra: Map<String, String> = emptyMap(), withToken: Boolean = true
    ): Request {
        val b = Request.Builder().url(Config.SUPABASE_URL + path).addHeader("apikey", Config.SUPABASE_KEY)
        if (withToken) accessToken?.let { b.addHeader("Authorization", "Bearer $it") }
        extra.forEach { (k, v) -> b.addHeader(k, v) }
        val rb: RequestBody? = when {
            body != null -> body.toRequestBody(JSON_TYPE)
            method == "GET" || method == "DELETE" || method == "HEAD" -> null
            else -> "".toRequestBody(JSON_TYPE)
        }
        b.method(method, rb)
        return b.build()
    }

    private suspend fun exec(req: Request): Resp = withContext(Dispatchers.IO) {
        client.newCall(req).execute().use { r -> Resp(r.code, r.body?.string().orEmpty()) }
    }

    private fun message(r: Resp): String = try {
        val j = JSONObject(r.body)
        listOf("message", "msg", "error_description", "error", "hint")
            .map { j.str(it) }.firstOrNull { it.isNotEmpty() } ?: "HTTP ${r.code}"
    } catch (e: Exception) {
        r.body.ifEmpty { "HTTP ${r.code}" }
    }

    private fun check(r: Resp): Resp {
        if (!r.ok) throw ApiException(message(r), r.code)
        return r
    }

    private suspend fun ensureFresh() {
        if (refreshToken != null && System.currentTimeMillis() / 1000 > expiresAt - 60) refresh()
    }

    suspend fun refresh(): Boolean = mutex.withLock {
        val rt = refreshToken ?: return@withLock false
        val r = exec(
            request(
                "/auth/v1/token?grant_type=refresh_token", "POST",
                JSONObject().put("refresh_token", rt).toString(), withToken = false
            )
        )
        if (!r.ok) {
            if (r.code in 400..403) clear()
            return@withLock false
        }
        applySession(JSONObject(r.body))
        true
    }

    // ---------- auth ----------
    suspend fun signIn(email: String, password: String) {
        val body = JSONObject().put("email", email).put("password", password).toString()
        val r = check(exec(request("/auth/v1/token?grant_type=password", "POST", body, withToken = false)))
        applySession(JSONObject(r.body))
    }

    /** @return true when the sign-up already returned a session. */
    suspend fun signUp(email: String, password: String, name: String): Boolean {
        val body = JSONObject().put("email", email).put("password", password)
            .put("data", JSONObject().put("name", name)).toString()
        val r = check(exec(request("/auth/v1/signup", "POST", body, withToken = false)))
        val j = JSONObject(r.body)
        if (j.has("access_token")) {
            applySession(j)
            return true
        }
        return false
    }

    suspend fun updatePassword(password: String) {
        ensureFresh()
        check(exec(request("/auth/v1/user", "PUT", JSONObject().put("password", password).toString())))
    }

    // ---------- PostgREST ----------
    suspend fun select(table: String, query: String): JSONArray {
        ensureFresh()
        return JSONArray(check(exec(request("/rest/v1/$table?$query", "GET"))).body)
    }

    suspend fun insert(table: String, row: JSONObject) {
        ensureFresh()
        check(exec(request("/rest/v1/$table", "POST", row.toString(), mapOf("Prefer" to "return=minimal"))))
    }

    suspend fun update(table: String, filter: String, patch: JSONObject) {
        ensureFresh()
        check(exec(request("/rest/v1/$table?$filter", "PATCH", patch.toString(), mapOf("Prefer" to "return=minimal"))))
    }

    suspend fun delete(table: String, filter: String) {
        ensureFresh()
        check(exec(request("/rest/v1/$table?$filter", "DELETE", null, mapOf("Prefer" to "return=minimal"))))
    }

    suspend fun rpc(fn: String, args: JSONObject = JSONObject()): String {
        ensureFresh()
        return check(exec(request("/rest/v1/rpc/$fn", "POST", args.toString()))).body
    }

    // ---------- Storage ----------
    private class ProgressBody(
        private val file: File, private val type: MediaType?, private val onProgress: (Float) -> Unit
    ) : RequestBody() {
        override fun contentType(): MediaType? = type
        override fun contentLength(): Long = file.length()
        override fun writeTo(sink: BufferedSink) {
            val total = file.length().coerceAtLeast(1L)
            file.source().use { src ->
                val buf = Buffer()
                var done = 0L
                while (true) {
                    val n = src.read(buf, 8192L)
                    if (n == -1L) break
                    sink.write(buf, n)
                    done += n
                    onProgress(done.toFloat() / total)
                }
            }
        }
    }

    suspend fun upload(path: String, file: File, contentType: String, onProgress: (Float) -> Unit) {
        ensureFresh()
        val b = Request.Builder().url("${Config.SUPABASE_URL}/storage/v1/object/videos/$path")
            .addHeader("apikey", Config.SUPABASE_KEY)
            .addHeader("cache-control", "max-age=31536000")
        accessToken?.let { b.addHeader("Authorization", "Bearer $it") }
        b.post(ProgressBody(file, contentType.toMediaType(), onProgress))
        check(exec(b.build()))
    }

    private const val B2 = "https://ultranova.nova-nv.top/media-b2/"

    /** Videos go to Supabase and Backblaze B2 in turn. Returns the public URL. */
    suspend fun uploadMedia(name: String, file: File, contentType: String, onProgress: (Float) -> Unit): String {
        if (contentType == "video/mp4") {
            try {
                if (rpc("next_video_storage").contains("b2")) {
                    val b = Request.Builder().url(B2 + "upload")
                    accessToken?.let { b.addHeader("Authorization", "Bearer $it") }
                    b.post(ProgressBody(file, contentType.toMediaType(), onProgress))
                    val r = exec(b.build())
                    if (r.ok) return JSONObject(r.body).getString("url")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // B2 unavailable: fall back to Supabase
            }
        }
        upload(name, file, contentType, onProgress)
        return publicUrl(name)
    }

    suspend fun removeB2(url: String) {
        if (!url.startsWith(B2 + "f/")) return
        ensureFresh()
        val b = Request.Builder().url(url).delete()
        accessToken?.let { b.addHeader("Authorization", "Bearer $it") }
        exec(b.build())
    }

    suspend fun removeObject(path: String) {
        ensureFresh()
        exec(request("/storage/v1/object/videos/$path", "DELETE"))
    }

    fun publicUrl(path: String): String = "${Config.SUPABASE_URL}/storage/v1/object/public/videos/$path"
}
