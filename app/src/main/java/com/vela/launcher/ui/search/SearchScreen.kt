package com.vela.launcher.ui.search

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.vela.launcher.domain.engine.MathEvaluator
import com.vela.launcher.domain.engine.QuickActionType
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.InstalledApp
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.components.AppIconTile
import com.vela.launcher.ui.i18n.VelaLocal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp, String?) -> Drawable?,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCommitHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenFolder: (HomeFolder) -> Unit,
    onOpenSettings: () -> Unit,
    onPinApp: (InstalledApp) -> Unit,
    onDialContact: (String) -> Unit,
    onQuickAction: (QuickActionType) -> Unit,
    onOpenWebSearch: (String) -> Unit,
    onRequestContactsPermission: () -> Unit,
    onStartVoiceSearch: () -> Unit,
    onCopiedNotice: (String) -> Unit
) {
    val strings = VelaLocal.strings
    val settings = state.persisted.settings
    val palette = ThemeEngine.resolvePalette(settings.theme)
    val output = state.searchOutput
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(palette.surfaceArgb).copy(alpha = 0.95f))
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
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(strings.searchPlaceholder) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onCommitHistory(state.searchQuery)
                        val firstApp = output.apps.firstOrNull()
                        if (firstApp != null) {
                            onLaunchApp(firstApp)
                        } else if (output.webSearchUrl != null) {
                            onOpenWebSearch(output.webSearchUrl)
                        }
                    }
                ),
                trailingIcon = {
                    Row {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                            }
                        }
                        IconButton(onClick = onStartVoiceSearch) {
                            Icon(Icons.Rounded.Mic, contentDescription = strings.voiceSearch)
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.searchQuery.isBlank() && settings.searchHistoryEnabled && state.persisted.searchHistory.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isArabic) "عمليات البحث الأخيرة" else "Recent searches",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onClearHistory) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                            Text(if (strings.isArabic) "مسح" else "Clear")
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.persisted.searchHistory.forEach { term ->
                            AssistChip(
                                onClick = { onQueryChange(term) },
                                label = { Text(term) }
                            )
                        }
                    }
                }
            }

            // Inline Math Result with Copy button
            when (val math = output.mathResult) {
                is MathEvaluator.EvalResult.Success -> item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Rounded.Calculate, contentDescription = strings.mathResultLabel, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(strings.mathResultLabel, style = MaterialTheme.typography.labelMedium)
                                    Text("= ${math.formatted}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(math.formatted))
                                    onCopiedNotice(strings.copiedNotice)
                                }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = strings.copyValue)
                            }
                        }
                    }
                }
                is MathEvaluator.EvalResult.SyntaxError -> item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                    ) {
                        Text(
                            text = "${strings.mathResultLabel}: ${math.message}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                MathEvaluator.EvalResult.NotAMathExpression -> Unit
            }

            // Offline Unit Conversion Result
            output.unitConversion?.let { conv ->
                item {
                    val resultText = "${conv.outputValueFormatted} ${conv.targetUnitLabel}"
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = strings.unitConverterLabel, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("${strings.unitConverterLabel} • ${conv.inputSummary}", style = MaterialTheme.typography.labelMedium)
                                    Text("= $resultText", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(resultText))
                                    onCopiedNotice(strings.copiedNotice)
                                }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = strings.copyValue)
                            }
                        }
                    }
                }
            }

            // App Matches
            if (output.apps.isNotEmpty()) {
                item {
                    Text(
                        text = strings.appsSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(output.apps.take(15), key = { it.id }) { app ->
                            AppIconTile(
                                app = app,
                                iconPackPackage = settings.theme.iconPackPackage,
                                iconShape = settings.theme.iconShape,
                                iconSizeDp = settings.theme.iconSizeDp,
                                notificationCount = state.notificationBadges[app.packageName] ?: 0,
                                showNotificationCount = settings.showNotificationCounts,
                                monochromeIcons = settings.theme.monochromeIcons,
                                loadIcon = loadIcon,
                                onClick = {
                                    onCommitHistory(state.searchQuery)
                                    onLaunchApp(app)
                                },
                                onLongClick = { onPinApp(app) }
                            )
                        }
                    }
                }
            }

            // Matching Home Folders
            if (output.folders.isNotEmpty()) {
                item {
                    Text(
                        text = strings.foldersSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        output.folders.forEach { folder ->
                            AssistChip(
                                onClick = { onOpenFolder(folder) },
                                label = { Text("${folder.iconEmoji} ${folder.name}") },
                                leadingIcon = { Icon(Icons.Rounded.Folder, contentDescription = null) }
                            )
                        }
                    }
                }
            }

            // Launcher Settings Hits
            if (output.settingHits.isNotEmpty()) {
                item {
                    Text(
                        text = strings.settingsSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        output.settingHits.forEach { hit ->
                            AssistChip(
                                onClick = onOpenSettings,
                                label = { Text(if (strings.isArabic) hit.titleAr else hit.titleEn) },
                                leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) }
                            )
                        }
                    }
                }
            }

            // Contacts Matches or Explicit Permission Card
            if (settings.searchContactsEnabled) {
                if (!state.hasContactsPermission) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(strings.contactsPermissionTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(strings.contactsPermissionDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Button(onClick = onRequestContactsPermission) {
                                    Text(strings.grantPermission)
                                }
                            }
                        }
                    }
                } else if (output.contacts.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.contactsSection,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(output.contacts, key = { it.id }) { contact ->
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text(contact.displayName, style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = contact.phoneNumber ?: (if (strings.isArabic) "بلا رقم هاتف" else "No phone number"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (!contact.phoneNumber.isNullOrBlank()) {
                                    IconButton(onClick = { onDialContact(contact.phoneNumber) }) {
                                        Icon(Icons.Rounded.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions
            if (output.quickActions.isNotEmpty()) {
                item {
                    Text(
                        text = strings.quickActionsSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        output.quickActions.forEach { action ->
                            AssistChip(
                                onClick = { onQuickAction(action.type) },
                                label = { Text(if (strings.isArabic) action.titleAr else action.titleEn) },
                                leadingIcon = { Icon(Icons.Rounded.FlashOn, contentDescription = null) }
                            )
                        }
                    }
                }
            }

            // Web Search Action
            val webUrl = output.webSearchUrl
            if (webUrl != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onCommitHistory(state.searchQuery)
                                onOpenWebSearch(webUrl)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = "${strings.webSearchPrefix} \"${output.query}\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = settings.webSearchEngine.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (state.searchQuery.isNotBlank() &&
                output.apps.isEmpty() &&
                output.folders.isEmpty() &&
                output.settingHits.isEmpty() &&
                output.contacts.isEmpty() &&
                output.quickActions.isEmpty() &&
                output.unitConversion == null &&
                output.mathResult is MathEvaluator.EvalResult.NotAMathExpression
            ) {
                item {
                    Text(
                        text = strings.noResults,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
