package app.twicast.tv.core.designsystem

import app.twicast.tv.core.designsystem.theme.DarkTwiColorScheme
import app.twicast.tv.core.designsystem.theme.LightTwiColorScheme
import app.twicast.tv.core.designsystem.theme.TwiThemeConfig
import app.twicast.tv.core.designsystem.theme.withLightStormSurfaces
import app.twicast.tv.core.designsystem.theme.withStormSurfaces
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** No glass over the storm: plates are opaque, so nothing behind them has to be redrawn into them. */
class SolidSurfacesTest {

    private val dark = DarkTwiColorScheme.withStormSurfaces(TwiThemeConfig.effects)
    private val light = LightTwiColorScheme.withLightStormSurfaces(TwiThemeConfig.effects)

    @Test
    fun `plates over the dark storm are opaque`() {
        assertEquals(1f, dark.surface.alpha)
        assertEquals(1f, dark.surfaceVariant.alpha)
    }

    @Test
    fun `plates over the light storm are opaque`() {
        assertEquals(1f, light.surface.alpha)
        assertEquals(1f, light.surfaceVariant.alpha)
    }

    @Test
    fun `a plate stands apart from the room behind it`() {
        assertNotEquals(dark.background, dark.surface)
        assertNotEquals(light.background, light.surface)
    }
}
