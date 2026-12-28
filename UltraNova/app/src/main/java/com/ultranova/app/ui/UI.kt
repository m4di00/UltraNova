package com.ultranova.app.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.LayoutInflater
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.ultranova.app.AppVM
import com.ultranova.app.Config
import com.ultranova.app.ListKind
import com.ultranova.app.R
import com.ultranova.app.Sheet
import com.ultranova.app.data.AVATARS
import com.ultranova.app.data.Comment
import com.ultranova.app.data.GIFTS
import com.ultranova.app.data.I18n
import com.ultranova.app.data.Video
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ======================================================================
// Theme / palettes
// ======================================================================
enum class Design { Glass, Material }

@Immutable
data class Pal(
    val dark: Boolean,
    val bg: Color, val onBg: Color, val sub: Color,
    val surface: Color, val surfaceHigh: Color,
    val primary: Color, val onPrimary: Color,
    val primaryC: Color, val onPrimaryC: Color,
    val secC: Color, val onSecC: Color,
    val outline: Color, val outlineVar: Color,
    val error: Color, val errorC: Color, val onErrorC: Color,
    val inverse: Color, val onInverse: Color,
    val accent: Color
)

val GlassDark = Pal(
    dark = true, bg = Color(0xFF0A0A0F), onBg = Color.White, sub = Color(0x99FFFFFF),
    surface = Color(0xFF12121A), surfaceHigh = Color(0xFF1A1A28),
    primary = Color(0xFF6C3CE1), onPrimary = Color.White,
    primaryC = Color(0xFF8B5CF6), onPrimaryC = Color.White,
    secC = Color(0x33FFFFFF), onSecC = Color.White,
    outline = Color(0x4DFFFFFF), outlineVar = Color(0x0FFFFFFF),
    error = Color(0xFFFF3B5C), errorC = Color(0x55FF3B5C), onErrorC = Color.White,
    inverse = Color(0xF212121A), onInverse = Color.White,
    accent = Color(0xFFA855F7)
)

val GlassLight = GlassDark.copy(
    dark = false, bg = Color(0xFFF4F1FA), onBg = Color(0xFF1B1530), sub = Color(0x991B1530),
    surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFEFE9F9),
    secC = Color(0x1A6C3CE1), onSecC = Color(0xFF1B1530),
    outline = Color(0x4D1B1530), outlineVar = Color(0x141B1530),
    inverse = Color(0xFF322F35), onInverse = Color(0xFFF5EFF7)
)

// Material 3 baseline tokens (from material-web: md-sys-color)
val MaterialDark = Pal(
    dark = true, bg = Color(0xFF141218), onBg = Color(0xFFE6E0E9), sub = Color(0xFFCAC4D0),
    surface = Color(0xFF211F26), surfaceHigh = Color(0xFF2B2930),
    primary = Color(0xFFD0BCFF), onPrimary = Color(0xFF381E72),
    primaryC = Color(0xFF4F378B), onPrimaryC = Color(0xFFEADDFF),
    secC = Color(0xFF4A4458), onSecC = Color(0xFFE8DEF8),
    outline = Color(0xFF938F99), outlineVar = Color(0xFF49454F),
    error = Color(0xFFF2B8B5), errorC = Color(0xFF8C1D18), onErrorC = Color(0xFFF9DEDC),
    inverse = Color(0xFFE6E0E9), onInverse = Color(0xFF322F35),
    accent = Color(0xFFD0BCFF)
)

val MaterialLight = Pal(
    dark = false, bg = Color(0xFFFEF7FF), onBg = Color(0xFF1D1B20), sub = Color(0xFF49454F),
    surface = Color(0xFFF3EDF7), surfaceHigh = Color(0xFFECE6F0),
    primary = Color(0xFF6750A4), onPrimary = Color.White,
    primaryC = Color(0xFFEADDFF), onPrimaryC = Color(0xFF21005D),
    secC = Color(0xFFE8DEF8), onSecC = Color(0xFF1D192B),
    outline = Color(0xFF79747E), outlineVar = Color(0xFFCAC4D0),
    error = Color(0xFFB3261E), errorC = Color(0xFFF9DEDC), onErrorC = Color(0xFF410E0B),
    inverse = Color(0xFF322F35), onInverse = Color(0xFFF5EFF7),
    accent = Color(0xFF6750A4)
)

val LocalPal = staticCompositionLocalOf { GlassDark }
val LocalDesign = staticCompositionLocalOf { Design.Glass }
val LocalTilt = compositionLocalOf<State<Offset>> { mutableStateOf(Offset.Zero) }
val LocalSheetDrag = compositionLocalOf<Modifier> { Modifier }

@Composable
fun UltraTheme(design: Design, dark: Boolean, content: @Composable () -> Unit) {
    val pal = when (design) {
        Design.Glass -> if (dark) GlassDark else GlassLight
        Design.Material -> if (dark) MaterialDark else MaterialLight
    }
    val scheme = if (pal.dark) {
        darkColorScheme(primary = pal.primary, onPrimary = pal.onPrimary, background = pal.bg, onBackground = pal.onBg,
            surface = pal.surface, onSurface = pal.onBg, error = pal.error)
    } else {
        lightColorScheme(primary = pal.primary, onPrimary = pal.onPrimary, background = pal.bg, onBackground = pal.onBg,
            surface = pal.surface, onSurface = pal.onBg, error = pal.error)
    }
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalPal provides pal, LocalDesign provides design) { content() }
    }
}

/** Phone tilt (-1..1) from the accelerometer: the glass highlights slide around like real glass. */
@Composable
fun rememberTilt(): State<Offset> {
    val ctx = LocalContext.current
    val state = remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(ctx) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var fx = 0f
        var fy = 0f
        val l = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val x = (-e.values[0] / 9.8f).coerceIn(-1f, 1f)
                val y = (e.values[1] / 9.8f).coerceIn(-1f, 1f)
                fx += (x - fx) * 0.10f
                fy += (y - fy) * 0.10f
                val cur = state.value
                if (kotlin.math.abs(fx - cur.x) > 0.01f || kotlin.math.abs(fy - cur.y) > 0.01f) state.value = Offset(fx, fy)
            }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        if (sm != null && sensor != null) sm.registerListener(l, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(l) }
    }
    return state
}

// ======================================================================
// Icons (the very same SVG paths the website uses)
// ======================================================================
private fun icon(name: String, path: String): ImageVector =
    ImageVector.Builder(
        name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(path).toNodes(),
        fill = SolidColor(Color.Black)
    ).build()

object Ic {
    val Home = icon("home", "M12 3L2 12h3v8h6v-6h2v6h6v-8h3L12 3z")
    val Search = icon("search", "M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z")
    val Plus = icon("plus", "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z")
    val Comment = icon("comment", "M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 14H5.17L4 17.17V4h16v12z")
    val Person = icon("person", "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z")
    val Heart = icon("heart", "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z")
    val Play = icon("play", "M8 5v14l11-7z")
}

// ======================================================================
// Shapes
// ======================================================================
/** Material 3 Expressive "cookie" shape: a circle with soft scallops. */
class CookieShape(private val lobes: Int = 9, private val amp: Float = 0.07f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(cx, cy) / (1f + amp)
        val steps = 120
        for (i in 0..steps) {
            val a = (i.toFloat() / steps) * 2f * PI.toFloat()
            val rr = r * (1f + amp * cos(lobes * a))
            val x = cx + rr * cos(a)
            val y = cy + rr * sin(a)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

private fun outlinePath(o: Outline): Path = when (o) {
    is Outline.Generic -> o.path
    is Outline.Rounded -> Path().apply { addRoundRect(o.roundRect) }
    is Outline.Rectangle -> Path().apply { addRect(o.rect) }
}

// ======================================================================
// Motion helpers: springs, jelly press, press light, staggered appear, shimmer
// ======================================================================
@Composable
fun Modifier.bounceScale(src: MutableInteractionSource, pressedScale: Float = 0.9f): Modifier {
    val glass = LocalDesign.current == Design.Glass
    val pressed by src.collectIsPressedAsState()
    val sx by animateFloatAsState(if (pressed) (if (glass) 1.05f else pressedScale) else 1f, spring(0.42f, 520f), label = "sx")
    val sy by animateFloatAsState(if (pressed) pressedScale else 1f, spring(0.42f, 520f), label = "sy")
    return this.graphicsLayer { scaleX = sx; scaleY = sy }
}

@Composable
fun Modifier.tap(src: MutableInteractionSource, enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val glass = LocalDesign.current == Design.Glass
    return this.clickable(
        interactionSource = src, indication = if (glass) null else LocalIndication.current,
        enabled = enabled, onClick = onClick
    )
}

@Composable
fun Modifier.bounceClick(onClick: () -> Unit, enabled: Boolean = true, pressedScale: Float = 0.92f): Modifier {
    val src = remember { MutableInteractionSource() }
    return this.bounceScale(src, pressedScale).tap(src, enabled, onClick)
}

/** Liquid-glass touch response: a light blooms under the finger and follows it. */
@Composable
fun Modifier.pressLight(enabled: Boolean = true): Modifier {
    if (!enabled) return this
    val a = remember { Animatable(0f) }
    var pos by remember { mutableStateOf(Offset.Zero) }
    val scope = rememberCoroutineScope()
    return this.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            pos = down.position
            scope.launch { a.animateTo(1f, tween(120)) }
            do {
                val ev = awaitPointerEvent(PointerEventPass.Initial)
                ev.changes.firstOrNull()?.let { pos = it.position }
            } while (ev.changes.any { it.pressed })
            scope.launch { a.animateTo(0f, tween(520)) }
        }
    }.drawWithContent {
        drawContent()
        if (a.value > 0.01f) {
            drawRect(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.5f * a.value), Color.White.copy(alpha = 0.12f * a.value), Color.Transparent),
                    center = pos, radius = size.maxDimension * 0.95f
                )
            )
        }
    }
}

/** Fade + rise on first composition, staggered by [index]. */
@Composable
fun Modifier.appear(index: Int, stepMs: Int = 34): Modifier {
    if (index >= 12) return this
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((index * stepMs).toLong())
        a.animateTo(1f, spring(0.8f, 380f))
    }
    return this.graphicsLayer {
        alpha = a.value.coerceIn(0f, 1f)
        translationY = (1f - a.value) * 28.dp.toPx()
    }
}

@Composable
fun Modifier.pulse(from: Float = 1f, to: Float = 1.14f, ms: Int = 1100): Modifier {
    val t = rememberInfiniteTransition(label = "pulse")
    val s by t.animateFloat(from, to, infiniteRepeatable(tween(ms, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "ps")
    return this.graphicsLayer { scaleX = s; scaleY = s }
}

@Composable
fun Modifier.shimmer(): Modifier {
    val pal = LocalPal.current
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(-1f, 2f, infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "sx")
    return this.drawWithContent {
        drawContent()
        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, pal.onBg.copy(alpha = 0.14f), Color.Transparent),
                start = Offset(size.width * x, 0f), end = Offset(size.width * (x + 0.6f), size.height * 0.4f)
            )
        )
    }
}

// ======================================================================
// Surfaces
// ======================================================================
enum class Kind { Surface, Tonal, Primary, Danger, Ghost }

/**
 * Liquid Glass: clear fill, moving specular highlights (follow the phone tilt), lens-like inner edge,
 * chromatic dispersion on the rim.  Material 3: tonal surface + elevation.
 */
@Composable
fun Modifier.glassy(shape: Shape, kind: Kind = Kind.Surface): Modifier {
    val pal = LocalPal.current
    if (LocalDesign.current == Design.Glass) {
        val tilt = LocalTilt.current
        val base = if (pal.dark) Color.White else Color(0xFF3B1E9E)
        val fill: Brush = when (kind) {
            Kind.Primary -> Brush.linearGradient(listOf(Color(0xCC6C3CE1), Color(0xAA8B5CF6)))
            Kind.Danger -> Brush.linearGradient(listOf(Color(0x99FF3B5C), Color(0x55FF3B5C)))
            Kind.Tonal -> Brush.linearGradient(listOf(base.copy(alpha = 0.16f), base.copy(alpha = 0.06f)))
            Kind.Ghost -> SolidColor(Color.Transparent)
            Kind.Surface -> Brush.linearGradient(listOf(base.copy(alpha = 0.09f), base.copy(alpha = 0.025f)))
        }
        val m = if (kind == Kind.Ghost) this
        else this.shadow(10.dp, shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.6f), spotColor = Color.Black)
        return m.background(fill, shape).drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val path = outlinePath(outline)
            val rimW = 1.4.dp.toPx()
            val bandW = 7.dp.toPx()
            val dispW = 1.2.dp.toPx()
            onDrawBehind {
                if (kind == Kind.Ghost) return@onDrawBehind
                val t = tilt.value
                val w = size.width
                val h = size.height
                clipPath(path) {
                    drawRect(
                        Brush.radialGradient(
                            listOf(base.copy(alpha = 0.34f), Color.Transparent),
                            center = Offset(w * (0.18f + 0.22f * t.x), h * (-0.05f + 0.20f * t.y)), radius = max(w, h) * 0.85f
                        )
                    )
                    drawRect(
                        Brush.radialGradient(
                            listOf(base.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(w * (0.85f - 0.2f * t.x), h * (1.1f - 0.2f * t.y)), radius = max(w, h) * 0.7f
                        )
                    )
                    drawOutline(
                        outline,
                        Brush.linearGradient(
                            listOf(base.copy(alpha = 0.30f), base.copy(alpha = 0.04f), base.copy(alpha = 0.18f)),
                            start = Offset(0f, 0f), end = Offset(w, h)
                        ),
                        style = Stroke(width = bandW)
                    )
                }
                translate(left = 0.9f) { drawOutline(outline, Color(0x5500E5FF), style = Stroke(dispW)) }
                translate(left = -0.9f) { drawOutline(outline, Color(0x55FF2DAA), style = Stroke(dispW)) }
                val dx = -1f + t.x * 0.9f
                val dy = -1f + t.y * 0.9f
                val rim = Brush.linearGradient(
                    listOf(base.copy(alpha = 0.95f), base.copy(alpha = 0.10f), base.copy(alpha = 0.10f), base.copy(alpha = 0.70f)),
                    start = Offset(w / 2 + dx * w * 0.5f, h / 2 + dy * h * 0.5f),
                    end = Offset(w / 2 - dx * w * 0.5f, h / 2 - dy * h * 0.5f)
                )
                drawOutline(outline, rim, style = Stroke(rimW))
            }
        }
    }
    val color = when (kind) {
        Kind.Primary -> pal.primary
        Kind.Danger -> pal.errorC
        Kind.Tonal -> pal.secC
        Kind.Ghost -> Color.Transparent
        Kind.Surface -> pal.surfaceHigh
    }
    val elev = if (kind == Kind.Surface || kind == Kind.Primary) 2.dp else 0.dp
    return (if (elev > 0.dp) this.shadow(elev, shape) else this).background(color, shape)
}

@Composable
fun contentOn(kind: Kind): Color {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    return when (kind) {
        Kind.Primary -> pal.onPrimary
        Kind.Danger -> if (glass) Color.White else pal.onErrorC
        Kind.Tonal -> pal.onSecC
        else -> pal.onBg
    }
}

// ======================================================================
// Buttons & fields
// ======================================================================
@Composable
fun UButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    kind: Kind = Kind.Primary, enabled: Boolean = true, height: Dp = 48.dp, shape: Shape? = null, fontSize: Int = 15
) {
    val glass = LocalDesign.current == Design.Glass
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    // Expressive: the pill morphs into a rounded rectangle while pressed
    val corner by animateDpAsState(if (pressed) 14.dp else height / 2, spring(0.5f, 450f), label = "corner")
    val sh: Shape = shape ?: if (glass) RoundedCornerShape(14.dp) else RoundedCornerShape(corner)
    Box(
        modifier = modifier.height(height).alpha(if (enabled) 1f else 0.5f)
            .bounceScale(src, 0.92f).glassy(sh, kind).clip(sh).tap(src, enabled, onClick).pressLight(glass)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = text,
            transitionSpec = { (fadeIn(tween(160)) + scaleIn(initialScale = 0.9f)) togetherWith fadeOut(tween(100)) },
            label = "btnText"
        ) { t ->
            Text(t, color = contentOn(kind), fontWeight = FontWeight.Bold, fontSize = fontSize.sp, maxLines = 1)
        }
    }
}

@Composable
fun UIconButton(
    icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 48.dp,
    kind: Kind = Kind.Surface, tint: Color? = null
) {
    val glass = LocalDesign.current == Design.Glass
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val pct by animateIntAsState(if (pressed) 30 else 50, spring(0.5f, 450f), label = "pct")
    val sh: Shape = if (glass) CircleShape else RoundedCornerShape(pct)
    Box(
        modifier = modifier.size(size).bounceScale(src, 0.86f).glassy(sh, kind).clip(sh).tap(src, true, onClick).pressLight(glass),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint ?: contentOn(kind), modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun UTextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color? = null) {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    val c = color ?: (if (glass) pal.primaryC else pal.primary)
    Text(
        text, color = c, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
        modifier = modifier.clip(RoundedCornerShape(8.dp)).bounceClick(onClick, pressedScale = 0.94f).padding(horizontal = 6.dp, vertical = 4.dp)
    )
}

@Composable
fun UField(
    value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier,
    password: Boolean = false, keyboard: KeyboardType = KeyboardType.Text, shape: Shape? = null,
    onDone: (() -> Unit)? = null, center: Boolean = false, fontSize: Int = 15
) {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    var focused by remember { mutableStateOf(false) }
    val sh = shape ?: if (glass) RoundedCornerShape(12.dp) else RoundedCornerShape(12.dp)
    val glow by animateFloatAsState(if (focused) 1f else 0f, tween(260), label = "glow")
    val border by animateColorAsState(
        if (focused) (if (glass) pal.primaryC else pal.primary) else (if (glass) pal.outlineVar.copy(alpha = if (pal.dark) 0.2f else 0.4f) else pal.outline),
        tween(220), label = "border"
    )
    val bw by animateDpAsState(if (focused && !glass) 2.dp else 1.dp, tween(160), label = "bw")
    val decor = if (glass) {
        Modifier.shadow((12f * glow).dp, sh, clip = false, ambientColor = pal.primaryC, spotColor = pal.primaryC)
            .background(pal.surfaceHigh, sh).border(1.dp, border, sh)
    } else {
        Modifier.background(if (focused) pal.surfaceHigh.copy(alpha = 0.5f) else Color.Transparent, sh).border(bw, border, sh)
    }
    BasicTextField(
        value = value, onValueChange = onValueChange, singleLine = true,
        textStyle = TextStyle(color = pal.onBg, fontSize = fontSize.sp, textAlign = if (center) TextAlign.Center else TextAlign.Start),
        cursorBrush = SolidColor(pal.primary),
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard, imeAction = if (onDone != null) ImeAction.Done else ImeAction.Default),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        modifier = modifier.onFocusChanged { focused = it.isFocused }.then(decor),
        decorationBox = { inner ->
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = if (center) Alignment.Center else Alignment.CenterStart
            ) {
                if (value.isEmpty()) Text(placeholder, color = pal.onBg.copy(alpha = 0.35f), fontSize = fontSize.sp, maxLines = 1)
                inner()
            }
        }
    )
}

// ======================================================================
// Loaders / progress / counters
// ======================================================================
@Composable
fun LoadingIndicator(size: Dp = 48.dp) {
    val pal = LocalPal.current
    if (LocalDesign.current == Design.Glass) {
        CircularProgressIndicator(color = pal.primaryC, modifier = Modifier.size(size), strokeWidth = 3.dp)
    } else {
        // Expressive loading indicator: a cookie that spins and morphs
        val t = rememberInfiniteTransition(label = "cookie")
        val rot by t.animateFloat(0f, 360f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "rot")
        val amp by t.animateFloat(0.02f, 0.15f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "amp")
        Box(Modifier.size(size).graphicsLayer { rotationZ = rot }.background(pal.primary, CookieShape(8, amp)))
    }
}

/** Expressive wavy linear progress. */
@Composable
fun WavyProgress(progress: Float, modifier: Modifier = Modifier, color: Color, track: Color) {
    val t = rememberInfiniteTransition(label = "wave")
    val phase by t.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "phase")
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), spring(0.9f, 200f), label = "p")
    Canvas(modifier) {
        val w = size.width
        val mid = size.height / 2f
        val amp = size.height * 0.28f
        val sw = 4.dp.toPx()
        val wl = 26.dp.toPx()
        drawLine(track, Offset(0f, mid), Offset(w, mid), strokeWidth = sw, cap = StrokeCap.Round)
        val endX = w * p
        if (endX > 1f) {
            val path = Path()
            path.moveTo(0f, mid + amp * sin(phase))
            var x = 0f
            while (x <= endX) {
                path.lineTo(x, mid + amp * sin(x / wl * 2f * PI.toFloat() + phase))
                x += 3f
            }
            drawPath(path, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun AnimatedCount(value: Int, color: Color, size: TextUnit, weight: FontWeight = FontWeight.Bold) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            val up = targetState > initialState
            (slideInVertically(spring(0.8f, 500f)) { if (up) it / 2 else -it / 2 } + fadeIn()) togetherWith
                (slideOutVertically { if (up) -it / 2 else it / 2 } + fadeOut())
        },
        label = "count"
    ) { v -> Text(v.toString(), color = color, fontSize = size, fontWeight = weight) }
}

@Composable
fun SkeletonRows(count: Int = 4) {
    val pal = LocalPal.current
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)) {
        repeat(count) { i ->
            Row(Modifier.appear(i).shimmer(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(36.dp).background(pal.onBg.copy(alpha = 0.08f), CircleShape))
                Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.width(110.dp).height(12.dp).background(pal.onBg.copy(alpha = 0.08f), RoundedCornerShape(6.dp)))
                    Box(Modifier.fillMaxWidth(0.8f).height(12.dp).background(pal.onBg.copy(alpha = 0.06f), RoundedCornerShape(6.dp)))
                }
            }
        }
    }
}

// ======================================================================
// Scrim / Sheet / Header / Avatar
// ======================================================================
@Composable
fun Scrim(visible: Boolean, onClick: () -> Unit, alpha: Float = 0.45f) {
    AnimatedVisibility(visible, enter = fadeIn(tween(220)), exit = fadeOut(tween(200))) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = alpha))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        )
    }
}

/** Bottom sheet with spring slide-in and swipe-down-to-dismiss (drag the header). */
@Composable
fun BoxScope.SheetHost(
    visible: Boolean, onClose: () -> Unit, fullScreen: Boolean = false, ime: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.85f).dp
    Scrim(visible, onClose)
    AnimatedVisibility(
        visible, modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(spring(0.82f, 420f)) { it } + fadeIn(tween(140)),
        exit = slideOutVertically(tween(240)) { it } + fadeOut(tween(180))
    ) {
        var drag by remember { mutableFloatStateOf(0f) }
        val scope = rememberCoroutineScope()
        val dragState = rememberDraggableState { d -> drag = (drag + d).coerceAtLeast(0f) }
        val dragMod = Modifier.draggable(
            state = dragState, orientation = Orientation.Vertical,
            onDragStopped = { vel ->
                if (drag > 160f || vel > 1500f) onClose()
                else scope.launch { Animatable(drag).animateTo(0f, spring(0.7f, 500f)) { drag = value } }
            }
        )
        val big = if (glass) 26.dp else 28.dp
        val shape = if (fullScreen) RoundedCornerShape(0.dp) else RoundedCornerShape(topStart = big, topEnd = big)
        CompositionLocalProvider(LocalSheetDrag provides dragMod) {
            Column(
                Modifier.fillMaxWidth()
                    .offset { IntOffset(0, drag.roundToInt()) }
                    .then(if (fullScreen) Modifier.fillMaxHeight() else Modifier.heightIn(max = maxH))
                    .then(if (ime) Modifier.imePadding() else Modifier)
                    .shadow(16.dp, shape)
                    .background(if (glass) pal.surface else if (fullScreen) pal.bg else pal.surface, shape)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    .navigationBarsPadding(),
                content = content
            )
        }
    }
}

@Composable
fun SheetHeader(title: String, onClose: () -> Unit, start: @Composable () -> Unit = {}) {
    val pal = LocalPal.current
    Column(LocalSheetDrag.current.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Box(
                Modifier.align(Alignment.TopCenter).width(36.dp).height(4.dp)
                    .background(pal.onBg.copy(alpha = 0.25f), RoundedCornerShape(2.dp))
            )
        }
        Box(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp).height(48.dp)) {
            Box(Modifier.align(Alignment.CenterStart).padding(start = 12.dp)) { start() }
            Text(title, color = pal.onBg, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.align(Alignment.Center))
            Box(
                Modifier.align(Alignment.CenterEnd).padding(end = 10.dp).size(40.dp).clip(CircleShape).bounceClick(onClose),
                contentAlignment = Alignment.Center
            ) { Text("✕", color = pal.onBg.copy(alpha = 0.5f), fontSize = 20.sp) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(pal.onBg.copy(alpha = 0.06f)))
    }
}

@Composable
fun Avatar(label: String, size: Dp, modifier: Modifier = Modifier, textSize: Int = 14) {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    val shape: Shape = if (glass) CircleShape else CookieShape(9, 0.06f)
    val bg = if (glass) Brush.linearGradient(listOf(Color(0xFF6C3CE1), Color(0xFFA855F7))) else SolidColor(pal.primaryC)
    Box(modifier.size(size).clip(shape).background(bg, shape), contentAlignment = Alignment.Center) {
        AnimatedContent(
            targetState = label,
            transitionSpec = { (scaleIn(spring(0.5f, 400f)) + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
            label = "avatarLabel"
        ) { t ->
            Text(t, color = if (glass) Color.White else pal.onPrimaryC, fontWeight = FontWeight.Bold, fontSize = textSize.sp)
        }
    }
}

// ======================================================================
// Feed
// ======================================================================
@Composable
fun FeedScreen(vm: AppVM, bottomPad: Dp) {
    val ctx = LocalContext.current
    val exo = remember {
        ExoPlayer.Builder(ctx).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = true
        }
    }
    var wantsPlay by remember { mutableStateOf(true) }
    var prog by remember { mutableFloatStateOf(0f) }
    DisposableEffect(exo) {
        val l = object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                wantsPlay = playWhenReady
            }
        }
        exo.addListener(l)
        onDispose { exo.removeListener(l); exo.release() }
    }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        var pausedByLifecycle = false
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_PAUSE) {
                pausedByLifecycle = exo.playWhenReady
                exo.pause()
            } else if (e == Lifecycle.Event.ON_RESUME && pausedByLifecycle) {
                exo.play()
            }
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    LaunchedEffect(exo) {
        while (true) {
            val d = exo.duration
            prog = if (d > 0 && d != C.TIME_UNSET) (exo.currentPosition.toFloat() / d).coerceIn(0f, 1f) else 0f
            delay(120)
        }
    }

    val videos = vm.videos
    Box(Modifier.fillMaxSize()) {
        when {
            vm.loading && videos.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator(56.dp) }
            vm.fatal != null && videos.isEmpty() -> StateScreen("⚠️", vm.tr("fatal"), vm.fatal ?: "", vm.tr("reload")) { vm.loadVideos() }
            videos.isEmpty() -> StateScreen("🎬", vm.tr("empty_title"), vm.tr("empty_desc"), vm.tr("add_video")) { vm.requestPick() }
            else -> {
                val pager = rememberPagerState { videos.size }
                LaunchedEffect(vm.feedVersion) { if (videos.isNotEmpty()) pager.scrollToPage(0) }
                LaunchedEffect(pager, vm.feedVersion) {
                    snapshotFlow { pager.settledPage }.collect { page ->
                        val v = videos.getOrNull(page) ?: return@collect
                        if (v.isPhoto) {
                            exo.stop(); exo.clearMediaItems()
                        } else {
                            exo.setMediaItem(MediaItem.fromUri(v.url))
                            exo.prepare()
                            exo.playWhenReady = true
                        }
                        vm.onViewed(v)
                    }
                }
                LaunchedEffect(vm.scrollRequest) {
                    val id = vm.scrollRequest ?: return@LaunchedEffect
                    val idx = videos.indexOfFirst { it.id == id }
                    if (idx >= 0) pager.animateScrollToPage(idx)
                    vm.scrollRequest = null
                }
                VerticalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                    val v = videos.getOrNull(page)
                    if (v != null) {
                        VideoPage(
                            vm, v, isCurrent = page == pager.settledPage, exo = exo, paused = !wantsPlay, bottomPad = bottomPad,
                            modifier = Modifier.graphicsLayer {
                                val o = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                                val s = 1f - 0.07f * o
                                scaleX = s; scaleY = s; alpha = 1f - 0.5f * o
                            }
                        ) { exo.playWhenReady = !exo.playWhenReady }
                    }
                }
                val cur = videos.getOrNull(pager.settledPage)
                if (cur != null && !cur.isPhoto) {
                    PlaybackLine(prog, Modifier.align(Alignment.BottomCenter).padding(bottom = bottomPad - 6.dp))
                }
            }
        }
    }
}

@Composable
private fun PlaybackLine(progress: Float, modifier: Modifier) {
    val pal = LocalPal.current
    val p by animateFloatAsState(progress, tween(140), label = "prog")
    if (LocalDesign.current == Design.Glass) {
        Box(modifier.fillMaxWidth().padding(horizontal = 28.dp).height(3.dp).background(Color.White.copy(alpha = 0.15f), CircleShape)) {
            Box(
                Modifier.fillMaxWidth(p).height(3.dp).shadow(6.dp, CircleShape, ambientColor = pal.primaryC, spotColor = pal.primaryC)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF6C3CE1), Color(0xFFA855F7))), CircleShape)
            )
        }
    } else {
        WavyProgress(p, modifier.fillMaxWidth().padding(horizontal = 28.dp).height(14.dp), pal.primary, pal.onBg.copy(alpha = 0.2f))
    }
}

@Composable
private fun HeartBurst(pos: Offset, onDone: () -> Unit) {
    val a = remember { Animatable(0f) }
    val rot = remember { Random.nextFloat() * 30f - 15f }
    LaunchedEffect(Unit) {
        a.animateTo(1f, tween(900, easing = LinearOutSlowInEasing))
        onDone()
    }
    val px = with(LocalDensity.current) { 60.dp.toPx() }
    val rise = with(LocalDensity.current) { 120.dp.toPx() }
    Box(
        Modifier.offset { IntOffset((pos.x - px).roundToInt(), (pos.y - px - a.value * rise).roundToInt()) }
            .size(120.dp)
            .graphicsLayer {
                val s = if (a.value < 0.2f) a.value / 0.2f * 1.3f else 1.3f - (a.value - 0.2f) * 0.3f
                scaleX = s; scaleY = s
                alpha = if (a.value < 0.7f) 1f else ((1f - a.value) / 0.3f).coerceIn(0f, 1f)
                rotationZ = rot
            },
        contentAlignment = Alignment.Center
    ) { Icon(Ic.Heart, null, tint = Color(0xFFFF3B5C), modifier = Modifier.size(96.dp)) }
}

@Composable
private fun VideoPage(
    vm: AppVM, v: Video, isCurrent: Boolean, exo: ExoPlayer, paused: Boolean, bottomPad: Dp,
    modifier: Modifier, onTap: () -> Unit
) {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    val bursts = remember { mutableStateListOf<Pair<Long, Offset>>() }
    Box(modifier.fillMaxSize().background(Color.Black)) {
        if (v.isPhoto) {
            AsyncImage(model = v.url, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        } else if (isCurrent) {
            AndroidView(
                factory = { c ->
                    (LayoutInflater.from(c).inflate(R.layout.player_texture, null, false) as PlayerView).apply { player = exo }
                },
                update = { it.player = exo },
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            Modifier.fillMaxSize().pointerInput(v.id) {
                detectTapGestures(
                    onDoubleTap = { off ->
                        if (vm.me != null) {
                            if (!vm.liked.contains(v.id)) vm.toggleLike(v)
                            bursts.add(System.nanoTime() to off)
                        } else vm.showAuth(true)
                    },
                    onTap = { if (!v.isPhoto) onTap() }
                )
            }
        )
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(280.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
        )
        AnimatedVisibility(
            !v.isPhoto && isCurrent && paused, modifier = Modifier.align(Alignment.Center),
            enter = scaleIn(spring(0.5f, 400f), initialScale = 0.4f) + fadeIn(), exit = scaleOut(tween(160), targetScale = 0.6f) + fadeOut(tween(160))
        ) {
            Box(
                Modifier.size(84.dp).glassy(if (glass) CircleShape else CookieShape(10, 0.05f), if (glass) Kind.Surface else Kind.Tonal),
                contentAlignment = Alignment.Center
            ) { Icon(Ic.Play, null, tint = if (glass) Color.White else pal.onSecC, modifier = Modifier.size(42.dp)) }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 88.dp, bottom = bottomPad)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("@" + v.username.ifEmpty { "user" }, modifier = Modifier.clickable { vm.author = v.userId }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (v.email == Config.VERIFIED_EMAIL) {
                    Box(
                        Modifier.padding(start = 6.dp).size(16.dp).pulse().clip(CircleShape).background(Color(0xFF3B82F6)),
                        contentAlignment = Alignment.Center
                    ) { Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                }
            }
            if (v.caption.isNotBlank()) {
                Text(v.caption, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
            }
            AuthorAvatar(vm, v.userId)
            Text("⋯", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 28.sp, modifier = Modifier.clickable { vm.menuVideo = v }.padding(horizontal = 4.dp))
        }
        Column(
            Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = bottomPad),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val liked = vm.liked.contains(v.id)
            Action(Ic.Heart, v.likes, liked, if (glass) Color(0xFFFF3B5C) else pal.error) { vm.toggleLike(v) }
            Action(Ic.Comment, v.comments, false, Color.White) { vm.openComments(v.id) }
        }
        bursts.forEach { b -> key(b.first) { HeartBurst(b.second) { bursts.remove(b) } } }
    }
}

@Composable
private fun Action(icon: ImageVector, count: Int, active: Boolean, activeColor: Color, onClick: () -> Unit) {
    val glass = LocalDesign.current == Design.Glass
    val pop = remember { Animatable(1f) }
    LaunchedEffect(active) {
        if (active) {
            pop.snapTo(0.55f)
            pop.animateTo(1f, spring(0.3f, 380f))
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        UIconButton(
            icon, onClick, size = 48.dp,
            kind = if (glass) Kind.Surface else if (active) Kind.Danger else Kind.Tonal,
            tint = if (active) activeColor else if (glass) Color.White else null,
            modifier = Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }
        )
        Box(Modifier.padding(top = 4.dp)) { AnimatedCount(count, Color.White, 12.sp, FontWeight.SemiBold) }
    }
}

@Composable
fun StateScreen(emoji: String, title: String, text: String, button: String, onClick: () -> Unit) {
    val pal = LocalPal.current
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "bob")
    val dy by t.animateFloat(
        -8f, 8f,
        androidx.compose.animation.core.infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), androidx.compose.animation.core.RepeatMode.Reverse),
        label = "dy"
    )
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 64.sp, modifier = Modifier.graphicsLayer { translationY = dy.dp.toPx() })
        Text(title, color = pal.onBg, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp).appear(1))
        Text(text, color = pal.onBg.copy(alpha = 0.5f), fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp).widthIn(max = 320.dp).appear(2))
        UButton(button, onClick, shape = RoundedCornerShape(28.dp), height = 54.dp, modifier = Modifier.appear(3))
    }
}

// ======================================================================
// Chrome: top bar, bottom navigation, toast, effects
// ======================================================================
@Composable
fun navInset(): Dp = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }

/** Height reserved at the bottom of the feed for the navigation. */
@Composable
fun navHeight(): Dp = 84.dp + navInset()

@Composable
fun BoxScope.TopBar(vm: AppVM) {
    val cyr = vm.lang == "ru" || vm.lang == "uk" || vm.lang == "kk"
    Box(
        Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
            .statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = Color(0xFFA78BFA), fontWeight = FontWeight.ExtraBold)) { append(if (cyr) "Ультра" else "Ultra") }
                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Light)) { append(vm.tr("brand")) }
            },
            fontSize = 20.sp, letterSpacing = 0.5.sp
        )
    }
}

private enum class Tab { Home, Search, Comments, Account }

@Composable
fun BoxScope.BottomNav(vm: AppVM) {
    val active = when (vm.sheet) {
        Sheet.Search -> Tab.Search
        Sheet.Comments -> Tab.Comments
        Sheet.Account -> Tab.Account
        null -> Tab.Home
    }
    val mod = Modifier.align(Alignment.BottomCenter)
    if (LocalDesign.current == Design.Glass) GlassNav(vm, active, mod) else ExpressiveNav(vm, active, mod)
}

@Composable
private fun GlassNav(vm: AppVM, active: Tab, modifier: Modifier) {
    BoxWithConstraints(
        modifier.fillMaxWidth().padding(horizontal = 12.dp).windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = 10.dp)
            .height(64.dp).glassy(RoundedCornerShape(32.dp), Kind.Surface).clip(RoundedCornerShape(32.dp)).pressLight()
    ) {
        val slot = maxWidth / 5
        val idx = when (active) { Tab.Home -> 0; Tab.Search -> 1; Tab.Comments -> 3; Tab.Account -> 4 }
        val bw = 62.dp
        val target = slot * idx + (slot - bw) / 2
        // the glass blob stretches towards its destination like liquid
        val cur by animateDpAsState(target, spring(0.6f, 240f), label = "blob")
        val left = if (cur < target) cur else target
        val diff = if (cur > target) cur - target else target - cur
        Box(Modifier.offset(x = left, y = 6.dp).size(width = bw + diff, height = 52.dp).glassy(RoundedCornerShape(26.dp), Kind.Tonal))
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            GlassItem(Ic.Home, vm.tr("home"), active == Tab.Home) { vm.closeAll() }
            GlassItem(Ic.Search, vm.tr("search"), active == Tab.Search) { vm.closeAll(); vm.sheet = Sheet.Search }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { AddButton { vm.requestPick() } }
            GlassItem(Ic.Comment, vm.tr("comments"), active == Tab.Comments) { vm.closeAll(); vm.openComments() }
            GlassItem(Ic.Person, vm.tr("profile"), active == Tab.Account) { vm.closeAll(); vm.sheet = Sheet.Account }
        }
    }
}

@Composable
private fun RowScope.GlassItem(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val c by animateColorAsState(if (active) Color.White else Color.White.copy(alpha = 0.5f), tween(200), label = "navc")
    val s by animateFloatAsState(if (active) 1.14f else 1f, spring(0.35f, 420f), label = "navs")
    Column(
        Modifier.weight(1f).fillMaxSize().bounceClick(onClick, pressedScale = 0.88f),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = c, modifier = Modifier.size(24.dp).graphicsLayer { scaleX = s; scaleY = s })
        Text(label, color = c, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun ExpressiveNav(vm: AppVM, active: Tab, modifier: Modifier) {
    val pal = LocalPal.current
    Row(
        modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.shadow(6.dp, CircleShape).background(pal.surfaceHigh, CircleShape).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            ExpPill(Ic.Home, vm.tr("home"), active == Tab.Home) { vm.closeAll() }
            ExpPill(Ic.Search, vm.tr("search"), active == Tab.Search) { vm.closeAll(); vm.sheet = Sheet.Search }
            ExpPill(Ic.Comment, vm.tr("comments"), active == Tab.Comments) { vm.closeAll(); vm.openComments() }
            ExpPill(Ic.Person, vm.tr("profile"), active == Tab.Account) { vm.closeAll(); vm.sheet = Sheet.Account }
        }
        AddButton { vm.requestPick() }
    }
}

@Composable
private fun ExpPill(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    val bg by animateColorAsState(if (active) pal.primaryC else Color.Transparent, spring(stiffness = 500f), label = "pillBg")
    val src = remember { MutableInteractionSource() }
    Row(
        Modifier.height(48.dp).bounceScale(src, 0.92f).clip(CircleShape).background(bg, CircleShape).tap(src, true, onClick)
            .padding(horizontal = 12.dp).animateContentSize(spring(0.75f, 420f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (active) pal.onPrimaryC else pal.sub, modifier = Modifier.size(24.dp))
        AnimatedVisibility(
            active, enter = fadeIn() + expandHorizontally(spring(0.8f, 420f)), exit = fadeOut() + shrinkHorizontally()
        ) {
            Text(label, color = pal.onPrimaryC, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    val glass = LocalDesign.current == Design.Glass
    val pal = LocalPal.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val rot by animateFloatAsState(if (pressed) 90f else 0f, spring(0.5f, 380f), label = "plusRot")
    val corner by animateDpAsState(if (pressed) 28.dp else 16.dp, spring(0.5f, 420f), label = "fabCorner")
    if (glass) {
        Box(
            Modifier.size(48.dp).bounceScale(src, 0.88f).glassy(CircleShape, Kind.Primary).clip(CircleShape).tap(src, true, onClick).pressLight(),
            contentAlignment = Alignment.Center
        ) { Icon(Ic.Plus, null, tint = Color.White, modifier = Modifier.size(26.dp).graphicsLayer { rotationZ = rot }) }
    } else {
        val sh = RoundedCornerShape(corner)
        Box(
            Modifier.size(56.dp).bounceScale(src, 0.92f).shadow(6.dp, sh).clip(sh).background(pal.primary, sh).tap(src, true, onClick),
            contentAlignment = Alignment.Center
        ) { Icon(Ic.Plus, null, tint = pal.onPrimary, modifier = Modifier.size(26.dp).graphicsLayer { rotationZ = rot }) }
    }
}

@Composable
fun BoxScope.ToastHost(vm: AppVM) {
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(vm.toastTick) {
        if (vm.toastTick == 0) return@LaunchedEffect
        show = true
        delay(2600)
        show = false
    }
    val glass = LocalDesign.current == Design.Glass
    val pal = LocalPal.current
    val bottomGap = navHeight() + 12.dp
    AnimatedVisibility(
        show,
        modifier = Modifier.align(if (glass) Alignment.TopCenter else Alignment.BottomCenter),
        enter = fadeIn(tween(120)) + slideInVertically(spring(0.6f, 420f)) { if (glass) -it else it } + scaleIn(spring(0.6f, 420f), initialScale = 0.85f),
        exit = fadeOut(tween(160)) + slideOutVertically(tween(200)) { if (glass) -it else it }
    ) {
        val shape = if (glass) RoundedCornerShape(24.dp) else RoundedCornerShape(16.dp)
        Box(
            (if (glass) Modifier.statusBarsPadding().padding(top = 56.dp) else Modifier.padding(bottom = bottomGap))
                .padding(horizontal = 24.dp)
                .then(
                    if (glass) Modifier.background(Color(0xE6121A22).copy(alpha = 0.9f), shape).border(1.dp, Color.White.copy(alpha = 0.25f), shape)
                    else Modifier.shadow(6.dp, shape).background(pal.inverse, shape)
                )
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Text(vm.toastMsg, color = if (glass) Color.White else pal.onInverse, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private class FxSeed(val x: Float, val delay: Float, val size: Int, val rot: Float, val drift: Float)

/** Gifts rain up the screen. */
@Composable
fun BoxScope.GiftFx(vm: AppVM) {
    val tick = vm.fxTick
    val prog = remember { Animatable(0f) }
    var active by remember { mutableStateOf(false) }
    val seeds = remember(tick) {
        List(18) { FxSeed(Random.nextFloat(), Random.nextFloat() * 0.35f, 26 + Random.nextInt(24), Random.nextFloat() * 60f - 30f, Random.nextFloat() * 120f - 60f) }
    }
    LaunchedEffect(tick) {
        if (tick == 0) return@LaunchedEffect
        active = true
        prog.snapTo(0f)
        prog.animateTo(1f, tween(1900, easing = LinearOutSlowInEasing))
        active = false
    }
    if (active) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wPx = with(LocalDensity.current) { maxWidth.toPx() }
            val hPx = with(LocalDensity.current) { maxHeight.toPx() }
            seeds.forEach { s ->
                val t = ((prog.value - s.delay) / (1f - s.delay)).coerceIn(0f, 1f)
                Text(
                    vm.fxEmoji, fontSize = s.size.sp,
                    modifier = Modifier
                        .offset { IntOffset((s.x * wPx * 0.9f + sin(t * 7f) * s.drift).roundToInt(), (hPx * (1.02f - t * 1.15f)).roundToInt()) }
                        .graphicsLayer { alpha = (1f - t * t).coerceIn(0f, 1f); rotationZ = s.rot * t }
                )
            }
        }
    }
}

/** Soft flash that hides the swap between the two designs. */
@Composable
fun BoxScope.DesignFlash(design: Design) {
    val a = remember { Animatable(0f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(design) {
        if (first) { first = false; return@LaunchedEffect }
        a.snapTo(0.9f)
        a.animateTo(0f, tween(650, easing = FastOutSlowInEasing))
    }
    if (a.value > 0.01f) Box(Modifier.fillMaxSize().background(Color(0xFF8B5CF6).copy(alpha = a.value * 0.5f)))
}

/** Opaque-ish panel used for menus and dialogs (readable on top of video). */
@Composable
fun Modifier.panel(shape: Shape): Modifier {
    val pal = LocalPal.current
    return if (LocalDesign.current == Design.Glass) {
        this.shadow(16.dp, shape).background(pal.surface.copy(alpha = 0.96f), shape)
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.3f))), shape)
    } else {
        this.shadow(8.dp, shape).background(pal.surfaceHigh, shape)
    }
}

@Composable
private fun noRipple() = remember { MutableInteractionSource() }

@Composable
fun Thumb(v: Video, modifier: Modifier = Modifier) {
    if (v.isPhoto) {
        AsyncImage(model = v.url, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        Box(
            modifier.background(Brush.linearGradient(listOf(Color(0xFF2A1B5E), Color(0xFF6C3CE1)))),
            contentAlignment = Alignment.Center
        ) { Icon(Ic.Play, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(28.dp)) }
    }
}

// ====================================================================== comments / gifts
@Composable
private fun CommentRow(c: Comment, index: Int) {
    val pal = LocalPal.current
    Row(Modifier.appear(index), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Avatar((c.username.firstOrNull()?.uppercase() ?: "?"), 36.dp)
        Column {
            Text(c.username, color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(c.text, color = pal.onBg.copy(alpha = 0.9f), fontSize = if (c.isGift) 16.sp else 14.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
fun BoxScope.CommentsSheet(vm: AppVM) {
    val pal = LocalPal.current
    SheetHost(visible = vm.sheet == Sheet.Comments, onClose = { vm.sheet = null }, ime = true) {
        SheetHeader(vm.tr("comments_title"), { vm.sheet = null })
        Box(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(min = 180.dp)) {
            val commentsCtx = androidx.compose.ui.platform.LocalContext.current
            val fromModule = remember(vm.commentsFor) { vm.commentsFor?.let { com.ultranova.app.Modules.comments(commentsCtx, it) } }
            if (fromModule != null) {
                androidx.compose.ui.viewinterop.AndroidView(factory = { fromModule }, modifier = Modifier.fillMaxWidth().height(380.dp))
            } else if (vm.comments.isEmpty()) {
                if (vm.commentsLoading) SkeletonRows(4)
                else Text(vm.tr("no_comments"), color = pal.onBg.copy(alpha = 0.3f), modifier = Modifier.align(Alignment.Center).padding(40.dp))
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    itemsIndexed(vm.comments, key = { _, c -> c.id }) { i, c -> CommentRow(c, i) }
                }
            }
        }
        var text by remember { mutableStateOf("") }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(44.dp).bounceClick({ vm.openGifts() }, pressedScale = 0.86f).glassy(CircleShape, Kind.Tonal),
                contentAlignment = Alignment.Center
            ) { Text("🎁", fontSize = 20.sp) }
            UField(text, { text = it }, vm.tr("comment_placeholder"), Modifier.weight(1f), shape = RoundedCornerShape(24.dp), onDone = { vm.sendComment(text) { text = "" } })
            UButton(vm.tr("send"), { vm.sendComment(text) { text = "" } }, height = 44.dp, fontSize = 14)
        }
    }
}

@Composable
fun BoxScope.GiftSheet(vm: AppVM) {
    val pal = LocalPal.current
    SheetHost(visible = vm.giftOpen, onClose = { vm.giftOpen = false }) {
        SheetHeader(vm.tr("gift_title"), { vm.giftOpen = false }, start = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🪙 ", fontSize = 14.sp)
                AnimatedCount(vm.me?.coins ?: 0, pal.onBg, 14.sp)
            }
        })
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GIFTS.chunked(3).forEachIndexed { r, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEachIndexed { c, g ->
                        val enabled = (vm.me?.coins ?: 0) >= g.price
                        Column(
                            Modifier.weight(1f).appear(r * 3 + c).alpha(if (enabled) 1f else 0.4f)
                                .bounceClick({ vm.sendGift(g) }, pressedScale = 0.88f)
                                .glassy(RoundedCornerShape(20.dp), Kind.Tonal).padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(g.emoji, fontSize = 34.sp, modifier = Modifier.pulse(1f, 1.1f, 1500))
                            Text(vm.tr(g.nameKey), color = pal.onBg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                            Text("🪙 ${g.price}", color = pal.onBg.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ====================================================================== search
@Composable
fun BoxScope.SearchSheet(vm: AppVM) {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    SheetHost(visible = vm.sheet == Sheet.Search, onClose = { vm.sheet = null }, ime = true) {
        SheetHeader(vm.tr("search_title"), { vm.sheet = null })
        var q by remember { mutableStateOf("") }
        LaunchedEffect(q) { delay(300); vm.search(q) }
        UField(q, { q = it }, vm.tr("search_placeholder"), Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(if (glass) 16.dp else 28.dp))
        Box(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(min = 120.dp)) {
            if (vm.searchResults.isEmpty()) {
                if (q.isNotBlank() && vm.searching) SkeletonRows(3)
                else Text(if (q.isBlank()) "" else vm.tr("no_results"), color = pal.onBg.copy(alpha = 0.3f), modifier = Modifier.align(Alignment.Center).padding(32.dp))
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
                    itemsIndexed(vm.searchResults, key = { _, v -> v.id }) { i, v ->
                        Row(
                            Modifier.fillMaxWidth().appear(i).bounceClick({ vm.goToVideo(v.id) }, pressedScale = 0.97f).padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Thumb(v, Modifier.size(width = 54.dp, height = 72.dp).clip(RoundedCornerShape(14.dp)))
                            Column(Modifier.weight(1f)) {
                                Text("@" + v.username, color = pal.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(v.caption.ifBlank { "❤️ ${v.likes}" }, color = pal.onBg.copy(alpha = 0.8f), fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ====================================================================== profile
@Composable
private fun Hamburger(onClick: () -> Unit) {
    val pal = LocalPal.current
    Box(Modifier.size(40.dp).bounceClick(onClick, pressedScale = 0.86f).glassy(CircleShape, Kind.Tonal), contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.width(16.dp).height(2.dp).clip(RoundedCornerShape(1.dp)).background(pal.onBg))
            Box(Modifier.width(11.dp).height(2.dp).clip(RoundedCornerShape(1.dp)).background(pal.onBg))
            Box(Modifier.width(16.dp).height(2.dp).clip(RoundedCornerShape(1.dp)).background(pal.onBg))
        }
    }
}

@Composable
fun BoxScope.AccountSheet(vm: AppVM) {
    val pal = LocalPal.current
    val me = vm.me
    SheetHost(visible = vm.sheet == Sheet.Account, onClose = { vm.sheet = null }, fullScreen = true) {
        Column(Modifier.statusBarsPadding()) {
            SheetHeader(vm.tr("profile_title"), { vm.sheet = null }, start = { Hamburger { vm.menuOpen = true } })
        }
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.appear(0).bounceClick({ if (me == null) vm.showAuth(true) else vm.avatarOpen = true }, pressedScale = 0.92f)) {
                Avatar(me?.avatar ?: (me?.name?.firstOrNull()?.uppercase() ?: "🙂"), 96.dp, textSize = if (me?.avatar != null) 44 else 38)
                if (me != null && me.email == Config.VERIFIED_EMAIL) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(26.dp).pulse().clip(CircleShape).background(Color(0xFF3B82F6)),
                        contentAlignment = Alignment.Center
                    ) { Text("✓", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                }
            }
            Text(
                me?.name ?: "—", color = pal.onBg, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 14.dp).appear(1).clip(RoundedCornerShape(8.dp)).bounceClick({ if (me == null) vm.showAuth(true) else vm.askName() }, pressedScale = 0.96f).padding(horizontal = 10.dp)
            )
            Text(me?.email ?: vm.tr("sign_in_account"), color = pal.onBg.copy(alpha = 0.5f), fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp).appear(2))
            if (me == null) UButton(vm.tr("login"), { vm.showAuth(true) }, modifier = Modifier.padding(top = 16.dp).appear(3))
            Box(
                Modifier.padding(top = 14.dp).appear(3).clip(RoundedCornerShape(8.dp)).border(1.dp, pal.outline.copy(alpha = 0.5f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)
            ) { Text(vm.tr("rank"), color = pal.onBg.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            val rp by animateFloatAsState(((vm.statVideos % 10) / 10f).coerceIn(0f, 1f), spring(0.8f, 150f), label = "rank")
            Box(Modifier.padding(top = 12.dp).appear(4).width(160.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(pal.onBg.copy(alpha = 0.1f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(rp).background(pal.primaryC))
            }
            Row(Modifier.fillMaxWidth().padding(top = 28.dp).appear(5), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stat(vm.statVideos, vm.tr("videos_count"))
                Stat(vm.statLikes, vm.tr("likes_received"))
                Stat(me?.coins ?: 0, vm.tr("coins"))
            }
        }
    }
}

@Composable
private fun Stat(value: Int, label: String) {
    val pal = LocalPal.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedCount(value, pal.onBg, 22.sp, FontWeight.ExtraBold)
        Text(label, color = pal.onBg.copy(alpha = 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

// ====================================================================== hamburger menu
@Composable
private fun MenuRow(emoji: String, label: String, danger: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val pal = LocalPal.current
    Row(
        modifier.fillMaxWidth().height(50.dp).bounceClick(onClick, pressedScale = 0.97f).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(emoji, fontSize = 18.sp, modifier = Modifier.width(26.dp), textAlign = TextAlign.Center)
        Text(label, color = if (danger) pal.error else pal.onBg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BoxScope.MenuPopup(vm: AppVM) {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.78f).dp
    fun needAuth(f: () -> Unit): () -> Unit = { if (vm.me == null) vm.showAuth(true) else f() }
    Scrim(vm.menuOpen, { vm.menuOpen = false }, 0.35f)
    AnimatedVisibility(
        vm.menuOpen,
        modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(top = 64.dp, start = 12.dp),
        enter = fadeIn() + scaleIn(spring(0.7f, 380f), transformOrigin = TransformOrigin(0f, 0f), initialScale = 0.6f),
        exit = fadeOut(tween(140)) + scaleOut(tween(160), transformOrigin = TransformOrigin(0f, 0f), targetScale = 0.7f)
    ) {
        val sections: List<Pair<String, List<Triple<String, String, () -> Unit>>>> = listOf(
            "sec_account" to listOf(
                Triple("✏️", "m_name", needAuth { vm.askName() }),
                Triple("⬇️", "m_update", { vm.closeAll(); vm.pickUpdate = true }),
                Triple("🧩", "m_module", { vm.closeAll(); vm.moduleOpen = true }),
                Triple("💬", "m_chats", { closeThenChats(vm) }),
                Triple("@", "m_username", { vm.checkUsername(true) }),
                Triple("🎭", "m_avatar", needAuth { vm.avatarOpen = true }),
                Triple("🔑", "m_password", needAuth { vm.askPassword() }),
                Triple("✉️", "m_verify", needAuth { if (vm.me?.verified == true) vm.toast(vm.tr("already_verified")) else vm.openVerify() }),
                Triple("📊", "m_stats", { vm.toast("🎬 ${vm.statVideos}  ·  ❤️ ${vm.statLikes}  ·  🪙 ${vm.me?.coins ?: 0}") })
            ),
            "sec_video" to listOf(
                Triple("⬆️", "m_upload", { vm.requestPick() }),
                Triple("🎬", "m_myvideos", { vm.openList(ListKind.Mine) }),
                Triple("❤️", "m_liked", { vm.openList(ListKind.Liked) }),
                Triple("🎁", "menu_daily", { vm.claimDaily() }),
                Triple("🎲", "m_shuffle", { vm.shuffle() }),
                Triple("🔄", "m_refresh", { vm.loadVideos() })
            ),
            "sec_app" to listOf(
                Triple("🎨", "m_design", { vm.toggleDesign() }),
                Triple("🌐", "language", { vm.langOpen = true }),
                Triple("🌗", "menu_theme", { vm.toggleTheme() }),
                Triple("💬", "m_support", needAuth { vm.askSupport() }),
                Triple("📤", "m_share", { vm.shareApp() }),
                Triple("ℹ️", "m_about", { vm.toast(vm.tr("about_text")) })
            ),
            "sec_data" to listOf(
                Triple("💾", "menu_backup", { vm.backup() }),
                Triple("📦", "menu_export", { vm.exportData() }),
                Triple("🧹", "menu_cache", { vm.clearCache() }),
                Triple("🚪", "menu_logout", needAuth { vm.signOut() }),
                Triple("🗑️", "menu_delete", { vm.askDeleteAccount() })
            )
        )
        val outer = RoundedCornerShape(if (glass) 26.dp else 28.dp)
        Column(
            Modifier.width(310.dp).heightIn(max = maxH).panel(outer).clip(outer).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)
        ) {
            sections.forEachIndexed { si, (title, items) ->
                Text(
                    vm.tr(title), color = pal.onBg.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 6.dp).appear(si * 2)
                )
                // Expressive: every group is its own rounded card
                val groupMod = if (glass) Modifier else Modifier.padding(horizontal = 8.dp).clip(RoundedCornerShape(20.dp)).background(pal.surface)
                Column(groupMod) {
                    items.forEachIndexed { i, (emoji, key, action) ->
                        MenuRow(emoji, if (key == "m_username") "Имя пользователя" else if (key == "m_chats") "Чаты" else if (key == "m_update") "Установить .ultranova" else if (key == "m_module") "Модуль" else vm.tr(key), key == "menu_delete", Modifier.appear(si * 3 + i)) { vm.menuOpen = false; action() }
                    }
                }
            }
        }
    }
}

// ====================================================================== lists
@Composable
fun BoxScope.VideoListSheet(vm: AppVM) {
    val pal = LocalPal.current
    val kind = vm.listKind
    SheetHost(visible = kind != null, onClose = { vm.listKind = null }) {
        SheetHeader(if (kind == ListKind.Liked) "❤️ " + vm.tr("m_liked") else "🎬 " + vm.tr("m_myvideos"), { vm.listKind = null })
        if (vm.listVideos.isEmpty()) {
            Text(vm.tr("no_items"), color = pal.onBg.copy(alpha = 0.4f), modifier = Modifier.align(Alignment.CenterHorizontally).padding(40.dp))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3), modifier = Modifier.weight(1f, fill = false),
                contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(vm.listVideos, key = { _, v -> v.id }) { i, v ->
                    Box(Modifier.aspectRatio(9f / 16f).appear(i).clip(RoundedCornerShape(16.dp)).bounceClick({ vm.goToVideo(v.id) }, pressedScale = 0.94f)) {
                        Thumb(v, Modifier.fillMaxSize())
                        Text("❤️ ${v.likes}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))
                        if (kind == ListKind.Mine) {
                            Box(
                                Modifier.align(Alignment.TopEnd).padding(6.dp).size(30.dp).bounceClick({ vm.deleteVideo(v) }, pressedScale = 0.8f).glassy(CircleShape, Kind.Danger),
                                contentAlignment = Alignment.Center
                            ) { Text("🗑", fontSize = 13.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BoxScope.LangSheet(vm: AppVM) {
    SheetHost(visible = vm.langOpen, onClose = { vm.langOpen = false }) {
        SheetHeader("🌐 " + vm.tr("lang_title"), { vm.langOpen = false })
        LazyVerticalGrid(
            columns = GridCells.Fixed(2), modifier = Modifier.weight(1f, fill = false),
            contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(I18n.langs, key = { _, l -> l.first }) { i, (code, name) ->
                UButton(name, { vm.chooseLang(code) }, kind = if (code == vm.lang) Kind.Primary else Kind.Tonal, height = 46.dp, fontSize = 14, modifier = Modifier.fillMaxWidth().appear(i))
            }
        }
    }
}

@Composable
fun BoxScope.AvatarSheet(vm: AppVM) {
    val pal = LocalPal.current
    SheetHost(visible = vm.avatarOpen, onClose = { vm.avatarOpen = false }) {
        SheetHeader(vm.tr("avatar_title"), { vm.avatarOpen = false })
        LazyVerticalGrid(
            columns = GridCells.Fixed(6), modifier = Modifier.weight(1f, fill = false),
            contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(AVATARS + "", key = { i, _ -> i }) { i, e ->
                Box(
                    Modifier.aspectRatio(1f).appear(i, 18).bounceClick({ vm.setAvatar(e.ifEmpty { null }) }, pressedScale = 0.8f).glassy(if (LocalDesign.current == Design.Glass) CircleShape else CookieShape(8, 0.06f), Kind.Tonal),
                    contentAlignment = Alignment.Center
                ) { Text(e.ifEmpty { "Aa" }, fontSize = 24.sp, color = pal.onBg) }
            }
        }
    }
}

// ====================================================================== dialogs
@Composable
private fun BoxScope.CenterCard(visible: Boolean, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scrim(visible, onClose, 0.6f)
    AnimatedVisibility(
        visible, modifier = Modifier.align(Alignment.Center).imePadding(),
        enter = fadeIn(tween(140)) + scaleIn(spring(0.65f, 380f), initialScale = 0.8f), exit = fadeOut(tween(140)) + scaleOut(tween(160), targetScale = 0.9f)
    ) {
        Column(
            Modifier.padding(24.dp).widthIn(max = 380.dp).fillMaxWidth().panel(RoundedCornerShape(28.dp)).clickable(noRipple(), null) {}.padding(24.dp),
            content = content
        )
    }
}

@Composable
private fun CloseX(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    Box(modifier.size(36.dp).clip(CircleShape).bounceClick(onClick, pressedScale = 0.8f), contentAlignment = Alignment.Center) {
        Text("✕", color = pal.onBg.copy(alpha = 0.5f), fontSize = 18.sp)
    }
}

/** Expressive connected button group (sliding pill). */
@Composable
private fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val pal = LocalPal.current
    BoxWithConstraints(Modifier.fillMaxWidth().height(46.dp).glassy(RoundedCornerShape(23.dp), Kind.Surface)) {
        val w = maxWidth / options.size
        val x by animateDpAsState(w * selected, spring(0.6f, 380f), label = "seg")
        Box(Modifier.offset(x = x).width(w).fillMaxHeight().padding(3.dp).glassy(RoundedCornerShape(20.dp), Kind.Primary))
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, t ->
                Box(Modifier.weight(1f).fillMaxHeight().bounceClick({ onSelect(i) }, pressedScale = 0.96f), contentAlignment = Alignment.Center) {
                    Text(t, color = if (i == selected) contentOn(Kind.Primary) else pal.onBg.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun BoxScope.AuthDialog(vm: AppVM) {
    val pal = LocalPal.current
    CenterCard(vm.authShow, { vm.authShow = false }) {
        var email by remember { mutableStateOf("") }
        var pw by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(vm.tr("auth_title"), color = pal.onBg, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            CloseX({ vm.authShow = false })
        }
        Text(vm.tr(if (vm.authLogin) "auth_sub_login" else "auth_sub_register"), color = pal.onBg.copy(alpha = 0.5f), fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
        Segmented(listOf(vm.tr("auth_login"), vm.tr("auth_register")), if (vm.authLogin) 0 else 1) { vm.authLogin = it == 0; vm.authError = "" }
        val googleCtx = androidx.compose.ui.platform.LocalContext.current
        UButton("Войти через Google", { vm.googleSignIn(googleCtx) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        Spacer(Modifier.height(16.dp))
        AnimatedVisibility(!vm.authLogin, enter = expandVertically(spring(0.8f, 400f)) + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column {
                UField(name, { name = it }, vm.tr("your_name"), Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
            }
        }
        UField(email, { email = it }, vm.tr("email"), Modifier.fillMaxWidth(), keyboard = KeyboardType.Email)
        Spacer(Modifier.height(10.dp))
        UField(pw, { pw = it }, vm.tr("password"), Modifier.fillMaxWidth(), password = true, keyboard = KeyboardType.Password, onDone = { vm.submitAuth(email, pw, name) })
        AnimatedVisibility(vm.authError.isNotEmpty(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Text(vm.authError + if (vm.authCooldown > 0) " (${vm.authCooldown})" else "", color = pal.error, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
        }
        Spacer(Modifier.height(16.dp))
        UButton(
            if (vm.authBusy) "…" else vm.tr(if (vm.authLogin) "auth_login" else "auth_register"),
            { vm.submitAuth(email, pw, name) }, modifier = Modifier.fillMaxWidth(), enabled = !vm.authBusy && vm.authCooldown == 0, height = 52.dp
        )
    }
}

/** Six digit boxes backed by one hidden text field. */
@Composable
private fun CodeField(code: String, onChange: (String) -> Unit, onDone: () -> Unit) {
    val pal = LocalPal.current
    val glass = LocalDesign.current == Design.Glass
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(350)
        try { focus.requestFocus() } catch (e: Exception) { }
    }
    Box(Modifier.fillMaxWidth()) {
        BasicTextField(
            value = code, onValueChange = { onChange(it.filter { c -> c.isDigit() }.take(6)) },
            modifier = Modifier.size(1.dp).alpha(0f).focusRequester(focus),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            textStyle = TextStyle(color = Color.Transparent)
        )
        Row(
            Modifier.fillMaxWidth().clickable(noRipple(), null) { try { focus.requestFocus() } catch (e: Exception) { } },
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(6) { i ->
                val active = i == code.length
                val bw by animateDpAsState(if (active) 2.dp else 1.dp, tween(150), label = "cbw")
                val scale by animateFloatAsState(if (active) 1.06f else 1f, spring(0.5f, 400f), label = "cs")
                val sh = RoundedCornerShape(if (glass) 12.dp else 16.dp)
                Box(
                    Modifier.weight(1f).height(56.dp).graphicsScale(scale).background(pal.surfaceHigh, sh)
                        .border(bw, if (active) (if (glass) pal.primaryC else pal.primary) else pal.outlineVar.copy(alpha = 0.6f), sh),
                    contentAlignment = Alignment.Center
                ) {
                    val ch = code.getOrNull(i)
                    if (ch != null) Text(ch.toString(), color = pal.onBg, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.appear(0))
                }
            }
        }
    }
}

private fun Modifier.graphicsScale(s: Float): Modifier = this.graphicsLayer { scaleX = s; scaleY = s }

@Composable
fun BoxScope.VerifyDialog(vm: AppVM) {
    val pal = LocalPal.current
    CenterCard(vm.verifyShow, { vm.verifyShow = false }) {
        var code by remember { mutableStateOf("") }
        Box(Modifier.fillMaxWidth()) {
            CloseX({ vm.verifyShow = false }, Modifier.align(Alignment.TopEnd))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✉️", fontSize = 44.sp, modifier = Modifier.pulse(1f, 1.12f, 1200))
                Text(vm.tr("vf_title"), color = pal.onBg, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 4.dp))
                Text(vm.verifySub.ifEmpty { "…" }, color = pal.onBg.copy(alpha = 0.6f), fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))
            }
        }
        CodeField(code, { code = it }, { vm.confirmCode(code) })
        AnimatedVisibility(vm.verifyErr.isNotEmpty(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Text(vm.verifyErr, color = pal.error, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
        }
        Spacer(Modifier.height(16.dp))
        UButton(if (vm.verifyBusy) "…" else vm.tr("vf_ok"), { vm.confirmCode(code) }, modifier = Modifier.fillMaxWidth(), enabled = !vm.verifyBusy, height = 52.dp)
        Spacer(Modifier.height(8.dp))
        UButton(
            vm.tr("vf_resend") + if (vm.verifyCooldown > 0) " (${vm.verifyCooldown})" else "",
            { vm.sendCode() }, kind = Kind.Tonal, modifier = Modifier.fillMaxWidth(), enabled = vm.verifyCooldown == 0, height = 46.dp, fontSize = 14
        )
        Box(Modifier.fillMaxWidth().padding(top = 6.dp), contentAlignment = Alignment.Center) {
            UTextButton(vm.tr("vf_out"), { vm.signOut() }, color = pal.onBg.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun BoxScope.InputDialog(vm: AppVM) {
    val pal = LocalPal.current
    val spec = vm.input
    CenterCard(spec != null, { vm.input = null }) {
        var text by remember(spec) { mutableStateOf(spec?.initial ?: "") }
        Text(spec?.title ?: "", color = pal.onBg, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 14.dp))
        UField(text, { text = it }, spec?.placeholder ?: "", Modifier.fillMaxWidth(), password = spec?.password == true, onDone = { val s = spec; vm.input = null; s?.onDone?.invoke(text.trim()) })
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UButton(vm.tr("cancel"), { vm.input = null }, kind = Kind.Tonal, modifier = Modifier.weight(1f), height = 46.dp, fontSize = 14)
            UButton(vm.tr("ok"), { val s = spec; vm.input = null; s?.onDone?.invoke(text.trim()) }, modifier = Modifier.weight(1f), height = 46.dp, fontSize = 14)
        }
    }
}

@Composable
fun BoxScope.ConfirmDialog(vm: AppVM) {
    val pal = LocalPal.current
    val spec = vm.confirm
    CenterCard(spec != null, { vm.confirm = null }) {
        Text("⚠️", fontSize = 36.sp, modifier = Modifier.pulse(1f, 1.1f, 900))
        Text(spec?.text ?: "", color = pal.onBg, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UButton(vm.tr("cancel"), { vm.confirm = null }, kind = Kind.Tonal, modifier = Modifier.weight(1f), height = 46.dp, fontSize = 14)
            UButton(vm.tr("ok"), { val s = spec; vm.confirm = null; s?.onYes?.invoke() }, kind = Kind.Danger, modifier = Modifier.weight(1f), height = 46.dp, fontSize = 14)
        }
    }
}

@Composable
fun BoxScope.UploadOverlay(vm: AppVM) {
    val pal = LocalPal.current
    val u = vm.up
    AnimatedVisibility(u.active, enter = fadeIn(), exit = fadeOut()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.9f)).clickable(noRipple(), null) {}, contentAlignment = Alignment.Center) {
            Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                when {
                    u.done -> {
                        Text("🤣", fontSize = 72.sp, modifier = Modifier.pulse(1f, 1.18f, 700))
                        Text(u.text, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 20.dp))
                        UButton(vm.tr("great"), { vm.closeUpload() }, shape = RoundedCornerShape(28.dp), height = 54.dp)
                    }
                    u.error -> {
                        Text("⚠️", fontSize = 64.sp)
                        Text(u.sub, color = Color.White, fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp, bottom = 20.dp))
                        UButton(vm.tr("close"), { vm.closeUpload() }, kind = Kind.Tonal, shape = RoundedCornerShape(28.dp), height = 54.dp)
                    }
                    else -> {
                        LoadingIndicator(64.dp)
                        Text(u.text, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp))
                        Text(u.sub, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp, bottom = 18.dp))
                        if (LocalDesign.current == Design.Glass) {
                            val p by animateFloatAsState(u.progress.coerceIn(0f, 1f), spring(0.9f, 200f), label = "up")
                            Box(Modifier.width(220.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.15f))) {
                                Box(Modifier.fillMaxHeight().fillMaxWidth(p).background(Brush.horizontalGradient(listOf(Color(0xFF6C3CE1), Color(0xFFA855F7)))))
                            }
                        } else {
                            WavyProgress(u.progress, Modifier.width(240.dp).height(16.dp), pal.primary, Color.White.copy(alpha = 0.2f))
                        }
                    }
                }
            }
        }
    }
}

private fun closeThenChats(vm: AppVM) {
    if (vm.me == null) vm.showAuth(true) else { vm.closeAll(); vm.chatsOpen = true }
}
