package app.twicast.tv.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

/** The storm keeps its frame rate: the time spent computing a frame comes off the wait before the next one. */
class StormPauseTest {

    @Test
    fun `a frame computed in 40 ms waits only the rest of its slot`() {
        assertEquals(43L, stormPause(frameMillis = 83, spentMillis = 40))
    }

    @Test
    fun `a frame that took longer than its slot is followed at once`() {
        assertEquals(0L, stormPause(frameMillis = 83, spentMillis = 120))
    }
}

/** The storm's clock follows real time, so clouds and snow keep their speed when a frame comes late. */
class StormStepTest {

    @Test
    fun `a late frame moves the clouds by the time that really passed`() {
        assertEquals(0.12f, stormStep(120), 0.0001f)
    }

    @Test
    fun `after a long stall the storm does not leap`() {
        assertEquals(0.25f, stormStep(3_000), 0.0001f)
    }
}
