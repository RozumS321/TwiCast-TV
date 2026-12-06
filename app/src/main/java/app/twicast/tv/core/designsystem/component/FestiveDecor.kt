package app.twicast.tv.core.designsystem.component

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import app.twicast.tv.core.designsystem.theme.TwiBackdropStyle
import app.twicast.tv.core.designsystem.theme.TwiThemeConfig
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

/*
 * Canvas "Новый год": a garland across the top of the screen, snow over the storm and a hat on the logo.
 * Everything is drawn in the draw phase from one clock, so the decorations never recompose anything.
 */

private const val MillisPerSecond = 1000f

/** Seconds that tick [fps] times a second while [running]; read them only while drawing. */
@Composable
internal fun rememberFestiveSeconds(running: Boolean, fps: Int): State<Float> {
    val seconds = remember { mutableFloatStateOf(0f) }
    if (running) {
        LaunchedEffect(fps) {
            val frameMillis = (MillisPerSecond / fps).toLong()
            var last = -1L
            while (true) {
                withFrameMillis { now ->
                    if (last >= 0) seconds.floatValue += (now - last) / MillisPerSecond
                    last = now
                }
                delay(frameMillis)
            }
        }
    }
    return seconds
}

/**
 * The clock the decorations move on. Over the storm it is the storm's own: the snow and the lamps step with the
 * clouds, so a weak TV composites the screen once per step instead of once for each of three clocks (measured on
 * the Ugoos: every full-screen frame costs ~30 ms of GPU, three clocks saturated it). Elsewhere, its own ticker.
 */
@Composable
internal fun rememberFestiveClock(fps: Int): () -> Float {
    val backdrop = LocalEmberBackdrop.current
    if (backdrop != null && TwiThemeConfig.effects.backdrop == TwiBackdropStyle.Storm) {
        return remember(backdrop) { { backdrop.stormSeconds } }
    }
    val seconds = rememberFestiveSeconds(running = true, fps = fps)
    return remember(seconds) { { seconds.value } }
}

// ---- Garland ------------------------------------------------------------------------------------------------

private val BulbColors = listOf(
    Color(0xFFFF4848), Color(0xFFFFC440), Color(0xFF48D678), Color(0xFF5A96FF), Color(0xFFBF94FF),
)
private val WireColor = Color(0xFF1E1E22)
private val CapColor = Color(0xFF2A2A30)
private const val GarlandHooks = 8
private const val BulbsPerSpan = 4
private const val GarlandFps = 15

/** One lamp: where it hangs, its colour, and its own twinkle rhythm so the string never blinks as one. */
internal data class Bulb(val x: Float, val y: Float, val color: Color, val phase: Float, val speed: Float)

/** Lamps along a wire that sags between [GarlandHooks] + 1 hooks across [width]; [sag] is the dip mid-span. */
internal fun garlandBulbs(width: Float, top: Float, sag: Float): List<Bulb> {
    val span = width / GarlandHooks
    val count = GarlandHooks * BulbsPerSpan
    return List(count) { n ->
        val x = span / (BulbsPerSpan * 2) + n * span / BulbsPerSpan
        Bulb(
            x = x,
            y = wireY(x, span, top, sag),
            color = BulbColors[n % BulbColors.size],
            phase = n * 2.399f,
            speed = 0.7f + (n * 37 % 10) / 14f,
        )
    }
}

private fun wireY(x: Float, span: Float, top: Float, sag: Float): Float = top + sag * sin(PI.toFloat() * ((x % span) / span))

/** How bright a lamp is at [seconds]: it rests dim and flares now and then, each on its own rhythm. */
internal fun bulbGlow(bulb: Bulb, seconds: Float): Float =
    0.55f + 0.45f * max(0f, sin(seconds * bulb.speed + bulb.phase))

/**
 * The garland over the top edge. Not focusable and drawn above everything, so it must stay thin: the dip and the
 * lamps fit in the top padding of the screens.
 */
@Composable
fun FestiveGarland(modifier: Modifier = Modifier) {
    val clock = rememberFestiveClock(GarlandFps)
    Spacer(
        modifier
            .graphicsLayer()
            .drawWithCache {
                val top = 3.dp.toPx()
                val sag = 12.dp.toPx()
                val span = size.width / GarlandHooks
                val wire = Path().apply {
                    moveTo(0f, top)
                    var x = 0f
                    val step = 4.dp.toPx()
                    while (x <= size.width) {
                        lineTo(x, wireY(x, span, top, sag))
                        x += step
                    }
                }
                val bulbs = garlandBulbs(size.width, top, sag)
                val drop = 4.dp.toPx()
                val bodyW = 8.dp.toPx()
                val bodyH = 13.dp.toPx()
                val capW = 7.dp.toPx()
                val capH = 6.dp.toPx()
                val glowR = 24.dp.toPx()
                val halos = bulbs.map { bulb ->
                    val center = Offset(bulb.x, bulb.y + drop + bodyH / 2)
                    Brush.radialGradient(listOf(bulb.color.copy(alpha = 0.5f), bulb.color.copy(alpha = 0f)), center, glowR)
                }
                val stroke = Stroke(width = 2.5.dp.toPx())
                onDrawBehind {
                    val t = clock()
                    drawPath(wire, WireColor, style = stroke)
                    bulbs.forEachIndexed { i, bulb ->
                        val glow = bulbGlow(bulb, t)
                        val cy = bulb.y + drop + bodyH / 2
                        drawCircle(halos[i], radius = glowR, center = Offset(bulb.x, cy), alpha = glow)
                        drawRoundRect(
                            CapColor,
                            topLeft = Offset(bulb.x - capW / 2, bulb.y + drop - capH * 0.7f),
                            size = Size(capW, capH),
                            cornerRadius = CornerRadius(capH / 4),
                        )
                        drawOval(
                            bulb.color.copy(alpha = 0.55f + 0.45f * glow),
                            topLeft = Offset(bulb.x - bodyW / 2, bulb.y + drop),
                            size = Size(bodyW, bodyH),
                        )
                        drawOval(
                            Color.White.copy(alpha = 0.5f * glow),
                            topLeft = Offset(bulb.x - bodyW * 0.3f, bulb.y + drop + bodyH * 0.15f),
                            size = Size(bodyW * 0.3f, bodyH * 0.35f),
                        )
                    }
                }
            },
    )
}

// ---- Snow ---------------------------------------------------------------------------------------------------

private const val FlakeCount = 70
private const val SnowFps = 20

/** One flake: where it starts (fractions of the screen), how fast it falls (screens a second), how it sways. */
internal data class Flake(val x: Float, val y: Float, val fall: Float, val radius: Float, val sway: Float, val phase: Float, val alpha: Float)

/** A fixed, even scatter (no Random: the same snow every launch, and nothing to seed). */
internal val Flakes: List<Flake> = List(FlakeCount) { i ->
    fun frac(k: Int) = ((i * k) % 997) / 997f
    val depth = frac(131) // far flakes are smaller, slower and fainter
    Flake(
        x = frac(389),
        y = frac(613),
        fall = 0.025f + 0.045f * depth,
        radius = 1.2f + 2.6f * depth,
        sway = 0.006f + 0.012f * depth,
        phase = frac(211) * 6.28f,
        alpha = 0.25f + 0.5f * depth,
    )
}

/** Where a flake is at [seconds], as fractions of the screen; it wraps from the bottom back to the top. */
internal fun flakeAt(flake: Flake, seconds: Float): Offset {
    val y = (flake.y + flake.fall * seconds) % 1f
    val x = flake.x + flake.sway * sin(seconds * 0.6f + flake.phase)
    return Offset(x, y)
}

/** Slow snow over the background; it stands still while the storm does (under the player and the screensaver). */
@Composable
fun Snowfall(color: Color, modifier: Modifier = Modifier) {
    val clock = rememberFestiveClock(SnowFps)
    Spacer(
        modifier
            .graphicsLayer()
            .drawWithCache {
                val unit = 1.dp.toPx()
                // One soft flake, made once: a blurred drop a little longer than wide, so each step of the fall
                // reads as motion rather than a dot jumping. Every flake is this picture, scaled and faded.
                val sprite = snowflakeSprite()
                val tint = ColorFilter.tint(color)
                val spriteSize = IntSize(sprite.width, sprite.height)
                onDrawBehind {
                    val t = clock()
                    for (flake in Flakes) {
                        val p = flakeAt(flake, t)
                        // The visible core is about half the sprite: a soft edge around a flake of the old size.
                        val w = flake.radius * unit * 4f
                        val h = w * SnowflakeStretch
                        drawImage(
                            sprite,
                            srcSize = spriteSize,
                            dstOffset = IntOffset((p.x * size.width - w / 2).roundToInt(), (p.y * size.height - h / 2).roundToInt()),
                            dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
                            alpha = flake.alpha * color.alpha,
                            colorFilter = tint,
                            filterQuality = FilterQuality.Low,
                        )
                    }
                }
            },
    )
}

/** How much longer than wide a flake is drawn: a hint of motion blur along the fall. */
private const val SnowflakeStretch = 1.5f
private const val SnowflakeSpritePx = 32

/** A white blurred dot on transparent: full in the middle, gone at the edge. */
private fun snowflakeSprite(): ImageBitmap {
    val px = SnowflakeSpritePx
    val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val r = px / 2f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            r, r, r,
            intArrayOf(android.graphics.Color.WHITE, android.graphics.Color.WHITE, android.graphics.Color.argb(90, 255, 255, 255), android.graphics.Color.TRANSPARENT),
            floatArrayOf(0f, 0.3f, 0.6f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    android.graphics.Canvas(bitmap).drawCircle(r, r, r, paint)
    return bitmap.asImageBitmap()
}

// ---- Hat ----------------------------------------------------------------------------------------------------

private val HatRed = Color(0xFFB3122B)
private val HatRedLight = Color(0xFFE33A4E)
private val HatFur = Color(0xFFF4F1EC)
private const val HatTiltDegrees = 22f

/** The hat on the logo's top right corner, for a mark [side] wide (canvas "Новый год · шапка на логотипе"). */
internal fun DrawScope.drawFestiveHat(side: Float) {
    val s = side
    translate(s * 0.7f, s * 0.06f) {
        rotate(HatTiltDegrees, pivot = Offset.Zero) {
            val body = Path().apply {
                moveTo(-s * 0.3f, 0f)
                cubicTo(-s * 0.22f, -s * 0.36f, s * 0.02f, -s * 0.56f, s * 0.3f, -s * 0.46f)
                cubicTo(s * 0.2f, -s * 0.34f, s * 0.24f, -s * 0.16f, s * 0.3f, 0f)
                close()
            }
            drawPath(body, Brush.linearGradient(listOf(HatRed, HatRedLight), Offset(-s * 0.3f, 0f), Offset(s * 0.3f, -s * 0.4f)))
            drawRoundRect(HatFur, topLeft = Offset(-s * 0.36f, -s * 0.06f), size = Size(s * 0.72f, s * 0.16f), cornerRadius = CornerRadius(s * 0.08f))
            drawCircle(HatFur, radius = s * 0.085f, center = Offset(s * 0.32f, -s * 0.46f))
        }
    }
}
