package app.twicast.tv.core.designsystem.image

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pictures are loaded at most 1080p sharp: half the size on a 4K screen, as is on 1080p and smaller. */
class ImageScaleTest {

    @Test
    fun `a 4K screen loads pictures at half size`() {
        assertEquals(0.5f, imageScale(3840f), 0.0001f)
    }

    @Test
    fun `a 1080p screen loads pictures at full size`() {
        assertEquals(1f, imageScale(1920f), 0.0001f)
    }

    @Test
    fun `a 720p screen is never upscaled`() {
        assertEquals(1f, imageScale(1280f), 0.0001f)
    }
}
