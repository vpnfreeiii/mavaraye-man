package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LetterBreakdown
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.HighFrequencySadGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterBreakdownCard(
    breakdowns: List<LetterBreakdown>,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPersian) "تفکیک حروف و اوزان ابجد" else "Letter Calculation Breakdown",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isPersian) "${breakdowns.size} حرف" else "${breakdowns.size} Letters",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (item in breakdowns) {
                    SingleLetterTile(item = item, isPersian = isPersian)
                }
            }

            // Note on special 0 rule
            val hasZeroLetters = breakdowns.any { it.isZeroSpecialLetter }
            if (hasZeroLetters) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CosmicGold.copy(alpha = 0.12f))
                        .border(1.dp, CosmicGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isPersian)
                            "★ حروف گ، چ، پ، ژ طبق قواعد اصیل علوم غریبه دارای ارزش عددی صفر (۰) محاسبه شده‌اند."
                        else
                            "★ Special letters (G, Ch, P, Zh) are strictly calculated as ZERO (0) per esoteric rules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CosmicGold,
                        fontSize = 11.sp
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
    val borderColor = when {
        item.isZeroSpecialLetter -> CosmicGold
        item.isTashdid -> CosmicPurple
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    val tileBg = if (item.isZeroSpecialLetter) {
        CosmicGold.copy(alpha = 0.1f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tileBg)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Character Glyph
        Text(
            text = item.character.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (item.isZeroSpecialLetter) CosmicGold else MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Kabir Value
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
                color = if (item.isZeroSpecialLetter) CosmicGold else MaterialTheme.colorScheme.primary,
                fontSize = 11.sp
            )
        }

        // Saghir Value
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
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 10.sp
            )
        }

        // Special Badge
        if (item.isZeroSpecialLetter) {
            Text(
                text = "۰ (صفر)",
                style = MaterialTheme.typography.labelSmall,
                color = CosmicGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        } else if (item.isTashdid) {
            Text(
                text = if (isPersian) "تشدید" else "Tashdid",
                style = MaterialTheme.typography.labelSmall,
                color = CosmicPurple,
                fontSize = 8.sp
            )
        }
    }
}
