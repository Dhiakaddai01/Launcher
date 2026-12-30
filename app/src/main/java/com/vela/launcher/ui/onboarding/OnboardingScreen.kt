package com.vela.launcher.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.ThemePreset
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.i18n.VelaLocal

@Composable
fun OnboardingScreen(
    state: LauncherUiState,
    onSelectTheme: (ThemePreset) -> Unit,
    onToggleWallpaperAdapt: (Boolean) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onFinish: () -> Unit
) {
    val strings = VelaLocal.strings
    var step by remember { mutableIntStateOf(0) }
    val palette = ThemeEngine.resolvePalette(state.persisted.settings.theme)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(palette.surfaceArgb),
                        Color(palette.cardSurfaceArgb)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${step + 1} / 4",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onFinish) {
                    Text(if (strings.isArabic) "تخطي" else "Skip")
                }
            }

            when (step) {
                0 -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = if (strings.isArabic) "مرحباً بك في ${strings.appName}" else "Welcome to ${strings.appName}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (strings.isArabic) {
                            "تجربة شاشة رئيسية سريعة مصممة للاستخدام بيد واحدة، مع تصنيف تلقائي للتطبيقات، بحث ذكي، وأدوات قابلة للتخصيص."
                        } else {
                            "A fast, one-handed Android home experience with automatic app categorization, smart search, and modular widget stacks."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                1 -> Column(modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (strings.isArabic) "اختر المظهر والألوان" else "Choose your look",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ThemePreset.entries.forEach { preset ->
                        val p = ThemeEngine.presetPalette(preset)
                        val selected = state.persisted.settings.theme.preset == preset
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) Color(p.primaryArgb) else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .background(Color(p.cardSurfaceArgb))
                                .clickable { onSelectTheme(preset) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = preset.name.replace('_', ' '),
                                color = Color(p.textPrimaryArgb),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(p.primaryArgb))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isArabic) "تكييف الألوان مع الخلفية" else "Adapt colors to wallpaper",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = state.persisted.settings.theme.adaptToWallpaper,
                            onCheckedChange = onToggleWallpaperAdapt
                        )
                    }
                }

                2 -> Column(modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = strings.setDefaultHome,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (strings.isArabic) {
                            "لتعمل الشاشة الرئيسية عند الضغط على زر Home في النظام، عيّن فيلا لانشر كتطبيق Home الافتراضي. يمكنك تخطي هذه الخطوة وتجربته أولاً."
                        } else {
                            "Set Vela Launcher as your system Home app so pressing Home brings you here. You can skip and try it first."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    if (state.isDefaultLauncher) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(if (strings.isArabic) "مُعيّن بالفعل كـ Launcher افتراضي" else "Already set as Default Launcher")
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = onRequestDefaultLauncher,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.setDefaultHome)
                        }
                    }
                }

                else -> Column(modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (strings.isArabic) "الإيماءات والأذونات الاختيارية" else "Gestures & Optional Permissions",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val tips = if (strings.isArabic) {
                        listOf(
                            "• اسحب للأعلى لفتح صفحة التطبيقات المصنفة تلقائياً.",
                            "• اسحب لليسار أو اليمين للأدوات والأخبار.",
                            "• اضغط مطولاً على مساحة فارغة لتحرير الشاشة وإضافة ملصقات أو Widgets.",
                            "• تُطلب أذونات جهات الاتصال والإشعارات فقط عند استخدام ميزاتها."
                        )
                    } else {
                        listOf(
                            "• Swipe up to open your auto-categorized App Page.",
                            "• Swipe horizontally for Widgets and News.",
                            "• Long-press empty space to customize icons, stickers, and pages.",
                            "• Contacts, Notification Dots, and Accessibility are strictly opt-in."
                        )
                    }
                    tips.forEach { tip ->
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (strings.isArabic) "السابق" else "Back")
                    }
                }
                Button(
                    onClick = {
                        if (step < 3) step++ else onFinish()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (step < 3) {
                            if (strings.isArabic) "التالي" else "Next"
                        } else {
                            if (strings.isArabic) "ابدأ الاستخدام" else "Enter Home"
                        }
                    )
                }
            }
        }
    }
}
