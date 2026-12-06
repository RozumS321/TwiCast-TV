package app.twicast.tv.core.designsystem.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

/**
 * Twitch image templates contain `{width}x{height}`. Requests exactly the slot size in pixels
 * (e.g. 360×203 for a 240 card on a 1080p TV) instead of a full-size preview.
 */
@Composable
fun rememberTwitchImageUrl(template: String, width: Dp, aspectRatio: Float): String {
    val density = LocalDensity.current
    val scale = rememberImageScale()
    return remember(template, width, aspectRatio, density, scale) {
        val widthPx = (with(density) { width.toPx() } * scale).roundToInt()
        val heightPx = (widthPx / aspectRatio).roundToInt()
        template
            // Some endpoints use the "%{width}" form; replace it first so "{width}" does not leave a stray "%".
            .replace("%{width}", widthPx.toString())
            .replace("%{height}", heightPx.toString())
            .replace("{width}", widthPx.toString())
            .replace("{height}", heightPx.toString())
    }
}

/**
 * Pictures are loaded at most at 1080p sharpness: on a 4K screen a preview at full size took four times the video
 * memory (~1.6 MB each on the Ugoos, ~58 MB of GPU memory on home) and looks the same from the sofa.
 */
internal fun imageScale(screenWidthPx: Float): Float = (FullHdWidthPx / screenWidthPx).coerceAtMost(1f)

private const val FullHdWidthPx = 1920f

@Composable
fun rememberImageScale(): Float {
    val widthPx = with(LocalDensity.current) { LocalConfiguration.current.screenWidthDp.toFloat() * density }
    return remember(widthPx) { if (widthPx > 0f) imageScale(widthPx) else 1f }
}
