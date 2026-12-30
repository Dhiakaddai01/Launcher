package com.vela.launcher.data

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class BuiltInWallpaperStyle(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val topColor: Int,
    val bottomColor: Int
) {
    AURORA("aurora", "Aurora Sky", "سماء الشفق", 0xFF0A192F.toInt(), 0xFF1D4E6E.toInt()),
    SUNSET("sunset", "Amber Dusk", "غسق العنبر", 0xFF2B1325.toInt(), 0xFF9A3412.toInt()),
    FOREST("forest", "Emerald Mist", "ضباب الزمرد", 0xFF071F1A.toInt(), 0xFF115E59.toInt()),
    SLATE("slate", "Minimal Slate", "رمادي هادئ", 0xFF0F172A.toInt(), 0xFF334155.toInt())
}

data class ExtractedWallpaperColors(
    val primaryArgb: Long?,
    val accentArgb: Long?
)

class WallpaperRepository(private val context: Context) {

    private val wallpaperManager = WallpaperManager.getInstance(context)
    private val backupFile = File(context.filesDir, "wallpaper_backup.png")

    fun hasBackup(): Boolean = backupFile.exists() && backupFile.length() > 0L

    suspend fun extractCurrentColors(): ExtractedWallpaperColors = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            val colors = runCatching {
                wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            }.getOrNull()
            if (colors != null) {
                val primary = colors.primaryColor.toArgb().toLong() and 0xFFFFFFFFL
                val secondary = (colors.secondaryColor ?: colors.primaryColor).toArgb().toLong() and 0xFFFFFFFFL
                return@withContext ExtractedWallpaperColors(primary, secondary)
            }
        }
        ExtractedWallpaperColors(null, null)
    }

    suspend fun backupCurrentWallpaper(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (wallpaperManager.wallpaperInfo != null) {
                throw IllegalStateException("Live wallpapers cannot be backed up as static images")
            }
            val drawable = readSystemWallpaperDrawableOrNull()
                ?: if (hasBackup()) {
                    return@runCatching Unit
                } else {
                    throw SecurityException(
                        "Android restricts reading the system wallpaper directly without special storage access. Apply a wallpaper inside Vela Launcher to save a local backup automatically."
                    )
                }
            val bitmap = drawable.toBitmap(
                width = drawable.intrinsicWidth.coerceIn(360, 1440),
                height = drawable.intrinsicHeight.coerceIn(640, 2560)
            )
            saveBackupBitmap(bitmap)
        }
    }

    @SuppressLint("MissingPermission")
    private fun readSystemWallpaperDrawableOrNull() = runCatching {
        wallpaperManager.drawable
    }.getOrNull()

    private fun saveBackupBitmap(bitmap: Bitmap) {
        FileOutputStream(backupFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
    }

    suspend fun restoreBackupWallpaper(): Result<ExtractedWallpaperColors> = withContext(Dispatchers.IO) {
        runCatching {
            if (!hasBackup()) {
                throw IllegalStateException("No wallpaper backup saved")
            }
            val bitmap = BitmapFactory.decodeFile(backupFile.absolutePath)
                ?: throw IllegalStateException("Saved wallpaper backup is corrupted")
            wallpaperManager.setBitmap(bitmap)
            extractPaletteFromBitmap(bitmap)
        }
    }

    suspend fun applyBuiltInWallpaper(style: BuiltInWallpaperStyle): Result<ExtractedWallpaperColors> =
        withContext(Dispatchers.IO) {
            runCatching {
                val width = 1080
                val height = 2400
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, width.toFloat(), height.toFloat(),
                        style.topColor, style.bottomColor, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
                saveBackupBitmap(bitmap)
                wallpaperManager.setBitmap(bitmap)
                extractPaletteFromBitmap(bitmap)
            }
        }

    suspend fun applyWallpaperFromUri(uri: Uri): Result<ExtractedWallpaperColors> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    throw IllegalArgumentException("Invalid or unreadable image file")
                }

                // Downsample very large images safely to avoid OOM
                var sampleSize = 1
                while (bounds.outWidth / sampleSize > 2160 || bounds.outHeight / sampleSize > 3840) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val bitmap = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: throw IllegalStateException("Unable to decode selected image")

                saveBackupBitmap(bitmap)
                wallpaperManager.setBitmap(bitmap)
                extractPaletteFromBitmap(bitmap)
            }
        }

    private fun extractPaletteFromBitmap(bitmap: Bitmap): ExtractedWallpaperColors {
        val palette = Palette.from(bitmap).generate()
        val primary = (palette.vibrantSwatch?.rgb ?: palette.dominantSwatch?.rgb)?.let {
            it.toLong() and 0xFFFFFFFFL
        }
        val accent = (palette.lightVibrantSwatch?.rgb ?: palette.mutedSwatch?.rgb)?.let {
            it.toLong() and 0xFFFFFFFFL
        }
        return ExtractedWallpaperColors(primary, accent)
    }
}
