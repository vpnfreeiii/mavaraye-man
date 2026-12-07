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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TraditionalZodiac
import com.example.engine.TraditionalZodiacProfile
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.ElementAir
import com.example.ui.theme.ElementEarth
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater

/**
 * کارت طالع سنتی.
 * فقط مقادیر جدول کلاسیک نمایش داده می‌شوند.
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
    val elementColor = when (profile.elementEn) {
        "Fire" -> ElementFire
        "Earth" -> ElementEarth
        "Air" -> ElementAir
        "Water" -> ElementWater
        else -> CosmicGold
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("traditional_zodiac_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                elementColor.copy(alpha = 0.18f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        elementColor.copy(alpha = 0.45f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        elementColor.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(1.5.dp, elementColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.signSymbol,
                            fontSize = 32.sp,
                            color = elementColor
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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
                        color = MaterialTheme.colorScheme.onSurface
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
                        color = elementColor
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ZodiacDetailItem(
                    label = if (isPersian) "عنصر" else "Element",
                    value = if (isPersian) profile.elementFa else profile.elementEn,
                    modifier = Modifier.weight(1f)
                )
                ZodiacDetailItem(
                    label = if (isPersian) "کیفیت برج" else "Quality",
                    value = if (isPersian) profile.qualityFa else profile.qualityEn,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ZodiacDetailItem(
                    label = if (isPersian) "طبع و مزاج" else "Temperament",
                    value = if (isPersian) profile.temperamentFa else profile.temperamentEn,
                    modifier = Modifier.weight(1f)
                )
                ZodiacDetailItem(
                    label = if (isPersian) "کوکب حاکم" else "Ruling Planet",
                    value = (if (isPersian) profile.planetFa else profile.planetEn) +
                        " " + profile.planetSymbol,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ZodiacDetailItem(
                    label = if (isPersian) "روز قوت" else "Power Day",
                    value = if (isPersian) profile.dayFa else profile.dayEn,
                    modifier = Modifier.weight(1f)
                )
                ZodiacDetailItem(
                    label = if (isPersian) "فلز منسوب" else "Metal",
                    value = if (isPersian) profile.metalFa else profile.metalEn,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isPersian) profile.summaryFa else profile.summaryEn,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(end = 6.dp)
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
