package app.twicast.tv.core.designsystem.component

import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import app.twicast.tv.core.designsystem.theme.TwiDimens
import app.twicast.tv.core.designsystem.theme.TwiTheme
import app.twicast.tv.core.designsystem.theme.TwiThemeConfig

private const val HighlightEnd = 0.4f

/**
 * Dark glass over video (canvas: "Тёмное стекло"): the player's island, panels and notices. A translucent tint,
 * a light rim and a soft highlight at the top — no blur, so it looks the same on Android 11.
 */
@Composable
fun Modifier.glassOverVideo(shape: Shape, alpha: Float? = null): Modifier {
    val tokens = TwiThemeConfig.effects
    val tint = TwiTheme.colors.overlay
    val base = background(if (alpha != null) tint.copy(alpha = alpha) else tint, shape)
    val lit = if (tokens.glassHighlightAlpha > 0f) {
        base.background(Brush.verticalGradient(0f to Color.White.copy(alpha = tokens.glassHighlightAlpha), HighlightEnd to Color.Transparent), shape)
    } else {
        base
    }
    return lit
        .frostGrain(shape)
        .border(TwiDimens.OutlineWidth, Color.White.copy(alpha = tokens.glassRimAlpha), shape)
}

/**
 * A card or panel of the app: a solid surface. With "Эффекты интерфейса" it is opaque too (no glass: a see-through
 * pane redrawn with every storm frame cost the TV GPU about five layers per pixel) and gets a hairline rim.
 */
@Composable
fun Modifier.twiSurface(shape: Shape): Modifier {
    val colors = TwiTheme.colors
    if (TwiTheme.effects && LocalOverVideo.current) return glassButton(shape)
    val solid = background(colors.surface, shape)
    return if (TwiTheme.effects) solid.border(TwiDimens.OutlineWidth, colors.outline, shape) else solid
}

/** Over the video (the player provides true): buttons and plates stay frosted glass, as before. */
val LocalOverVideo = staticCompositionLocalOf { false }

/** Frost on a button over the video: a faint light tint the picture shows through, grain and a light rim. */
private const val OverVideoFrostAlpha = 0.10f

@Composable
private fun Modifier.glassButton(shape: Shape): Modifier {
    val rim = Color.White.copy(alpha = TwiThemeConfig.effects.glassRimAlpha)
    return background(Color.White.copy(alpha = OverVideoFrostAlpha), shape)
        .frostGrain(shape)
        .border(TwiDimens.OutlineWidth, rim, shape)
}

/** Grain inside the player's glass: matte, not clear. Drawn from one shared tiled noise bitmap. */
private const val FrostGrainAlpha = 0.03f
private val sharedGrain by lazy { grainBitmap() }

@Composable
private fun Modifier.frostGrain(shape: Shape): Modifier = drawWithCache {
    val brush = ShaderBrush(ImageShader(sharedGrain, TileMode.Repeated, TileMode.Repeated))
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    onDrawBehind { clipPath(path) { drawRect(brush, alpha = FrostGrainAlpha) } }
}
