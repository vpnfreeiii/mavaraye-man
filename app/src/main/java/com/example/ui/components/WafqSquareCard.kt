package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.WafqSquare
import com.example.engine.WafqSquareResult
import com.example.model.AbjadCalculationResult
import com.example.ui.theme.LocalCosmicPalette

private data class WafqSource(
    val id: String,
    val labelFa: String,
    val labelEn: String,
    val total: Int
)

/**
 * کارت مربع وفق ابجد.
 *
 * عدد وفق از ابجد کبیر نام شخص، مجموع شخص و مادر، یا مجموع هر
 * سه نام گرفته می‌شود و با روش سنتی أس و جبر در وفق مثلث (۳×۳)
 * یا وفق مربع (۴×۴) قرار می‌گیرد.
 */
@Composable
fun WafqSquareCard(
    result: AbjadCalculationResult,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalCosmicPalette.current

    val sources = remember(result) {
        buildList {
            add(
                WafqSource(
                    id = "person",
                    labelFa = "نام شخص",
                    labelEn = "Person",
                    total = result.kabirSum
                )
            )
            result.totalCombinedKabir?.let { combined ->
                add(
                    WafqSource(
                        id = "combined",
                        labelFa = "شخص + مادر",
                        labelEn = "Person + Mother",
                        total = combined
                    )
                )
            }
            result.threeNameTotalKabir?.let { three ->
                add(
                    WafqSource(
                        id = "three",
                        labelFa = "هر سه نام",
                        labelEn = "All Three",
                        total = three
                    )
                )
            }
        }
    }

    var selectedSourceId by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    val source = sources.firstOrNull { it.id == selectedSourceId }
        ?: sources.firstOrNull { it.id == "combined" }
        ?: sources.first()

    var side by rememberSaveable { mutableStateOf(3) }
    val wafq = remember(source.total, side) {
        WafqSquare.build(total = source.total, side = side)
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wafq_square_card"),
        contentPadding = PaddingValues(18.dp)
    ) {
        SectionHeader(
            title = if (isPersian) "مربع وفق ابجد" else "Abjad Wafq Square",
            subtitle = if (isPersian) {
                "با روش سنتی أس و جبر"
            } else {
                "By the traditional base-and-correction method"
            },
            icon = Icons.Default.GridView
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = if (isPersian) "عدد وفق از کجا گرفته شود؟" else "Which number?",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sources.forEach { item ->
                WafqChoiceChip(
                    label = if (isPersian) item.labelFa else item.labelEn,
                    selected = item.id == source.id,
                    onClick = { selectedSourceId = item.id },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("wafq_source_${item.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WafqChoiceChip(
                label = if (isPersian) "مثلث ۳×۳" else "Triangle 3×3",
                selected = side == 3,
                onClick = { side = 3 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("wafq_size_3")
            )
            WafqChoiceChip(
                label = if (isPersian) "مربع ۴×۴" else "Square 4×4",
                selected = side == 4,
                onClick = { side = 4 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("wafq_size_4")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (wafq == null) {
            Text(
                text = if (isPersian) {
                    "برای وفق مثلث عدد باید دست‌کم ۱۵ و برای وفق مربع دست‌کم ۳۴ باشد. منبع یا اندازهٔ دیگری را انتخاب کنید."
                } else {
                    "A triangle wafq needs a number of at least 15 and a square wafq at least 34. Choose another source or size."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WafqStat(
                    label = if (isPersian) "عدد وفق" else "Wafq Number",
                    value = wafq.total.toString(),
                    color = palette.primary,
                    modifier = Modifier.weight(1f)
                )
                WafqStat(
                    label = if (isPersian) "مفتاح" else "Key",
                    value = wafq.key.toString(),
                    color = palette.secondary,
                    modifier = Modifier.weight(1f)
                )
                WafqStat(
                    label = if (isPersian) "مغلاق" else "Lock",
                    value = wafq.lock.toString(),
                    color = palette.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when {
                    wafq.correctionHouse == null && isPersian ->
                        "بدون جبر؛ تقسیم دقیق انجام شده است."
                    wafq.correctionHouse == null ->
                        "No correction; the division is exact."
                    isPersian ->
                        "جبر: ${wafq.remainder} در خانهٔ ${wafq.correctionHouse}"
                    else ->
                        "Correction: ${wafq.remainder} at house ${wafq.correctionHouse}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = source.id to side,
                transitionSpec = {
                    (fadeIn(animationSpec = CosmicMotion.entranceSpring) +
                        scaleIn(
                            animationSpec = CosmicMotion.pressSpring,
                            initialScale = 0.96f
                        ))
                        .togetherWith(fadeOut())
                },
                label = "wafqGridChange",
                modifier = Modifier.fillMaxWidth()
            ) {
                // جهت جدول همیشه چپ‌به‌راست می‌ماند تا الگوی سنتی
                // خانه‌ها در فارسی و انگلیسی یکسان دیده شود.
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Ltr
                ) {
                    WafqGrid(wafq = wafq, isPersian = isPersian)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (wafq.side == 3 && wafq.remainder > 0) {
                    if (isPersian) {
                        "در وفق مثلثِ دارای جبر، جمع سطرها و ستون‌ها دقیقاً عدد وفق است و یک قطر به اندازهٔ جبر تفاوت دارد؛ این همان روش سنتی جبر است."
                    } else {
                        "In a corrected triangle wafq, every row and column sums exactly to the wafq number and one diagonal differs by the correction; this is the traditional correction method."
                    }
                } else {
                    if (isPersian) {
                        "جمع هر سطر، ستون و هر دو قطر برابر عدد وفق است."
                    } else {
                        "Every row, column and both diagonals sum to the wafq number."
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            ShareChip(
                isFa = isPersian,
                shareText = buildWafqShareText(
                    wafq = wafq,
                    source = source,
                    isPersian = isPersian
                ),
                modifier = Modifier.testTag("wafq_share_button")
            )
        }
    }
}

@Composable
private fun WafqGrid(wafq: WafqSquareResult, isPersian: Boolean) {
    val palette = LocalCosmicPalette.current
    val centerHouse = if (wafq.side == 3) 5 else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wafq_grid"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        wafq.cells.forEachIndexed { rowIndex, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEachIndexed { columnIndex, value ->
                    val house = wafq.houses[rowIndex][columnIndex]
                    val isCorrection = house == wafq.correctionHouse
                    val isCenter = house == centerHouse
                    val accent = when {
                        isCorrection -> palette.tertiary
                        isCenter -> palette.secondary
                        else -> palette.primary
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        accent.copy(
                                            alpha = if (isCenter || isCorrection) {
                                                0.24f
                                            } else {
                                                0.12f
                                            }
                                        ),
                                        MaterialTheme.colorScheme.surfaceVariant
                                            .copy(alpha = 0.38f)
                                    )
                                )
                            )
                            .border(
                                width = if (isCenter || isCorrection) 1.5.dp else 1.dp,
                                color = accent.copy(
                                    alpha = if (isCenter || isCorrection) {
                                        0.75f
                                    } else {
                                        0.38f
                                    }
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = value.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = when {
                                    value >= 10000 -> 15.sp
                                    value >= 1000 -> 17.sp
                                    wafq.side == 3 -> 24.sp
                                    else -> 20.sp
                                },
                                maxLines = 1,
                                softWrap = false
                            )
                            if (isCorrection) {
                                Text(
                                    text = if (isPersian) "جبر" else "correction",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WafqChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCosmicPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .pressScale(pressed, pressedScale = 0.95f)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) {
                    palette.primary.copy(alpha = 0.18f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                }
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) {
                    palette.primary.copy(alpha = 0.72f)
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun WafqStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f))
            .border(
                width = 1.dp,
                color = color.copy(alpha = 0.42f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false
        )
    }
}

private fun buildWafqShareText(
    wafq: WafqSquareResult,
    source: WafqSource,
    isPersian: Boolean
): String {
    val grid = wafq.cells.joinToString(separator = "\n") { row ->
        row.joinToString(separator = "  ")
    }
    return if (isPersian) {
        buildString {
            appendLine("مربع وفق ابجد")
            appendLine("منبع عدد: ${source.labelFa}")
            appendLine("عدد وفق: ${wafq.total}")
            appendLine(
                "نوع وفق: " + if (wafq.side == 3) "مثلث ۳×۳" else "مربع ۴×۴"
            )
            appendLine("مفتاح: ${wafq.key} | مغلاق: ${wafq.lock}")
            if (wafq.correctionHouse != null) {
                appendLine(
                    "جبر: ${wafq.remainder} در خانهٔ ${wafq.correctionHouse}"
                )
            }
            appendLine()
            append(grid)
        }
    } else {
        buildString {
            appendLine("Abjad Wafq Square")
            appendLine("Number source: ${source.labelEn}")
            appendLine("Wafq number: ${wafq.total}")
            appendLine(
                "Type: " + if (wafq.side == 3) "Triangle 3×3" else "Square 4×4"
            )
            appendLine("Key: ${wafq.key} | Lock: ${wafq.lock}")
            if (wafq.correctionHouse != null) {
                appendLine(
                    "Correction: ${wafq.remainder} at house ${wafq.correctionHouse}"
                )
            }
            appendLine()
            append(grid)
        }
    }
}
