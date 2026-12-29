package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TraditionalZodiac
import com.example.engine.TraditionalZodiacProfile
import com.example.ui.theme.ElementAir
import com.example.ui.theme.ElementEarth
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater

/**
 * کارت طالع سنتی با چرخ برج‌ها.
 * فقط مقادیر جدول کلاسیک نمایش داده می‌شوند؛ داده و منطق بدون تغییر است.
 */
@Composable
fun TraditionalZodiacCard(
    profile: TraditionalZodiacProfile,
    personName: String,
    motherName: String?,
    zodiacBaseSum: Int,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    // رنگ عنصر برای متن، در حالت روشن تیره‌تر می‌شود تا خوانا بماند.
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val elementColor = when (profile.elementEn) {
        "Fire" -> if (isDark) ElementFire else Color(0xFFC2410C)
        "Earth" -> if (isDark) ElementEarth else Color(0xFF4D7C0F)
        "Air" -> if (isDark) ElementAir else Color(0xFF0369A1)
        "Water" -> if (isDark) ElementWater else Color(0xFF4338CA)
        else -> MaterialTheme.colorScheme.primary
    }

    AnimatedEntrance(modifier = modifier) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("traditional_zodiac_card"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp)
        ) {
            SectionHeader(
                title = if (isPersian) "طالع سنتی" else "Traditional Zodiac",
                subtitle = if (isPersian) {
                    "بر پایه مجموع ابجد نام شخص و مادر"
                } else {
                    "From the Abjad sum of person and mother"
                },
                icon = Icons.Default.AutoAwesome
            )

            Spacer(modifier = Modifier.height(14.dp))

            // بخش اصلی: چرخ برج‌ها با برج انتخاب‌شده و نشان نماد آن
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                elementColor.copy(alpha = 0.14f),
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        elementColor.copy(alpha = 0.45f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ZodiacWheel(
                            modifier = Modifier.size(196.dp),
                            selectedIndex = (profile.signNumber - 1).coerceIn(0, 11)
                        )
                        GlyphBadge(
                            glyph = profile.signSymbol,
                            color = elementColor,
                            size = 62.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (motherName.isNullOrBlank()) {
                            personName
                        } else {
                            personName + " " +
                                (if (isPersian) "فرزند" else "child of") +
                                " " + motherName
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isPersian) {
                            "طالع: ${profile.signFa} (برج ${profile.signNumber})"
                        } else {
                            "Sign: ${profile.signEn} (No. ${profile.signNumber})"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = elementColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (isPersian) {
                            "مبنای محاسبه: $zodiacBaseSum ÷ ۱۲ ← باقی‌مانده ${profile.remainder}"
                        } else {
                            "Base: $zodiacBaseSum ÷ 12 = remainder ${profile.remainder}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZodiacDetailItem(
                    label = if (isPersian) "عنصر" else "Element",
                    value = if (isPersian) profile.elementFa else profile.elementEn,
                    accent = elementColor,
                    modifier = Modifier.weight(1f)
                )
                ZodiacDetailItem(
                    label = if (isPersian) "کیفیت برج" else "Quality",
                    value = if (isPersian) profile.qualityFa else profile.qualityEn,
                    accent = elementColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZodiacDetailItem(
                    label = if (isPersian) "طبع و مزاج" else "Temperament",
                    value = if (isPersian) profile.temperamentFa else profile.temperamentEn,
                    accent = elementColor,
                    modifier = Modifier.weight(1f)
                )
                ZodiacDetailItem(
                    label = if (isPersian) "کوکب حاکم" else "Ruling Planet",
                    value = (if (isPersian) profile.planetFa else profile.planetEn) +
                        " " + profile.planetSymbol,
                    accent = elementColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZodiacDetailItem(
                    label = if (isPersian) "روز قوت" else "Power Day",
                    value = if (isPersian) profile.dayFa else profile.dayEn,
                    accent = elementColor,
                    modifier = Modifier.weight(1f)
                )
                ZodiacDetailItem(
                    label = if (isPersian) "فلز منسوب" else "Metal",
                    value = if (isPersian) profile.metalFa else profile.metalEn,
                    accent = elementColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isPersian) profile.summaryFa else profile.summaryEn,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )

            Text(
                text = TraditionalZodiac.methodNote(isPersian),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ZodiacDetailItem(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(
                1.dp,
                accent.copy(alpha = 0.28f),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
