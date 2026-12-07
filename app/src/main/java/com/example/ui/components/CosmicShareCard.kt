package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbjadCalculationResult
import com.example.ui.theme.CosmicDarkSurfaceVariant
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicGoldDark
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.ElementAir
import com.example.ui.theme.ElementEarth
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater
import com.example.ui.theme.HighFrequencySadGreen
import com.example.ui.theme.LowFrequencyNahsRed
import com.example.ui.theme.NeutralMotaadelAmber

@Composable
fun CosmicShareCard(
    result: AbjadCalculationResult,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val elementColor = when (result.cosmicProfile?.elementEn) {
        "Fire" -> ElementFire
        "Earth" -> ElementEarth
        "Air" -> ElementAir
        "Water" -> ElementWater
        else -> CosmicGold
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cosmic_share_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Celestial Card Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Cosmic Astrological Symbol
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(elementColor.copy(alpha = 0.35f), Color.Transparent)
                                )
                            )
                            .border(1.5.dp, elementColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = result.cosmicProfile?.zodiacSymbol ?: "✧",
                            fontSize = 32.sp,
                            color = elementColor
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = result.inputName + (if (!result.motherName.isNullOrBlank()) " (${if (isPersian) "فرزند " else "child of "}${result.motherName})" else ""),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (result.cosmicProfile != null) {
                        Text(
                            text = if (isPersian)
                                "طالع: ${result.cosmicProfile.zodiacNameFa} • عنصر: ${result.cosmicProfile.elementFa}"
                            else
                                "Zodiac: ${result.cosmicProfile.zodiacNameEn} • Element: ${result.cosmicProfile.elementEn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = elementColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Numbers Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CosmicStatBadge(
                            label = if (isPersian) "ابجد کبیر" else "Abjad Kabir",
                            value = result.kabirSum.toString(),
                            color = CosmicGold
                        )
                        CosmicStatBadge(
                            label = if (isPersian) "ابجد صغیر" else "Abjad Saghir",
                            value = result.saghirSum.toString(),
                            color = CosmicPurple
                        )
                        if (result.totalCombinedKabir != null) {
                            CosmicStatBadge(
                                label = if (isPersian) "مجموع دو طالع" else "Combined Sum",
                                value = result.totalCombinedKabir.toString(),
                                color = elementColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Ruling Planet & Temperament details
            if (result.cosmicProfile != null) {
                val p = result.cosmicProfile
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CosmicDetailItem(
                        label = if (isPersian) "کوکب حاکم" else "Ruling Planet",
                        value = (if (isPersian) p.rulingPlanetFa else p.rulingPlanetEn) + " ${p.planetSymbol}",
                        modifier = Modifier.weight(1f)
                    )
                    CosmicDetailItem(
                        label = if (isPersian) "طبع و مزاج" else "Temperament",
                        value = if (isPersian) p.temperamentFa else p.temperamentEn,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CosmicDetailItem(
                        label = if (isPersian) "سنگ کیهانی" else "Cosmic Gem",
                        value = if (isPersian) p.cosmicGemFa else p.cosmicGemEn,
                        modifier = Modifier.weight(1f)
                    )
                    CosmicDetailItem(
                        label = if (isPersian) "فلز هماهنگ" else "Cosmic Metal",
                        value = if (isPersian) p.cosmicMetalFa else p.cosmicMetalEn,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CosmicDetailItem(
                        label = if (isPersian) "روز قوت" else "Power Day",
                        value = if (isPersian) p.planetaryDayFa else p.planetaryDayEn,
                        modifier = Modifier.weight(1f)
                    )
                    CosmicDetailItem(
                        label = if (isPersian) "رنگ هاله" else "Aura Color",
                        value = if (isPersian) p.cosmicColorFa else p.cosmicColorEn,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Esoteric Summary
                Text(
                    text = if (isPersian) p.esotericSummaryFa else p.esotericSummaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            // Name Energy Badges (Clean, distinct, and without long texts or percentages)
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Person Name Badge
                val personStatusText = when (result.personNameEnergy) {
                    com.example.model.NameEnergyType.SAD -> if (isPersian) "وضعیت نام شخص: سعد" else "Person Name Status: Sa'd"
                    com.example.model.NameEnergyType.NAHS -> if (isPersian) "وضعیت نام شخص: نحس" else "Person Name Status: Nahs"
                    com.example.model.NameEnergyType.UNKNOWN -> if (isPersian) "وضعیت نام شخص: نامشخص" else "Person Name Status: Undefined"
                }
                val personColor = when (result.personNameEnergy) {
                    com.example.model.NameEnergyType.SAD -> HighFrequencySadGreen
                    com.example.model.NameEnergyType.NAHS -> LowFrequencyNahsRed
                    com.example.model.NameEnergyType.UNKNOWN -> Color.Gray
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(personColor.copy(alpha = 0.12f))
                        .border(1.dp, personColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(personColor)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = personStatusText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = personColor
                        )
                    }
                }

                // 2. Mother Name Badge (if mother name provided)
                if (result.motherNameEnergy != null) {
                    val motherStatusText = when (result.motherNameEnergy) {
                        com.example.model.NameEnergyType.SAD -> if (isPersian) "وضعیت نام مادر: سعد" else "Mother Name Status: Sa'd"
                        com.example.model.NameEnergyType.NAHS -> if (isPersian) "وضعیت نام مادر: نحس" else "Mother Name Status: Nahs"
                        com.example.model.NameEnergyType.UNKNOWN -> if (isPersian) "وضعیت نام مادر: نامشخص" else "Mother Name Status: Undefined"
                    }
                    val motherColor = when (result.motherNameEnergy) {
                        com.example.model.NameEnergyType.SAD -> HighFrequencySadGreen
                        com.example.model.NameEnergyType.NAHS -> LowFrequencyNahsRed
                        com.example.model.NameEnergyType.UNKNOWN -> Color.Gray
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(motherColor.copy(alpha = 0.12f))
                            .border(1.dp, motherColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(motherColor)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = motherStatusText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = motherColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons: Copy Text & Share Profile
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val text = formatProfileForExport(result, isPersian)
                        clipboardManager.setText(AnnotatedString(text))
                        Toast.makeText(
                            context,
                            if (isPersian) "نتایج کپی شد" else "Results copied to clipboard",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_results_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isPersian) "کپی متن" else "Copy Text")
                }

                Button(
                    onClick = {
                        val text = formatProfileForExport(result, isPersian)
                        shareText(context, text, if (isPersian) "شناسنامه کیهانی ابجد" else "Cosmic Abjad Profile")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_results_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicGold,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isPersian) "اشتراک‌گذاری" else "Share Card")
                }
            }
        }
    }
}

@Composable
private fun CosmicStatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun CosmicDetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(vertical = 2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatProfileForExport(res: AbjadCalculationResult, isPersian: Boolean): String {
    return buildString {
        if (isPersian) {
            appendLine("✧ شناسنامه ارتعاش و طالع کیهانی ✧")
            appendLine("نام: ${res.inputName}")
            if (!res.motherName.isNullOrBlank()) {
                appendLine("نام مادر: ${res.motherName}")
            }
            appendLine("ابجد کبیر: ${res.kabirSum}")
            appendLine("ابجد صغیر: ${res.saghirSum}")
            if (res.totalCombinedKabir != null) {
                appendLine("مجموع ابجد کبیر: ${res.totalCombinedKabir}")
            }
            res.cosmicProfile?.let {
                appendLine("برج فلکی (طالع): ${it.zodiacNameFa} ${it.zodiacSymbol}")
                appendLine("عنصر: ${it.elementFa} | کوکب حاکم: ${it.rulingPlanetFa} ${it.planetSymbol}")
                appendLine("طبع و مزاج: ${it.temperamentFa}")
                appendLine("سنگ هماهنگ: ${it.cosmicGemFa} | فلز: ${it.cosmicMetalFa}")
                appendLine("روز قوت: ${it.planetaryDayFa}")
            }
            val pStatus = when (res.personNameEnergy) {
                com.example.model.NameEnergyType.SAD -> if (isPersian) "وضعیت نام شخص: سعد" else "Person Name Status: Sa'd"
                com.example.model.NameEnergyType.NAHS -> if (isPersian) "وضعیت نام شخص: نحس" else "Person Name Status: Nahs"
                com.example.model.NameEnergyType.UNKNOWN -> if (isPersian) "وضعیت نام شخص: نامشخص" else "Person Name Status: Undefined"
            }
            appendLine(pStatus)
            if (res.motherNameEnergy != null) {
                val mStatus = when (res.motherNameEnergy) {
                    com.example.model.NameEnergyType.SAD -> if (isPersian) "وضعیت نام مادر: سعد" else "Mother Name Status: Sa'd"
                    com.example.model.NameEnergyType.NAHS -> if (isPersian) "وضعیت نام مادر: نحس" else "Mother Name Status: Nahs"
                    com.example.model.NameEnergyType.UNKNOWN -> if (isPersian) "وضعیت نام مادر: نامشخص" else "Mother Name Status: Undefined"
                }
                appendLine(mStatus)
            }
        } else {
            appendLine("✧ Cosmic Astrological Profile ✧")
            appendLine("Name: ${res.inputName}")
            if (!res.motherName.isNullOrBlank()) {
                appendLine("Mother's Name: ${res.motherName}")
            }
            appendLine("Abjad Kabir: ${res.kabirSum}")
            appendLine("Abjad Saghir: ${res.saghirSum}")
            if (res.totalCombinedKabir != null) {
                appendLine("Combined Sum: ${res.totalCombinedKabir}")
            }
            res.cosmicProfile?.let {
                appendLine("Zodiac Sign: ${it.zodiacNameEn} ${it.zodiacSymbol}")
                appendLine("Element: ${it.elementEn} | Ruling Planet: ${it.rulingPlanetEn} ${it.planetSymbol}")
                appendLine("Temperament: ${it.temperamentEn}")
                appendLine("Cosmic Gem: ${it.cosmicGemEn} | Metal: ${it.cosmicMetalEn}")
                appendLine("Power Day: ${it.planetaryDayEn}")
            }
            val pStatus = when (res.personNameEnergy) {
                com.example.model.NameEnergyType.SAD -> "Person Name Status: Sa'd"
                com.example.model.NameEnergyType.NAHS -> "Person Name Status: Nahs"
                com.example.model.NameEnergyType.UNKNOWN -> "Person Name Status: Undefined"
            }
            appendLine(pStatus)
            if (res.motherNameEnergy != null) {
                val mStatus = when (res.motherNameEnergy) {
                    com.example.model.NameEnergyType.SAD -> "Mother Name Status: Sa'd"
                    com.example.model.NameEnergyType.NAHS -> "Mother Name Status: Nahs"
                    com.example.model.NameEnergyType.UNKNOWN -> "Mother Name Status: Undefined"
                }
                appendLine(mStatus)
            }
        }
    }
}

private fun shareText(context: Context, text: String, subject: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, subject))
}
