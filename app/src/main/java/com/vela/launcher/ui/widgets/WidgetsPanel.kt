package com.vela.launcher.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vela.launcher.data.SystemWidgetProviderItem
import com.vela.launcher.data.WidgetsRepository
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.BuiltInWidgetType
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.i18n.VelaLocal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetsPanel(
    state: LauncherUiState,
    widgetsRepository: WidgetsRepository,
    onBack: () -> Unit,
    onCycleStack: (String, Int) -> Unit,
    onUpdateQuickNote: (String) -> Unit,
    onAddBuiltInWidget: (String, BuiltInWidgetType) -> Unit,
    onAddSystemWidget: (String, SystemWidgetProviderItem) -> Unit,
    onRemoveStackItem: (String, String) -> Unit
) {
    val strings = VelaLocal.strings
    val palette = ThemeEngine.resolvePalette(state.persisted.settings.theme)
    val primaryStack = state.persisted.widgetStacks.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(palette.surfaceArgb).copy(alpha = 0.94f))
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
            }
            Text(
                text = strings.widgets,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (primaryStack != null) {
                item {
                    WidgetStackCard(
                        stack = primaryStack,
                        batteryPercent = state.batteryPercent,
                        quickNoteText = state.persisted.settings.quickNoteText,
                        widgetsRepository = widgetsRepository,
                        onCycleStack = { delta -> onCycleStack(primaryStack.id, delta) },
                        onUpdateQuickNote = onUpdateQuickNote
                    )
                }

                item {
                    Text(
                        text = if (strings.isArabic) "عناصر المجموعة الحالية" else "Current Stack Items",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(primaryStack.items, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.providerLabel.ifBlank { item.builtInType?.name ?: "Widget" })
                            IconButton(onClick = { onRemoveStackItem(primaryStack.id, item.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove widget")
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (strings.isArabic) "Smart Widgets (إضافة بنقرة واحدة)" else "Smart Widgets (One-tap add)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BuiltInWidgetType.entries.forEach { widgetType ->
                            AssistChip(
                                onClick = { onAddBuiltInWidget(primaryStack.id, widgetType) },
                                label = { Text(widgetType.name.replace('_', ' ')) },
                                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (strings.isArabic) "أدوات تطبيقات Android" else "Android System Widgets",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (state.systemWidgetProviders.isEmpty()) {
                    item {
                        Text(
                            text = if (strings.isArabic) "لا توجد أدوات تطبيقات خارجية متاحة حالياً." else "No external app widgets available.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(state.systemWidgetProviders, key = { it.info.provider.flattenToString() }) { provider ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(provider.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "${provider.minWidthDp}×${provider.minHeightDp}dp • ${provider.packageName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onAddSystemWidget(primaryStack.id, provider) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = strings.addWidget)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
