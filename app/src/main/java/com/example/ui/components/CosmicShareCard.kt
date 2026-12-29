package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbjadCalculationResult
import com.example.model.NameEnergyType
import com.example.ui.theme.ElementAir
import com.example.ui.theme.ElementEarth
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater
import com.example.ui.theme.LocalCosmicPalette

/**
 * کارت شناسنامه کیهانی برای اشتراک.
 * این کارت ممکن است به صورت تصویر گرفته شود، پس کاملاً ثابت است:
 * هیچ انیمیشن بی‌پایان یا پس‌زمینه متحرکی داخل آن نیست.
 */
@Composable
fun CosmicShareCard(
    result: AbjadCalculationResult,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val palette = LocalCosmicPalette.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val elementColor = when (result.cosmicProfile?.elementEn) {
        "Fire" -> if (isDark) ElementFire else Color(0xFFC2410C)
        "Earth" -> if (isDark) ElementEarth else Color(0xFF4D7C0F)
        "Air" -> if (isDark) ElementAir else Color(0xFF0369A1)
        "Water" -> if (isDark) ElementWater else Color(0xFF4338CA)
        else -> MaterialTheme.colorScheme.primary
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cosmic_share_card"),
        contentPadding = PaddingValues(18.dp)
    ) {
        // سربرگ سحابی ثابت با ستاره‌های ثابت و نام برنامه
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            palette.primary.copy(alpha = 0.20f),
                            elementColor.copy(alpha = 0.16f),
                            palette.secondary.copy(alpha = 0.18f)
                        )
                    )
                )
                .border(
                    1.5.dp,
                    Brush.linearGradient(
                        palette.borderGradient.map { it.copy(alpha = 0.65f) }
                    ),
                    RoundedCornerShape(20.dp)
                )
        ) {
            StaticStarfield(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp)),
                starColor = palette.primary
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ChannelLogo(size = 56.dp, glow = false)

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "ماورای من" else "Mavaraye Man",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(contentAlignment = Alignment.Center) {
                    ZodiacWheel(
                        modifier = Modifier.size(176.dp),
                        selectedIndex = result.cosmicProfile?.let {
                            (it.zodiacNumber - 1).coerceIn(0, 11)
                        },
                        animateRotation = false
                    )
                    GlyphBadge(
                        glyph = result.cosmicProfile?.zodiacSymbol ?: "✦",
                        color = elementColor,
                        size = 58.dp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = result.inputName + (if (!result.motherName.isNullOrBlank()) " (${if (isPersian) "فرزند " else "child of "}${result.motherName})" else ""),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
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
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CosmicStatBadge(
                        label = if (isPersian) "ابجد کبیر" else "Abjad Kabir",
                        value = result.kabirSum.toString(),
                        color = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    CosmicStatBadge(
                        label = if (isPersian) "ابجد صغیر" else "Abjad Saghir",
                        value = result.saghirSum.toString(),
                        color = palette.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    if (result.totalCombinedKabir != null) {
                        CosmicStatBadge(
                            label = if (isPersian) "مجموع دو طالع" else "Combined Sum",
                            value = result.totalCombinedKabir.toString(),
                            color = elementColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (result.cosmicProfile != null) {
            val p = result.cosmicProfile
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isPersian) p.esotericSummaryFa else p.esotericSummaryEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EnergyStatusBadge(
                text = when (result.personNameEnergy) {
                    NameEnergyType.SAD -> if (isPersian) "وضعیت نام شخص: سعد" else "Person Name Status: Sa'd"
                    NameEnergyType.NAHS -> if (isPersian) "وضعیت نام شخص: نحس" else "Person Name Status: Nahs"
                    NameEnergyType.UNKNOWN -> if (isPersian) "وضعیت نام شخص: نامشخص" else "Person Name Status: Undefined"
                },
                status = result.personNameEnergy,
                isDark = isDark
            )

            if (result.motherNameEnergy != null) {
                EnergyStatusBadge(
                    text = when (result.motherNameEnergy) {
                        NameEnergyType.SAD -> if (isPersian) "وضعیت نام مادر: سعد" else "Mother Name Status: Sa'd"
                        NameEnergyType.NAHS -> if (isPersian) "وضعیت نام مادر: نحس" else "Mother Name Status: Nahs"
                        NameEnergyType.UNKNOWN -> if (isPersian) "وضعیت نام مادر: نامشخص" else "Mother Name Status: Undefined"
                    },
                    status = result.motherNameEnergy,
                    isDark = isDark
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (isPersian) {
                "شناسنامه کیهانی از «ماورای من»"
            } else {
                "Cosmic profile by Mavaraye Man"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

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
                    .testTag("copy_results_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (isPersian) "کپی متن" else "Copy Text")
            }

            GradientButton(
                text = if (isPersian) "اشتراک‌گذاری" else "Share Card",
                onClick = {
                    val text = formatProfileForExport(result, isPersian)
                    shareText(context, text, if (isPersian) "شناسنامه ماورای من" else "Mavaraye Man Profile")
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("share_results_button"),
                icon = Icons.Default.Share
            )
        }
    }
}

/** ستاره‌های ثابت و بدون حرکت؛ برای گرفتن تصویر از کارت امن است. */
@Composable
private fun StaticStarfield(modifier: Modifier = Modifier, starColor: Color) {
    Canvas(modifier = modifier) {
        // جای ستاره‌ها ثابت و از پیش تعیین‌شده است تا هر بار یکسان دیده شوند.
        val stars = listOf(
            0.06f to 0.10f, 0.16f to 0.32f, 0.24f to 0.08f, 0.34f to 0.22f,
            0.44f to 0.06f, 0.56f to 0.14f, 0.66f to 0.05f, 0.76f to 0.26f,
            0.86f to 0.10f, 0.94f to 0.34f, 0.10f to 0.58f, 0.90f to 0.62f,
            0.20f to 0.86f, 0.38f to 0.94f, 0.62f to 0.90f, 0.80f to 0.84f,
            0.50f to 0.40f, 0.08f to 0.82f, 0.95f to 0.88f, 0.30f to 0.62f
        )
        stars.forEachIndexed { index, (x, y) ->
            drawCircle(
                color = starColor.copy(alpha = if (index % 3 == 0) 0.5f else 0.28f),
                radius = if (index % 4 == 0) 2.4f else 1.5f,
                center = Offset(size.width * x, size.height * y)
            )
        }
    }
}

@Composable
private fun EnergyStatusBadge(text: String, status: NameEnergyType, isDark: Boolean) {
    val color = when (status) {
        NameEnergyType.SAD -> if (isDark) Color(0xFF34D399) else Color(0xFF047857)
        NameEnergyType.NAHS -> MaterialTheme.colorScheme.error
        NameEnergyType.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun CosmicStatBadge(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CosmicDetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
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
            appendLine("✧ ماورای من | شناسنامه ارتعاش و طالع کیهانی ✧")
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
            appendLine("✧ Mavaraye Man | Cosmic Astrological Profile ✧")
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
