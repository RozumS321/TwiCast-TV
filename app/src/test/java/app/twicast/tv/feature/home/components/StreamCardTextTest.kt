package app.twicast.tv.feature.home.components

import app.twicast.tv.data.model.Stream
import org.junit.Assert.assertEquals
import org.junit.Test

class StreamCardTextTest {
    private fun stream(title: String, category: String = "Minecraft") = Stream(
        id = "1", userId = "u", userLogin = "kotofey", channelName = "Kotofey", title = title,
        categoryId = "c", categoryName = category, viewerCount = 10, startedAtMillis = null,
        language = "ru", thumbnailTemplate = "", avatarUrl = null, tags = emptyList(),
    )

    @Test fun `card shows the stream title, channel and category under it`() {
        val s = stream("Строим замок")
        assertEquals("Строим замок", s.cardTitle())
        assertEquals("Kotofey · Minecraft", s.cardSubtitle())
    }

    @Test fun `empty title falls back to the channel`() {
        assertEquals("Kotofey", stream("  ").cardTitle())
    }

    @Test fun `no category leaves only the channel`() {
        assertEquals("Kotofey", stream("x", category = "").cardSubtitle())
    }
}
