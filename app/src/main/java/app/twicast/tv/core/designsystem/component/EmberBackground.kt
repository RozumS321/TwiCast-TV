package app.twicast.tv.core.designsystem.component

import androidx.core.graphics.createBitmap
import androidx.compose.runtime.snapshots.Snapshot
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.twicast.tv.core.designsystem.theme.TwiBackdropStyle
import app.twicast.tv.core.designsystem.theme.TwiEffectsTokens
import app.twicast.tv.core.designsystem.theme.TwiTheme
import app.twicast.tv.core.designsystem.theme.TwiThemeConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.random.Random

private const val GrainSize = 192

/**
 * The bloom moves slowly, so it is redrawn only this many times per second (out of 60): in between nothing on
 * screen changes and the TV draws nothing at all. Smooth enough for a ten-second breath, light on weak GPUs.
 */
private const val BloomFramesPerSecond = 12

/** How far and how much the bloom breathes over one loop. */
private const val RiseFraction = 0.12f
private const val GrowFraction = 0.18f
private const val MinBloomAlpha = 0.7f

/**
 * The living background shared by every screen and its animation clock. Surfaces over it are solid (no glass), so
 * nothing but the background itself reads its frames. Computed only while the background is seen: paused under the
 * player and while the app is in the background.
 */
@Stable
class EmberBackdrop internal constructor(internal val steps: Int) {
    internal val phase = Animatable(0f)
    internal val step: State<Int> = derivedStateOf { (phase.value * steps).toInt() }
    internal var started = false

    /**
     * Storm: seconds on the clouds' clock, set with each new frame. Decorations that move with it (the New Year
     * snow and garland) change in the same frame as the clouds: one full-screen composite per step, not one each.
     */
    var stormSeconds by mutableFloatStateOf(0f)
        internal set

    /** Storm: the current clouds, small, drawn on screen scaled up with smoothing. */
    var sharp by mutableStateOf<ImageBitmap?>(null)
        internal set

    /** A full-screen video covers the background: nothing to animate or blur. */
    var coveredByVideo by mutableStateOf(false)

    internal var appVisible by mutableStateOf(true)

    internal val running: Boolean get() = !coveredByVideo && appVisible
}

/** The living background, or null without "Эффекты интерфейса". */
val LocalEmberBackdrop = staticCompositionLocalOf<EmberBackdrop?> { null }

@Composable
fun rememberEmberBackdrop(): EmberBackdrop = remember {
    EmberBackdrop(TwiThemeConfig.effects.bloomLoopMillis * BloomFramesPerSecond / MillisPerSecond)
}

/**
 * "Эффекты интерфейса": Ember Bloom — warm light rising out of the dark under film grain, and a softer light from
 * above (canvas, "UI-библиотека"). Plain radial gradients and a tiled noise bitmap: no shaders, so it runs on
 * Android 11 TVs. Animated only in the draw phase: the loop never recomposes anything.
 */
@Composable
fun EmberBackground(backdrop: EmberBackdrop, modifier: Modifier = Modifier) {
    val tokens = TwiThemeConfig.effects
    LifecycleResumeEffect(backdrop) {
        backdrop.appVisible = true
        onPauseOrDispose { backdrop.appVisible = false }
    }
    when (tokens.backdrop) {
        TwiBackdropStyle.Bloom -> BloomAnimation(tokens, backdrop)
        TwiBackdropStyle.Storm -> StormAnimation(tokens, backdrop)
    }
    val grain = remember { grainBitmap() }
    val ground = if (TwiTheme.colors.isDark) tokens.stormDark.ground else tokens.stormLight.ground
    Box(modifier) {
        when (tokens.backdrop) {
            TwiBackdropStyle.Bloom -> Box(
                Modifier
                    .matchParentSize()
                    // Its own layer: redrawing the light never re-records the screens above it.
                    .graphicsLayer()
                    .drawBehind { drawEmber(tokens, backdrop.step.value.toFloat() / backdrop.steps) },
            )
            // The clouds alone, no grain: grain over moving clouds had to be blended again over the whole 4K screen
            // with every step (~7 ms of the Ugoos GPU per frame), and the soft clouds hardly need it.
            TwiBackdropStyle.Storm -> Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer()
                    .drawWithCache {
                        val full = IntSize(size.width.roundToInt(), size.height.roundToInt())
                        onDrawBehind {
                            val frame = backdrop.sharp
                            if (frame == null) drawRect(ground) else drawImage(frame, dstSize = full, filterQuality = FilterQuality.Low)
                        }
                    },
            )
        }
        if (tokens.backdrop == TwiBackdropStyle.Bloom) {
            // Grain is drawn once into its own layer and only composited afterwards.
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer()
                    .drawWithCache {
                        val grainBrush = ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated))
                        onDrawBehind { drawRect(grainBrush, alpha = tokens.grainAlpha) }
                    },
            )
        }
    }
}

@Composable
private fun BloomAnimation(tokens: TwiEffectsTokens, backdrop: EmberBackdrop) {
    LaunchedEffect(backdrop) {
        // The first seconds after launch are the busiest (home, images, the Twitch player): an animation there
        // would stutter. The light stands still until the app has settled, then starts breathing from rest.
        if (!backdrop.started) {
            delay(StartDelayMillis)
            backdrop.started = true
        }
        while (true) {
            snapshotFlow { backdrop.running }.first { it }
            val remaining = ((1f - backdrop.phase.value) * tokens.bloomLoopMillis).toInt()
            val finished = runCatchingAnimation {
                backdrop.phase.animateTo(1f, tween(remaining, easing = LinearEasing))
            }
            if (finished) backdrop.phase.snapTo(0f)
        }
    }
    // Stops the animation as soon as the background gets covered; the loop above resumes it.
    LaunchedEffect(backdrop) {
        snapshotFlow { backdrop.running }.collectLatest { running -> if (!running) backdrop.phase.stop() }
    }
}

/**
 * Storm: the clouds are not a loop, they keep rolling. A new frame [StormFramesPerSecond] times a second, computed
 * off the main thread; paused while covered or in the background.
 */
@Composable
private fun StormAnimation(tokens: TwiEffectsTokens, backdrop: EmberBackdrop) {
    val dark = TwiTheme.colors.isDark
    val look = remember(tokens, dark) {
        val storm = if (dark) tokens.stormDark else tokens.stormLight
        StormLook(
            ground = storm.ground.toArgb(),
            cloud = storm.cloud.toArgb(),
            light = storm.light.toArgb(),
            edge = storm.edge.toArgb(),
            cover = tokens.stormCover,
            brightness = tokens.stormBrightness,
        )
    }
    LaunchedEffect(backdrop, look) {
        val renderer = StormRenderer()
        var seconds = StormStartSeconds
        val frameMillis = MillisPerSecond.toLong() / StormFramesPerSecond
        var lastStart = -1L
        while (true) {
            val frameStart = SystemClock.uptimeMillis()
            // Real time, not a fixed step: a late frame does not slow the clouds and the snow down.
            if (lastStart >= 0) seconds += stormStep(frameStart - lastStart)
            lastStart = frameStart
            val sharp = withContext(Dispatchers.Default) { renderer.render(look, seconds) }
            // Both in one snapshot: the clouds and what moves with them change in the same frame.
            Snapshot.withMutableSnapshot {
                backdrop.sharp = sharp
                backdrop.stormSeconds = seconds
            }
            // The first seconds after launch are the busiest: the clouds stand still until the app has settled.
            if (!backdrop.started) {
                delay(StartDelayMillis)
                backdrop.started = true
            }
            if (!backdrop.running) {
                snapshotFlow { backdrop.running }.first { it }
                // Covered (video, the app in the background): the storm picks up where it stopped, without a leap.
                lastStart = -1L
                seconds += 1f / StormFramesPerSecond
            }
            delay(stormPause(frameMillis, SystemClock.uptimeMillis() - frameStart))
        }
    }
}

/**
 * The wait before the next storm frame: what is left of the frame's slot once the frame is computed. Waiting a whole
 * slot after the ~40 ms the Ugoos takes to compute a frame gave 8 frames a second instead of 12, and the snow,
 * which steps with the clouds, fell in visible jerks.
 */
/** How far the storm's clock moves for [elapsedMillis] of real time; never a leap after a long stall. */
internal fun stormStep(elapsedMillis: Long): Float = (elapsedMillis / MillisPerSecond.toFloat()).coerceAtMost(MaxStormStepSeconds)

private const val MaxStormStepSeconds = 0.25f

internal fun stormPause(frameMillis: Long, spentMillis: Long): Long = (frameMillis - spentMillis).coerceAtLeast(0L)

/** 15 with the grain gone: the snow steps with the clouds, and at 12 its steps were visible. */
private const val StormFramesPerSecond = 15
private const val StormStartSeconds = 4f

/**
 * Renders storm frames without garbage: the pixel buffer is allocated once, and the bitmaps go round a ring of
 * [StormRing], so the one written is never the one on screen. A new array and two bitmaps per frame,
 * many times a second, kept the garbage collector busy on 2 GB TVs, stealing a core right while rows scrolled.
 * One renderer per animation; [render] runs off the main thread, one call at a time.
 */
private class StormRenderer {
    private val pixels = IntArray(StormWidthPx * StormHeightPx)
    private val ring = Array(StormRing) { createBitmap(StormWidthPx, StormHeightPx) }
    private val images = ring.map { it.asImageBitmap() }
    private var next = 0

    fun render(look: StormLook, seconds: Float): ImageBitmap {
        stormFrame(look, seconds, pixels)
        ring[next].setPixels(pixels, 0, StormWidthPx, 0, 0, StormWidthPx, StormHeightPx)
        return images[next].also { next = (next + 1) % StormRing }
    }
}

/** Bitmaps in the storm's ring: the one on screen, the one queued, the one being written. */
private const val StormRing = 3

/** True when the animation ran to its end, false when it was stopped because the background got covered. */
private suspend fun runCatchingAnimation(block: suspend () -> Unit): Boolean = try {
    block()
    true
} catch (stopped: CancellationException) {
    // Our own coroutine cancelled (the screen left): pass it on. Only Animatable.stop() is swallowed.
    currentCoroutineContext().ensureActive()
    false
}

private fun DrawScope.drawEmber(tokens: TwiEffectsTokens, t: Float) {
    drawRect(tokens.emberBase)
    drawBloom(tokens, wave(t), centerX = size.width * 0.45f, radius = size.height * 0.95f)
    // A smaller bloom on the right, half a loop apart: the light never pulses as one block.
    drawBloom(tokens, wave(t + 0.5f), centerX = size.width * 0.96f, radius = size.height * 0.62f, strength = 0.75f)
    // Soft warm light from above (canvas: "Главная · эффекты"): the room is lit, not only the floor.
    drawTopGlow(tokens, wave(t + 0.25f))
}

private const val MillisPerSecond = 1000
private const val StartDelayMillis = 3_000L

/** How far the light from above drifts sideways over a loop, as a share of the width. */
private const val TopDrift = 0.08f
private const val TopAlpha = 0.75f

private fun DrawScope.drawTopGlow(tokens: TwiEffectsTokens, wave: Float) {
    val radius = size.height * 1.05f
    val center = Offset(size.width * (0.55f + TopDrift * wave), -size.height * 0.12f)
    drawCircle(
        brush = Brush.radialGradient(
            0f to tokens.emberCore.copy(alpha = 0.75f),
            0.3f to tokens.emberMid.copy(alpha = 0.55f),
            0.55f to tokens.emberEdge.copy(alpha = 0.3f),
            0.8f to Color.Transparent,
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
        alpha = TopAlpha * (0.8f + 0.2f * wave),
    )
}

/** 0 → 1 → 0 over one loop, eased at both ends. */
private fun wave(t: Float): Float = ((1 - cos(2 * PI * (t % 1f))) / 2).toFloat()

private fun DrawScope.drawBloom(tokens: TwiEffectsTokens, wave: Float, centerX: Float, radius: Float, strength: Float = 1f) {
    val r = radius * (1f + GrowFraction * wave)
    val center = Offset(centerX, size.height + radius * 0.35f - size.height * RiseFraction * wave)
    val alpha = strength * (MinBloomAlpha + (1f - MinBloomAlpha) * wave)
    drawCircle(
        brush = Brush.radialGradient(
            0f to tokens.emberCore.copy(alpha = 0.95f),
            0.24f to tokens.emberMid.copy(alpha = 0.7f),
            0.46f to tokens.emberEdge.copy(alpha = 0.35f),
            0.7f to Color.Transparent,
            center = center,
            radius = r,
        ),
        radius = r,
        center = center,
        alpha = alpha,
    )
}

/** Grey noise with transparent gaps: light and dark specks over whatever is below. */
internal fun grainBitmap(): ImageBitmap {
    val random = Random(GrainSize)
    val pixels = IntArray(GrainSize * GrainSize) {
        val value = random.nextInt(256)
        val alpha = random.nextInt(140)
        (alpha shl 24) or (value shl 16) or (value shl 8) or value
    }
    return Bitmap.createBitmap(pixels, GrainSize, GrainSize, Bitmap.Config.ARGB_8888).asImageBitmap()
}
