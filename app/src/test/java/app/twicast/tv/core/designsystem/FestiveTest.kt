package app.twicast.tv.core.designsystem

import app.twicast.tv.core.designsystem.component.Flakes
import app.twicast.tv.core.designsystem.component.bulbGlow
import app.twicast.tv.core.designsystem.component.flakeAt
import app.twicast.tv.core.designsystem.component.garlandBulbs
import app.twicast.tv.core.designsystem.theme.isFestiveSeason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FestiveTest {

    @Test
    fun `the season runs from the first of December to the fourteenth of January`() {
        assertFalse(isFestiveSeason(LocalDate.of(2026, 11, 30)))
        assertTrue(isFestiveSeason(LocalDate.of(2026, 12, 1)))
        assertTrue(isFestiveSeason(LocalDate.of(2026, 12, 31)))
        assertTrue(isFestiveSeason(LocalDate.of(2027, 1, 14)))
        assertFalse(isFestiveSeason(LocalDate.of(2027, 1, 15)))
        assertFalse(isFestiveSeason(LocalDate.of(2027, 7, 1)))
    }

    @Test
    fun `lamps hang across the whole width and never below the dip`() {
        val bulbs = garlandBulbs(width = 1280f, top = 3f, sag = 12f)
        assertTrue(bulbs.first().x > 0f && bulbs.last().x < 1280f)
        assertTrue(bulbs.all { it.y in 3f..15f })
        // Neighbours differ in colour.
        assertTrue(bulbs.zipWithNext().all { (a, b) -> a.color != b.color })
    }

    @Test
    fun `lamps dim and flare`() {
        val bulb = garlandBulbs(1280f, 3f, 12f).first()
        val glows = (0 until 100).map { bulbGlow(bulb, it * 0.1f) }
        assertTrue(glows.all { it in 0.55f..1f })
        assertTrue(glows.max() - glows.min() > 0.3f)
    }

    @Test
    fun `snow stays on screen and falls`() {
        val flake = Flakes.first()
        repeat(200) { step ->
            val p = flakeAt(flake, step * 0.5f)
            assertTrue(p.y in 0f..1f)
        }
        val start = flakeAt(flake, 0f).y
        val later = flakeAt(flake, 1f).y
        assertTrue(later > start || later < start - 0.5f) // fell, or wrapped back to the top
    }
}
