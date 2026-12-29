package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CalculationHistoryItem
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.CosmicBackground
import com.example.ui.components.Floaty
import com.example.ui.components.GlassCard
import com.example.ui.components.pressScale
import com.example.ui.theme.LocalCosmicPalette
import com.example.ui.components.GlyphBadge
import com.example.ui.components.SectionHeader
import com.example.viewmodel.CosmicViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FILTER_ALL = "ALL"
private const val FILTER_ABJAD = "ABJAD"
private const val FILTER_NATAL = "NATAL"
private const val FILTER_COMPAT = "COMPATIBILITY"

@Composable
fun HistoryScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian
    val historyItems by viewModel.historyItems.collectAsState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showClearDialog by remember { mutableStateOf(false) }
    var activeFilter by remember { mutableStateOf(FILTER_ALL) }

    val abjadCount = historyItems.count { it.type == "ABJAD" || it.type == "COSMIC" }
    val natalCount = historyItems.count { it.type == "NATAL" }
    val compatCount = historyItems.count { it.type == "COMPATIBILITY" }

    val visibleItems = when (activeFilter) {
        FILTER_ABJAD -> historyItems.filter { it.type == "ABJAD" || it.type == "COSMIC" }
        FILTER_NATAL -> historyItems.filter { it.type == "NATAL" }
        FILTER_COMPAT -> historyItems.filter { it.type == "COMPATIBILITY" }
        else -> historyItems
    }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackground(modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = if (isFa) {
                        "تاریخچه محاسبات (${historyItems.size})"
                    } else {
                        "History (${historyItems.size})"
                    },
                    subtitle = if (isFa) {
                        "همه نتیجه‌ها فقط روی همین گوشی ذخیره می‌شوند"
                    } else {
                        "Every result stays only on this phone"
                    },
                    icon = Icons.Default.History,
                    modifier = Modifier.weight(1f)
                )

                if (historyItems.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear All",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (historyItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                AnimatedEntrance(delayMillis = 60) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryFilterChip(
                        label = (if (isFa) "همه" else "All") + " (${historyItems.size})",
                        selected = activeFilter == FILTER_ALL,
                        onClick = { activeFilter = FILTER_ALL }
                    )
                    HistoryFilterChip(
                        label = (if (isFa) "ابجد" else "Abjad") + " ($abjadCount)",
                        selected = activeFilter == FILTER_ABJAD,
                        onClick = { activeFilter = FILTER_ABJAD }
                    )
                    HistoryFilterChip(
                        label = (if (isFa) "زایچه" else "Natal") + " ($natalCount)",
                        selected = activeFilter == FILTER_NATAL,
                        onClick = { activeFilter = FILTER_NATAL }
                    )
                    HistoryFilterChip(
                        label = (if (isFa) "سازگاری" else "Match") + " ($compatCount)",
                        selected = activeFilter == FILTER_COMPAT,
                        onClick = { activeFilter = FILTER_COMPAT }
                    )
                }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (visibleItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedEntrance {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Floaty {
                                GlyphBadge(
                                    glyph = "✦",
                                    color = LocalCosmicPalette.current.primary,
                                    size = 72.dp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (historyItems.isEmpty()) {
                                    if (isFa) "تاریخچه‌ای ثبت نشده است" else "No history items yet"
                                } else {
                                    if (isFa) "در این دسته چیزی ثبت نشده" else "Nothing in this category"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isFa)
                                    "نتیجه هر محاسبه، چند لحظه بعد از پایان تایپ، به صورت کاملاً محلی و آفلاین اینجا ذخیره می‌شود."
                                else
                                    "Each result is saved here locally, shortly after you stop typing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(visibleItems, key = { _, item -> item.id }) { index, item ->
                        AnimatedEntrance(delayMillis = (index * 45).coerceAtMost(360)) {
                            HistoryItemCard(
                                item = item,
                                isFa = isFa,
                                onCopy = {
                                    clipboardManager.setText(AnnotatedString(item.formattedResult))
                                    Toast.makeText(
                                        context,
                                        if (isFa) "کپی شد" else "Copied",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onDelete = {
                                    viewModel.deleteHistoryItem(item.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(if (isFa) "پاکسازی تاریخچه" else "Clear History") },
            text = {
                Text(
                    if (isFa)
                        "آیا مایل به حذف کلیه محاسبات ذخیره‌شده هستید؟ این عملیات قابل بازگشت نیست."
                    else
                        "Delete all saved calculations? This cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllHistory()
                        showClearDialog = false
                    }
                ) {
                    Text(if (isFa) "حذف همه" else "Delete All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(if (isFa) "انصراف" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun HistoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalCosmicPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val brush = if (selected) {
        Brush.horizontalGradient(palette.actionGradient)
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            )
        )
    }
    val fg = if (selected) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = Modifier
            .pressScale(pressed)
            .clip(RoundedCornerShape(20.dp))
            .background(brush)
            .border(
                1.dp,
                if (selected) {
                    Color.Transparent
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                },
                RoundedCornerShape(20.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

private fun typeLabel(type: String, isFa: Boolean): String = when (type) {
    "NATAL" -> if (isFa) "زایچه" else "Natal"
    "COMPATIBILITY" -> if (isFa) "سازگاری" else "Match"
    "COSMIC" -> if (isFa) "ابجد و طالع" else "Abjad+"
    else -> if (isFa) "ابجد" else "Abjad"
}

@Composable
private fun HistoryItemCard(
    item: CalculationHistoryItem,
    isFa: Boolean,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(item.timestamp) {
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
        sdf.format(Date(item.timestamp))
    }

    val typeContainer = when (item.type) {
        "NATAL" -> MaterialTheme.colorScheme.secondaryContainer
        "COMPATIBILITY" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val typeContent = when (item.type) {
        "NATAL" -> MaterialTheme.colorScheme.onSecondaryContainer
        "COMPATIBILITY" -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    val palette = LocalCosmicPalette.current

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(typeContainer)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = typeLabel(item.type, isFa),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = typeContent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.primaryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.secondaryTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }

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
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text(
                    text = item.valueLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.formattedResult,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            maxLines = 4,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateStr,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                fontSize = 10.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = palette.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
