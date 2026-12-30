package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.ThemePreset
import com.vela.launcher.domain.model.ThemeSettings
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

data class ResolvedPalette(
    val isDark: Boolean,
    val surfaceArgb: Long,
    val cardSurfaceArgb: Long,
    val primaryArgb: Long,
    val accentArgb: Long,
    val textPrimaryArgb: Long,
    val textSecondaryArgb: Long,
    val dividerArgb: Long
)

/**
 * Resolves coherent palettes from preset themes or wallpaper-extracted colors,
 * enforcing WCAG contrast thresholds so text never becomes unreadable.
 */
object ThemeEngine {

    fun resolvePalette(settings: ThemeSettings): ResolvedPalette {
        val base = presetPalette(settings.preset)
        if (!settings.adaptToWallpaper || settings.extractedPrimaryArgb == null) {
            return base
        }

        val adaptedPrimary = ensureContrast(
            foreground = settings.extractedPrimaryArgb,
            background = base.surfaceArgb,
            minRatio = 4.5,
            fallback = base.primaryArgb
        )
        val adaptedAccent = ensureContrast(
            foreground = settings.extractedAccentArgb ?: adaptedPrimary,
            background = base.cardSurfaceArgb,
            minRatio = 3.0,
            fallback = base.accentArgb
        )
        return base.copy(primaryArgb = adaptedPrimary, accentArgb = adaptedAccent)
    }

    fun presetPalette(preset: ThemePreset): ResolvedPalette = when (preset) {
        ThemePreset.AURORA_DARK -> ResolvedPalette(
            isDark = true,
            surfaceArgb = 0xFF0B1120,
            cardSurfaceArgb = 0xFF151F35,
            primaryArgb = 0xFF38BDF8,
            accentArgb = 0xFF818CF8,
            textPrimaryArgb = 0xFFF1F5F9,
            textSecondaryArgb = 0xFF94A3B8,
            dividerArgb = 0xFF233252
        )
        ThemePreset.DAYLIGHT_PAPER -> ResolvedPalette(
            isDark = false,
            surfaceArgb = 0xFFF8FAFC,
            cardSurfaceArgb = 0xFFFFFFFF,
            primaryArgb = 0xFF0284C7,
            accentArgb = 0xFF0F766E,
            textPrimaryArgb = 0xFF0F172A,
            textSecondaryArgb = 0xFF475569,
            dividerArgb = 0xFFE2E8F0
        )
        ThemePreset.EMERALD_SAGE -> ResolvedPalette(
            isDark = true,
            surfaceArgb = 0xFF071A17,
            cardSurfaceArgb = 0xFF102A25,
            primaryArgb = 0xFF34D399,
            accentArgb = 0xFF6EE7B7,
            textPrimaryArgb = 0xFFECFDF5,
            textSecondaryArgb = 0xFFA7F3D0,
            dividerArgb = 0xFF1B433B
        )
        ThemePreset.AMBER_DUSK -> ResolvedPalette(
            isDark = true,
            surfaceArgb = 0xFF1B120C,
            cardSurfaceArgb = 0xFF2A1D15,
            primaryArgb = 0xFFFBBF24,
            accentArgb = 0xFFFB7185,
            textPrimaryArgb = 0xFFFFFBEB,
            textSecondaryArgb = 0xFFD6C3B3,
            dividerArgb = 0xFF422E21
        )
        ThemePreset.MIDNIGHT_GLASS -> ResolvedPalette(
            isDark = true,
            surfaceArgb = 0xFF05070B,
            cardSurfaceArgb = 0xFF111622,
            primaryArgb = 0xFFA78BFA,
            accentArgb = 0xFF22D3EE,
            textPrimaryArgb = 0xFFF8FAFC,
            textSecondaryArgb = 0xFF9CA3AF,
            dividerArgb = 0xFF1F2937
        )
    }

    fun contrastRatio(argb1: Long, argb2: Long): Double {
        val l1 = relativeLuminance(argb1)
        val l2 = relativeLuminance(argb2)
        val bright = max(l1, l2)
        val dark = min(l1, l2)
        return (bright + 0.05) / (dark + 0.05)
    }

    private fun ensureContrast(
        foreground: Long,
        background: Long,
        minRatio: Double,
        fallback: Long
    ): Long {
        return if (contrastRatio(foreground, background) >= minRatio) foreground else fallback
    }

    private fun relativeLuminance(argb: Long): Double {
        val r = ((argb shr 16) and 0xFF) / 255.0
        val g = ((argb shr 8) and 0xFF) / 255.0
        val b = (argb and 0xFF) / 255.0

        fun linearize(c: Double): Double =
            if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

        return 0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b)
    }
}
