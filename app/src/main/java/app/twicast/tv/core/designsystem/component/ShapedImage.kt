package app.twicast.tv.core.designsystem.component

import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.Shader
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.size.Scale
import coil3.toBitmap
import app.twicast.tv.core.designsystem.image.rememberImageScale
import kotlin.math.roundToInt

/**
 * A picture with rounded corners (or a circle), drawn as one [shape] filled with the picture. Clipping a picture
 * to a rounded shape is what a TV GPU pays most for: on the Ugoos in 4K it cost ~9 ms of every home frame (38 → 29).
 * A shape painted with the picture is one plain draw. [placeholder] fills the shape until the picture comes.
 * [alpha] and [colorFilter] go into that one draw too: no layer (Modifier.alpha would render into its own buffer).
 */
@Composable
fun ShapedImage(
    url: String?,
    shape: Shape,
    placeholder: Color,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
) {
    val context = LocalContext.current
    var sizePx by remember { mutableStateOf(IntSize.Zero) }
    val scale = rememberImageScale()
    // Loaded at the size it is shown (at most 1080p sharp): the painter itself is never drawn, so it cannot learn
    // a size on its own.
    val request = remember(url, sizePx, scale) {
        val w = (sizePx.width * scale).roundToInt()
        val h = (sizePx.height * scale).roundToInt()
        if (url == null || w <= 0 || h <= 0) {
            null
        } else {
            ImageRequest.Builder(context).data(url).size(w, h).scale(Scale.FILL).build()
        }
    }
    val painter = rememberAsyncImagePainter(request)
    val state by painter.state.collectAsState()
    val bitmap = remember(state) { (state as? AsyncImagePainter.State.Success)?.result?.image?.toBitmap() }
    Spacer(
        modifier
            .onSizeChanged { sizePx = it }
            .drawWithCache {
                val outline = shape.createOutline(size, layoutDirection, this)
                val picture = bitmap?.let { b ->
                    val crop = centerCrop(b.width, b.height, size.width, size.height)
                    val matrix = Matrix().apply {
                        setScale(crop.scale, crop.scale)
                        postTranslate(crop.dx, crop.dy)
                    }
                    ShaderBrush(BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply { setLocalMatrix(matrix) })
                }
                onDrawBehind {
                    if (picture == null) {
                        drawOutline(outline, placeholder, alpha = alpha)
                    } else {
                        drawOutline(outline, picture, alpha = alpha, colorFilter = colorFilter)
                    }
                }
            },
    )
}

/** How a picture is scaled and shifted to cover its box, as ContentScale.Crop: centered, nothing left empty. */
internal data class Crop(val scale: Float, val dx: Float, val dy: Float)

internal fun centerCrop(imageWidth: Int, imageHeight: Int, boxWidth: Float, boxHeight: Float): Crop {
    val scale = maxOf(boxWidth / imageWidth, boxHeight / imageHeight)
    return Crop(scale, (boxWidth - imageWidth * scale) / 2f, (boxHeight - imageHeight * scale) / 2f)
}
