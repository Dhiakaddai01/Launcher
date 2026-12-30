package com.vela.launcher.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.content.FileProvider
import com.vela.launcher.domain.engine.ResolvedPalette
import com.vela.launcher.domain.model.HomeShortcut
import com.vela.launcher.domain.model.LauncherSettings
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a privacy-safe visual card of the user's Home Screen layout for sharing.
 * Never exports contacts, notification counts, or private widget contents.
 */
object ShareLayoutHelper {

    fun shareHomeLayout(
        context: Context,
        settings: LauncherSettings,
        palette: ResolvedPalette,
        shortcuts: List<HomeShortcut>,
        includeAppLabels: Boolean
    ): Result<Intent> = runCatching {
        val width = 1080
        val height = 1600
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                palette.surfaceArgb.toInt(),
                palette.cardSurfaceArgb.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textPrimaryArgb.toInt()
            textSize = 54f
            isFakeBoldText = true
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textSecondaryArgb.toInt()
            textSize = 32f
        }
        canvas.drawText("Vela Launcher Setup", 84f, 130f, titlePaint)
        canvas.drawText(
            "Theme: ${settings.theme.preset.name} • Grid: ${settings.gridColumns} cols",
            84f,
            188f,
            subtitlePaint
        )

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.cardSurfaceArgb.toInt()
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.primaryArgb.toInt()
        }

        // Draw preview phone frame
        val frameRect = RectF(160f, 260f, width - 160f, height - 140f)
        canvas.drawRoundRect(frameRect, 64f, 64f, cardPaint)

        val visibleShortcuts = shortcuts.take(12)
        val cols = settings.gridColumns.coerceIn(3, 5)
        val startX = 240f
        val cellWidth = (frameRect.width() - 160f) / cols
        val startY = frameRect.bottom - 420f

        visibleShortcuts.forEachIndexed { index, shortcut ->
            val col = index % cols
            val row = index / cols
            val cx = startX + col * cellWidth + cellWidth / 2f
            val cy = startY + row * 130f
            canvas.drawCircle(cx, cy, 34f, accentPaint)
            if (includeAppLabels) {
                val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.textPrimaryArgb.toInt()
                    textSize = 22f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(shortcut.label.take(10), cx, cy + 62f, labelPaint)
            }
        }

        val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(shareDir, "vela_layout_share.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Vela Launcher Home Setup")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
