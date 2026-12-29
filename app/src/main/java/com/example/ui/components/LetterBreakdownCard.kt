package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LetterBreakdown
import com.example.ui.theme.LocalCosmicPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterBreakdownCard(
    breakdowns: List<LetterBreakdown>,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalCosmicPalette.current

    AnimatedEntrance(modifier = modifier) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = if (isPersian) {
                        "تفکیک حروف و اوزان ابجد"
                    } else {
                        "Letter Calculation Breakdown"
                    },
                    icon = Icons.Default.GridView,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.primary.copy(alpha = 0.16f))
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                palette.borderGradient.map { it.copy(alpha = 0.55f) }
                            ),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isPersian) {
                            "${breakdowns.size} حرف"
                        } else {
                            "${breakdowns.size} Letters"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                breakdowns.forEachIndexed { index, item ->
                    AnimatedEntrance(delayMillis = (index * 45).coerceAtMost(540)) {
                        SingleLetterTile(item = item, isPersian = isPersian)
                    }
                }
            }

            // یادداشت قانون صفر برای حروف ویژه
            val hasZeroLetters = breakdowns.any { it.isZeroSpecialLetter }
            if (hasZeroLetters) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.primary.copy(alpha = 0.13f))
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                palette.borderGradient.map { it.copy(alpha = 0.5f) }
                            ),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian)
                            "حروف گ، چ، پ، ژ طبق قواعد اصیل علوم غریبه دارای ارزش عددی صفر (۰) محاسبه شده‌اند."
                        else
                            "Special letters (G, Ch, P, Zh) are strictly calculated as ZERO (0) per esoteric rules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SingleLetterTile(
    item: LetterBreakdown,
    isPersian: Boolean
) {
    val palette = LocalCosmicPalette.current
    val accent = when {
        item.isZeroSpecialLetter -> palette.primary
        item.isTashdid -> palette.secondary
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        if (item.isZeroSpecialLetter) {
                            palette.primary.copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        },
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                )
            )
            .border(1.dp, accent, RoundedCornerShape(14.dp))
            .padding(horizontal = 11.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = item.character.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (item.isZeroSpecialLetter) {
                palette.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (isPersian) "کبیر: " else "K: ",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.valueKabir.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = palette.primary,
                fontSize = 11.sp
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (isPersian) "صغیر: " else "S: ",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.valueSaghir.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = palette.secondary,
                fontSize = 10.sp
            )
        }

        if (item.isZeroSpecialLetter) {
            Text(
                text = "۰ (صفر)",
                style = MaterialTheme.typography.labelSmall,
                color = palette.primary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        } else if (item.isTashdid) {
            Text(
                text = if (isPersian) "تشدید" else "Tashdid",
                style = MaterialTheme.typography.labelSmall,
                color = palette.secondary,
                fontSize = 8.sp
            )
        }
    }
}
