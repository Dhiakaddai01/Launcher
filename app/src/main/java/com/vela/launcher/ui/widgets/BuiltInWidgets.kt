package com.vela.launcher.ui.widgets

import android.appwidget.AppWidgetHost
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vela.launcher.data.WidgetsRepository
import com.vela.launcher.domain.model.BuiltInWidgetType
import com.vela.launcher.domain.model.WidgetStack
import com.vela.launcher.ui.i18n.VelaLocal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WidgetStackCard(
    stack: WidgetStack,
    batteryPercent: Int,
    quickNoteText: String,
    widgetsRepository: WidgetsRepository,
    onCycleStack: (Int) -> Unit,
    onUpdateQuickNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = VelaLocal.strings
    if (stack.items.isEmpty()) return

    val safeIndex = stack.activeIndex.coerceIn(0, stack.items.lastIndex)
    val activeItem = stack.items[safeIndex]

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activeItem.providerLabel.ifBlank { stack.title },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                if (stack.items.size > 1) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { onCycleStack(-1) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous widget")
                        }
                        stack.items.forEachIndexed { idx, _ ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == safeIndex) 8.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx == safeIndex) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    )
                            )
                        }
                        IconButton(
                            onClick = { onCycleStack(1) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next widget")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when {
                activeItem.builtInType != null -> {
                    BuiltInWidgetBody(
                        type = activeItem.builtInType,
                        batteryPercent = batteryPercent,
                        quickNoteText = quickNoteText,
                        onUpdateQuickNote = onUpdateQuickNote,
                        isArabic = strings.isArabic
                    )
                }
                activeItem.appWidgetId != null -> {
                    SystemAppWidgetContainer(
                        appWidgetId = activeItem.appWidgetId,
                        appWidgetHost = widgetsRepository.appWidgetHost,
                        widgetsRepository = widgetsRepository
                    )
                }
            }
        }
    }
}

@Composable
fun BuiltInWidgetBody(
    type: BuiltInWidgetType,
    batteryPercent: Int,
    quickNoteText: String,
    onUpdateQuickNote: (String) -> Unit,
    isArabic: Boolean
) {
    val now = remember { Date() }
    val locale = if (isArabic) Locale("ar") else Locale.getDefault()
    val timeStr = remember(isArabic) { SimpleDateFormat("HH:mm", locale).format(now) }
    val dateStr = remember(isArabic) { SimpleDateFormat("EEEE, d MMM", locale).format(now) }

    when (type) {
        BuiltInWidgetType.CLOCK_DATE -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Column {
                Text(timeStr, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(dateStr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        BuiltInWidgetType.WEATHER -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp))
            Column {
                Text(
                    text = if (isArabic) "بطاقة الطقس الذكية" else "Smart Weather Card",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isArabic) "أضف أداة الطقس للنظام أو مصدر RSS محلي" else "Pair a system Weather AppWidget or RSS feed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        BuiltInWidgetType.BATTERY -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Column {
                Text("$batteryPercent%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = if (isArabic) "مستوى بطارية الجهاز" else "Device battery level",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        BuiltInWidgetType.CALENDAR -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            Column {
                Text(dateStr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (isArabic) "تقويم اليوم" else "Today's date overview",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        BuiltInWidgetType.NOTES -> {
            var draft by remember(quickNoteText) { mutableStateOf(quickNoteText) }
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(if (isArabic) "ملاحظة سريعة" else "Quick Note", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = {
                        draft = it
                        onUpdateQuickNote(it)
                    },
                    placeholder = {
                        Text(if (isArabic) "اكتب ملاحظة تحفظ تلقائياً..." else "Write a note (auto-saved)...")
                    },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        BuiltInWidgetType.MEDIA -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(30.dp))
            Column {
                Text(
                    text = if (isArabic) "بطاقة الوسائط" else "Media Card",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (isArabic) "شغّل تطبيق الموسيقى المفضل لديك" else "Launch your preferred media player",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        BuiltInWidgetType.PHOTOS -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            Column {
                Text(
                    text = if (isArabic) "إطار الصور" else "Photo Frame",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (isArabic) "اختر أداة صور النظام أو ملصق صورة" else "Add a system Gallery widget or photo sticker",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SystemAppWidgetContainer(
    appWidgetId: Int,
    appWidgetHost: AppWidgetHost,
    widgetsRepository: WidgetsRepository
) {
    val strings = VelaLocal.strings
    val info = remember(appWidgetId) { widgetsRepository.getAppWidgetInfo(appWidgetId) }

    if (info == null) {
        Text(
            text = if (strings.isArabic) "لم تعد هذه الأداة متاحة (ربما أُزيل تطبيقها)." else "Widget unavailable (provider may have been uninstalled).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
        return
    }

    AndroidView(
        factory = { ctx ->
            appWidgetHost.createView(ctx, appWidgetId, info).apply {
                setAppWidget(appWidgetId, info)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
    )
}
