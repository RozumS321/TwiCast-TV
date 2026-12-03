package app.twicast.tv.feature.home

import org.junit.Assert.assertEquals
import org.junit.Test

class StaleHintTest {
    private val minute = 60_000L

    @Test fun `fresh rows say nothing`() {
        assertEquals(null, staleMinutes(updatedAtMillis = 10 * minute, nowMillis = 14 * minute))
    }

    @Test fun `rows five minutes old and older say how old`() {
        assertEquals(5L, staleMinutes(updatedAtMillis = 10 * minute, nowMillis = 15 * minute))
        assertEquals(7L, staleMinutes(updatedAtMillis = 10 * minute, nowMillis = 17 * minute + 30_000))
    }

    @Test fun `rows never stamped say nothing`() {
        assertEquals(null, staleMinutes(updatedAtMillis = 0, nowMillis = 99 * minute))
    }
}
