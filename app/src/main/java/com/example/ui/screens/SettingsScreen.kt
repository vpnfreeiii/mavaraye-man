package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.viewmodel.AppNavDestination
import com.example.viewmodel.CosmicViewModel

@Composable
fun SettingsScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian
    val scrollState = rememberScrollState()

    BackHandler {
        viewModel.navigateTo(AppNavDestination.CALCULATOR)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(AppNavDestination.CALCULATOR) },
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isFa) "تنظیمات و قواعد محاسباتی" else "Settings & Esoteric Rules",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Appearance & Language Section
        SettingsSectionTitle(
            title = if (isFa) "زبان و ظاهر نرم‌افزار" else "Language & Interface",
            icon = Icons.Default.BrightnessMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Persian / English Switch
                SettingsToggleRow(
                    title = if (isFa) "زبان فارسی (RTL)" else "Persian Language (RTL)",
                    subtitle = if (isFa) "فعال‌سازی زبان فارسی و چیدمان راست به چپ" else "Enable Persian & Right-to-Left Layout",
                    checked = settings.isPersian,
                    onCheckedChange = { viewModel.toggleLanguage() },
                    testTag = "switch_language"
                )

                Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // Dark / Light Theme
                SettingsToggleRow(
                    title = if (isFa) "حالت شب کیهانی (Dark Mode)" else "Cosmic Dark Mode",
                    subtitle = if (isFa) "پوسته تیره با تم زرین و ستاره‌ای" else "Deep cosmic palette with starlight accents",
                    checked = settings.isDarkMode,
                    onCheckedChange = { viewModel.toggleDarkMode() },
                    testTag = "switch_dark_mode"
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Esoteric Calculation Rules
        SettingsSectionTitle(
            title = if (isFa) "قواعد محاسبه ابجد (علوم غریبه)" else "Esoteric Abjad Calculation Rules",
            icon = Icons.Default.Rule
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Tashdid rule
                SettingsToggleRow(
                    title = if (isFa) "محاسبه تشدید به عنوان دو حرف" else "Count Tashdid as Two Letters",
                    subtitle = if (isFa)
                        "در صورت فعال بودن، حرف مشدد دو بار با ارزش کامل جمع زده می‌شود"
                    else
                        "When active, duplicated consonants with Tashdid count twice in sum",
                    checked = settings.countTashdidAsTwo,
                    onCheckedChange = { viewModel.updateTashdidRule(it) },
                    testTag = "switch_tashdid"
                )

                Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // Hamza rule
                SettingsToggleRow(
                    title = if (isFa) "محاسبه همزه معادل الف (ارزش ۱)" else "Count Hamza as Alef (Value 1)",
                    subtitle = if (isFa)
                        "همزه روی پایه یا مستقل، با ارزش عددی ۱ (الف) احتساب می‌گردد"
                    else
                        "Hamza evaluated with numerical value 1 (Alef resonance)",
                    checked = settings.countHamzaAsAlef,
                    onCheckedChange = { viewModel.updateHamzaRule(it) },
                    testTag = "switch_hamza"
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Classical Esoteric Reference Box
        SettingsSectionTitle(
            title = if (isFa) "اصول بنیادین پیاده‌سازی شده" else "Implemented Esoteric Principles",
            icon = Icons.Default.Info
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .border(1.dp, CosmicGold.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Column {
                RuleItem(
                    number = "۱",
                    title = if (isFa) "حروف چهارگانه فاقد ابجد (گ، چ، پ، ژ)" else "Zero Value Letters (G, Ch, P, Zh)",
                    description = if (isFa)
                        "این حروف در الفبای کهن ابجد وجود نداشته و ارزش آن‌ها در کلیه محاسبات دقیقاً صفر (۰) لحاظ گردیده است."
                    else
                        "Persian letters G, Ch, P, Zh are strictly calculated with numerical value zero (0)."
                )
                Spacer(modifier = Modifier.height(10.dp))
                RuleItem(
                    number = "۲",
                    title = if (isFa) "استخراج طالع از مجموع نام و مادر" else "Zodiac Derivation (Sum % 12)",
                    description = if (isFa)
                        "طالع فلکی از باقی‌مانده تقسیم مجموع ابجد شخص و مادر بر ۱۲ به دست می‌آید (باقی‌مانده صفر معادل برج حوت)."
                    else
                        "Zodiac calculated by (Sum % 12), with remainder 0 corresponding to Pisces (12)."
                )
                Spacer(modifier = Modifier.height(10.dp))
                RuleItem(
                    number = "۳",
                    title = if (isFa) "ساعات کواکب با نظم کلدانی" else "Planetary Hours (Chaldean Order)",
                    description = if (isFa)
                        "تقسیم ساعات روز و شب به ۱۲ وقت نجومی بر اساس ترتیب فلکی سیارات: زحل، مشتری، مریخ، خورشید، زهره، عطارد، ماه."
                    else
                        "Day & night partitioned into 12 celestial hours following the ancient Chaldean sequence."
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingsSectionTitle(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CosmicGold,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun RuleItem(number: String, title: String, description: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "★ ",
            color = CosmicGold,
            fontSize = 14.sp
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}
