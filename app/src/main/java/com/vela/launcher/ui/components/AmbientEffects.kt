package com.vela.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.vela.launcher.domain.engine.ResolvedPalette

/**
 * Liquid Glass Edge Light effect inspired by wallpaper accent colors.
 * Respects reduceMotion by rendering a static soft edge glow when motion is reduced.
 */
@Composable
fun LiquidGlassEdgeOverlay(
    palette: ResolvedPalette,
    enabled: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val phase = if (reduceMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "liquid_glass")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glass_phase"
        )
        animated
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val primary = Color(palette.primaryArgb).copy(alpha = 0.28f + 0.14f * phase)
        val accent = Color(palette.accentArgb).copy(alpha = 0.22f + 0.14f * (1f - phase))
        val brush = Brush.linearGradient(
            colors = listOf(primary, accent, primary),
            start = Offset(0f, size.height * phase),
            end = Offset(size.width, size.height * (1f - phase))
        )
        drawRoundRect(
            brush = brush,
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
            style = Stroke(width = 3.dp.toPx())
        )
    }
}

private data class RainDrop(val xFraction: Float, val yOffset: Float, val speed: Float, val length: Float)

/**
 * Lightweight optional rain effect that respects reduceMotion.
 */
@Composable
fun AmbientRainOverlay(
    enabled: Boolean,
    reduceMotion: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    if (!enabled || reduceMotion) return

    val drops = remember {
        List(28) { idx ->
            RainDrop(
                xFraction = ((idx * 37) % 100) / 100f,
                yOffset = ((idx * 53) % 100) / 100f,
                speed = 0.6f + (idx % 4) * 0.25f,
                length = 18f + (idx % 3) * 10f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "rain")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val dropColor = tint.copy(alpha = 0.18f)
        for (drop in drops) {
            val x = drop.xFraction * size.width
            val y = ((drop.yOffset + progress * drop.speed) % 1f) * size.height
            drawLine(
                color = dropColor,
                start = Offset(x, y),
                end = Offset(x - 4f, y + drop.length),
                strokeWidth = 1.6f
            )
        }
    }
}
