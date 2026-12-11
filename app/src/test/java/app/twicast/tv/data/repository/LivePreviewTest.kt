package app.twicast.tv.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** A live preview gets a new address every few minutes, so a card shows the stream's current frame. */
class LivePreviewTest {

    private val template = "https://static-cdn.jtvnw.net/previews-ttv/live_user_kotofey-{width}x{height}.jpg"

    @Test
    fun `within five minutes the address stays and the cached picture is used`() {
        assertEquals(freshLivePreview(template, 0), freshLivePreview(template, LivePreviewRefreshMillis - 1))
    }

    @Test
    fun `after five minutes the address changes and a new frame is loaded`() {
        assertNotEquals(freshLivePreview(template, 0), freshLivePreview(template, LivePreviewRefreshMillis))
    }

    @Test
    fun `the size placeholders survive for the card to fill in`() {
        assertEquals("$template?t=2", freshLivePreview(template, 2 * LivePreviewRefreshMillis))
    }

    @Test
    fun `no preview stays empty`() {
        assertEquals("", freshLivePreview("", 0))
    }
}
