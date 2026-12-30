package com.vela.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.vela.launcher.domain.engine.ResolvedPalette
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.FontChoice
import com.vela.launcher.domain.model.ThemeSettings

val LocalResolvedPalette = staticCompositionLocalOf {
    ThemeEngine.presetPalette(com.vela.launcher.domain.model.ThemePreset.AURORA_DARK)
}

@Composable
fun VelaTheme(
    themeSettings: ThemeSettings,
    content: @Composable () -> Unit
) {
    val palette = ThemeEngine.resolvePalette(themeSettings)
    val fontFamily = when (themeSettings.fontChoice) {
        FontChoice.SYSTEM_DEFAULT -> FontFamily.Default
        FontChoice.SANS_CLEAN -> FontFamily.SansSerif
        FontChoice.SERIF_EDITORIAL -> FontFamily.Serif
        FontChoice.MONOSPACE_TECH -> FontFamily.Monospace
    }

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = Color(palette.primaryArgb),
            secondary = Color(palette.accentArgb),
            background = Color.Transparent,
            surface = Color(palette.cardSurfaceArgb).copy(alpha = themeSettings.cardOpacity),
            surfaceVariant = Color(palette.surfaceArgb).copy(alpha = 0.85f),
            onPrimary = Color(palette.surfaceArgb),
            onBackground = Color(palette.textPrimaryArgb),
            onSurface = Color(palette.textPrimaryArgb),
            onSurfaceVariant = Color(palette.textSecondaryArgb),
            outline = Color(palette.dividerArgb)
        )
    } else {
        lightColorScheme(
            primary = Color(palette.primaryArgb),
            secondary = Color(palette.accentArgb),
            background = Color.Transparent,
            surface = Color(palette.cardSurfaceArgb).copy(alpha = themeSettings.cardOpacity),
            surfaceVariant = Color(palette.surfaceArgb).copy(alpha = 0.90f),
            onPrimary = Color.White,
            onBackground = Color(palette.textPrimaryArgb),
            onSurface = Color(palette.textPrimaryArgb),
            onSurfaceVariant = Color(palette.textSecondaryArgb),
            outline = Color(palette.dividerArgb)
        )
    }

    val baseTypography = Typography()
    val typography = Typography(
        displayLarge = baseTypography.displayLarge.copy(fontFamily = fontFamily),
        headlineMedium = baseTypography.headlineMedium.copy(fontFamily = fontFamily),
        titleLarge = baseTypography.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = baseTypography.titleMedium.copy(fontFamily = fontFamily),
        bodyLarge = baseTypography.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = baseTypography.bodyMedium.copy(fontFamily = fontFamily),
        labelLarge = baseTypography.labelLarge.copy(fontFamily = fontFamily),
        labelSmall = baseTypography.labelSmall.copy(fontFamily = fontFamily)
    )

    CompositionLocalProvider(LocalResolvedPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
