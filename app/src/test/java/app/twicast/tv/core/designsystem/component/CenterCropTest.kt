package app.twicast.tv.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

/** A picture painted into its shape covers the box like ContentScale.Crop: centered, no empty edges. */
class CenterCropTest {

    @Test
    fun `a wide picture fills the height and is centered sideways`() {
        val crop = centerCrop(imageWidth = 400, imageHeight = 100, boxWidth = 100f, boxHeight = 100f)

        assertEquals(1f, crop.scale, 0.001f)
        assertEquals(-150f, crop.dx, 0.001f)
        assertEquals(0f, crop.dy, 0.001f)
    }

    @Test
    fun `a small preview is scaled up to cover a 16 by 9 box`() {
        val crop = centerCrop(imageWidth = 320, imageHeight = 180, boxWidth = 640f, boxHeight = 360f)

        assertEquals(2f, crop.scale, 0.001f)
        assertEquals(0f, crop.dx, 0.001f)
        assertEquals(0f, crop.dy, 0.001f)
    }

    @Test
    fun `a tall avatar fills the width and is centered vertically`() {
        val crop = centerCrop(imageWidth = 100, imageHeight = 300, boxWidth = 50f, boxHeight = 50f)

        assertEquals(0.5f, crop.scale, 0.001f)
        assertEquals(0f, crop.dx, 0.001f)
        assertEquals(-50f, crop.dy, 0.001f)
    }
}
