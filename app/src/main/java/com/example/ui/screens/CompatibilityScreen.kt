package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompatibilityResult
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.GlassCard
import com.example.ui.components.GlyphBadge
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.HighFrequencySadGreen
import com.example.ui.theme.LowFrequencyNahsRed
import com.example.ui.theme.NeutralMotaadelAmber
import com.example.viewmodel.CosmicViewModel

@Composable
fun CompatibilityScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian

    val p1 by viewModel.compatPerson1.collectAsState()
    val m1 by viewModel.compatMother1.collectAsState()
    val p2 by viewModel.compatPerson2.collectAsState()
    val m2 by viewModel.compatMother2.collectAsState()
    val compatResult by viewModel.compatResult.collectAsState()

    var localP1 by remember { mutableStateOf(p1) }
    var localM1 by remember { mutableStateOf(m1) }
    var localP2 by remember { mutableStateOf(p2) }
    var localM2 by remember { mutableStateOf(m2) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        AnimatedEntrance(delayMillis = 0, modifier = Modifier.fillMaxWidth()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // خورشید و ماه کنار هم: پیوند دو طرف
                    Box(modifier = Modifier.padding(end = 20.dp, bottom = 16.dp)) {
                        GlyphBadge(glyph = "☉", size = 48.dp)
                        GlyphBadge(
                            glyph = "☽",
                            size = 36.dp,
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFa) {
                                "سنجش سازگاری طالع و امواج دو طرف"
                            } else {
                                "Relationship & Cosmic Compatibility"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isFa) {
                                "بر اساس قواعد اصیل تقسیم اعداد ابجد، تقاطع عناصر چهارگانه و رزونانس کواکب"
                            } else {
                                "Classical esoteric calculation: 4-element intersection & planetary harmony"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Side 1: Person 1
        AnimatedEntrance(delayMillis = 80, modifier = Modifier.fillMaxWidth()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                SectionHeader(
                    title = if (isFa) "مشخصات طرف اول" else "First Person",
                    icon = Icons.Default.Person,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = localP1,
                        onValueChange = {
                            localP1 = it
                            viewModel.updateCompatInputs(localP1, localM1, localP2, localM2)
                        },
                        label = { Text(if (isFa) "نام شخص اول" else "Person 1 Name") },
                        placeholder = { Text("مثال: آرش") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_compat_p1"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = localM1,
                        onValueChange = {
                            localM1 = it
                            viewModel.updateCompatInputs(localP1, localM1, localP2, localM2)
                        },
                        label = { Text(if (isFa) "نام مادر اول" else "Mother 1") },
                        placeholder = { Text("مثال: مهرانگیز") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_compat_m1"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Side 2: Person 2
        AnimatedEntrance(delayMillis = 160, modifier = Modifier.fillMaxWidth()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                SectionHeader(
                    title = if (isFa) "مشخصات طرف دوم" else "Second Person",
                    icon = Icons.Default.PersonOutline,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = localP2,
                        onValueChange = {
                            localP2 = it
                            viewModel.updateCompatInputs(localP1, localM1, localP2, localM2)
                        },
                        label = { Text(if (isFa) "نام شخص دوم" else "Person 2 Name") },
                        placeholder = { Text("مثال: آوا") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_compat_p2"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = localM2,
                        onValueChange = {
                            localM2 = it
                            viewModel.updateCompatInputs(localP1, localM1, localP2, localM2)
                        },
                        label = { Text(if (isFa) "نام مادر دوم" else "Mother 2") },
                        placeholder = { Text("مثال: پروانه") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_compat_m2"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Compatibility Result Card
        AnimatedVisibility(
            visible = compatResult != null,
            enter = fadeIn() + expandVertically() + slideInVertically { it / 10 },
            exit = fadeOut() + shrinkVertically()
        ) {
            compatResult?.let { res ->
                AnimatedEntrance(delayMillis = 0, modifier = Modifier.fillMaxWidth()) {
                    CompatibilityDetailCard(
                        res = res,
                        isFa = isFa,
                        onCopy = {
                            val text = formatCompatExport(res, isFa)
                            clipboardManager.setText(AnnotatedString(text))
                            Toast.makeText(context, if (isFa) "تحلیل سازگاری کپی شد" else "Copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        if (compatResult == null) {
            AnimatedEntrance(delayMillis = 240, modifier = Modifier.fillMaxWidth()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GlyphBadge(glyph = "♡", size = 54.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isFa) {
                                "هر چهار مشخصه (نام و مادر هر دو طرف) را وارد کنید تا محاسبات تقاطع عناصر و طالع انجام شود."
                            } else {
                                "Enter both names and mother names to compute complete astrological synergy."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 21.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CompatibilityDetailCard(
    res: CompatibilityResult,
    isFa: Boolean,
    onCopy: () -> Unit
) {
    val scoreColor = when {
        res.harmonyScore >= 85 -> HighFrequencySadGreen
        res.harmonyScore >= 70 -> MaterialTheme.colorScheme.secondary
        res.harmonyScore >= 55 -> NeutralMotaadelAmber
        else -> LowFrequencyNahsRed
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_compat_result"),
        contentPadding = PaddingValues(18.dp)
    ) {
        // Big Score Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            scoreColor.copy(alpha = 0.18f),
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        )
                    )
                )
                .border(1.dp, scoreColor.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${res.harmonyScore}%",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = scoreColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isFa) res.harmonyLevelFa else res.harmonyLevelEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Two Individuals' Profiles Comparison
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Person 1
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlyphBadge(glyph = res.profile1.zodiacSymbol, size = 48.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = res.person1,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isFa) res.profile1.zodiacNameFa else res.profile1.zodiacNameEn,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isFa) res.profile1.elementFa else res.profile1.elementEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            GlyphBadge(glyph = "♡", size = 34.dp)

            Spacer(modifier = Modifier.width(8.dp))

            // Person 2
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlyphBadge(glyph = res.profile2.zodiacSymbol, size = 48.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = res.person2,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isFa) res.profile2.zodiacNameFa else res.profile2.zodiacNameEn,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isFa) res.profile2.elementFa else res.profile2.elementEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic Element Explanation
        SectionHeader(
            title = if (isFa) "پویایی عناصر متقابل" else "Elemental Dynamics",
            icon = Icons.Default.Favorite,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isFa) res.elementalDynamicFa else res.elementalDynamicEn,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Esoteric Advice
        SectionHeader(
            title = if (isFa) "تحلیل و رهنمود کهن" else "Esoteric Guidance",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isFa) res.esotericAdviceFa else res.esotericAdviceEn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Copy Action Button
        GradientButton(
            text = if (isFa) "کپی تحلیل کامل سازگاری" else "Copy Compatibility Report",
            onClick = onCopy,
            icon = Icons.Default.ContentCopy,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("copy_compat_button")
        )
    }
}

private fun formatCompatExport(res: CompatibilityResult, isFa: Boolean): String {
    return buildString {
        if (isFa) {
            appendLine("سنجش سازگاری طالع و امواج کیهانی")
            appendLine("طرف اول: ${res.person1} (فرزند ${res.mother1}) -> ${res.profile1.zodiacNameFa} [${res.profile1.elementFa}]")
            appendLine("طرف دوم: ${res.person2} (فرزند ${res.mother2}) -> ${res.profile2.zodiacNameFa} [${res.profile2.elementFa}]")
            appendLine("امتیاز هماهنگی: ${res.harmonyScore}%")
            appendLine("سطح پیوند: ${res.harmonyLevelFa}")
            appendLine("پویایی عناصر: ${res.elementalDynamicFa}")
            appendLine("رهنمود کهن: ${res.esotericAdviceFa}")
        } else {
            appendLine("Cosmic Astrology Compatibility Report")
            appendLine("Person 1: ${res.person1} (of ${res.mother1}) -> ${res.profile1.zodiacNameEn} [${res.profile1.elementEn}]")
            appendLine("Person 2: ${res.person2} (of ${res.mother2}) -> ${res.profile2.zodiacNameEn} [${res.profile2.elementEn}]")
            appendLine("Harmony Score: ${res.harmonyScore}%")
            appendLine("Status: ${res.harmonyLevelEn}")
            appendLine("Elemental Dynamic: ${res.elementalDynamicEn}")
            appendLine("Esoteric Advice: ${res.esotericAdviceEn}")
        }
    }
}
