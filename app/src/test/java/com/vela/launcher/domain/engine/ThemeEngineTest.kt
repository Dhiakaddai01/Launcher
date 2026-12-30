package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.ThemePreset
import com.vela.launcher.domain.model.ThemeSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeEngineTest {

    @Test
    fun rejectsLowContrastExtractedColorAndKeepsFallback() {
        // Dark surface with very dark extracted primary -> fails 4.5 contrast, falls back to preset primary
        val settings = ThemeSettings(
            preset = ThemePreset.AURORA_DARK,
            adaptToWallpaper = true,
            extractedPrimaryArgb = 0xFF0E1424
        )
        val resolved = ThemeEngine.resolvePalette(settings)
        val fallback = ThemeEngine.presetPalette(ThemePreset.AURORA_DARK)
        assertEquals(fallback.primaryArgb, resolved.primaryArgb)
    }

    @Test
    fun acceptsHighContrastExtractedColor() {
        val brightCyan = 0xFF22D3EE
        val settings = ThemeSettings(
            preset = ThemePreset.AURORA_DARK,
            adaptToWallpaper = true,
            extractedPrimaryArgb = brightCyan
        )
        val resolved = ThemeEngine.resolvePalette(settings)
        assertEquals(brightCyan, resolved.primaryArgb)
        assertTrue(ThemeEngine.contrastRatio(resolved.textPrimaryArgb, resolved.surfaceArgb) >= 4.5)
    }
}
