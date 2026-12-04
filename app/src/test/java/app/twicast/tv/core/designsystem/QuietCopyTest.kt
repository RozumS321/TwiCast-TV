package app.twicast.tv.core.designsystem

import androidx.compose.ui.text.font.FontWeight
import app.twicast.tv.core.designsystem.theme.DefaultTwiTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The quiet voice of the interface: no shouting labels, no full stops on one-line messages, two weights. */
class QuietCopyTest {

    private val locales = listOf("values", "values-ru", "values-uk")

    private fun strings(locale: String): Map<String, String> =
        File("src/main/res/$locale").listFiles { f -> f.name.startsWith("strings") && f.extension == "xml" }!!
            .flatMap { Regex("""<string name="([a-z_]+)">([^<]*)</string>""").findAll(it.readText()).toList() }
            .associate { it.groupValues[1] to it.groupValues[2] }

    @Test
    fun `status labels and overlines are in sentence case`() {
        val keys = listOf("badge_live", "player_recording_badge", "follow_overline", "login_overline")
        locales.forEach { locale ->
            val s = strings(locale)
            keys.forEach { key ->
                val text = s.getValue(key)
                assertFalse("$locale/$key is in caps: $text", text.length > 1 && text == text.uppercase())
            }
        }
    }

    @Test
    fun `one-sentence messages have no full stop`() {
        val keys = listOf(
            "empty_streams", "error_not_found", "channel_no_media",
            "categories_empty_filter", "category_streams_empty", "login_code_expired",
        )
        locales.forEach { locale ->
            val s = strings(locale)
            keys.forEach { key -> assertFalse("$locale/$key ends with a full stop", s.getValue(key).endsWith(".")) }
        }
    }

    @Test
    fun `menus are regular and only the current item is medium`() {
        val t = DefaultTwiTypography
        assertEquals(FontWeight.Normal, t.navigationLabel.fontWeight)
        assertEquals(FontWeight.Medium, t.navigationLabelActive.fontWeight)
        assertEquals(FontWeight.Normal, t.tab.fontWeight)
        assertEquals(FontWeight.Medium, t.tabActive.fontWeight)
        assertEquals(FontWeight.Normal, t.listItem.fontWeight)
    }

    @Test
    fun `no style is heavier than medium`() {
        val t = DefaultTwiTypography
        val styles = listOf(t.screenTitle, t.heroTitle, t.button, t.channelName, t.loginTitle, t.statValue, t.listTitle)
        assertTrue(styles.all { it.fontWeight!! <= FontWeight.Medium })
    }
}
