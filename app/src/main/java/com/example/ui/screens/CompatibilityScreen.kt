package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompatibilityResult
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.ElementAir
import com.example.ui.theme.ElementEarth
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = CosmicPurple,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isFa) "سنجش سازگاری طالع و امواج دو طرف" else "Relationship & Cosmic Compatibility",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isFa)
                            "بر اساس قواعد اصیل تقسیم اعداد ابجد، تقاطع عناصر چهارگانه و رزونانس کواکب"
                        else
                            "Classical esoteric calculation: 4-element intersection & planetary harmony",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Side 1: Person 1
        Text(
            text = if (isFa) "مشخصات طرف اول:" else "First Person:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))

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
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_compat_p1"),
                shape = RoundedCornerShape(12.dp)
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
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_compat_m1"),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Side 2: Person 2
        Text(
            text = if (isFa) "مشخصات طرف دوم:" else "Second Person:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))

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
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_compat_p2"),
                shape = RoundedCornerShape(12.dp)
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
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_compat_m2"),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Compatibility Result Card
        AnimatedVisibility(
            visible = compatResult != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            compatResult?.let { res ->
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

        if (compatResult == null) {
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = if (isFa)
                    "هر چهار مشخصه (نام و مادر هر دو طرف) را وارد کنید تا محاسبات تقاطع عناصر و طالع انجام شود."
                else
                    "Enter both names and mother names to compute complete astrological synergy.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
        res.harmonyScore >= 70 -> CosmicGold
        res.harmonyScore >= 55 -> NeutralMotaadelAmber
        else -> LowFrequencyNahsRed
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_compat_result"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Big Score Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(scoreColor.copy(alpha = 0.12f))
                    .border(1.dp, scoreColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${res.harmonyScore}%",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = scoreColor
                    )
                    Text(
                        text = if (isFa) res.harmonyLevelFa else res.harmonyLevelEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scoreColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Two Individuals' Profiles Comparison
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Person 1
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = res.person1, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(text = "${res.profile1.zodiacSymbol} ${if (isFa) res.profile1.zodiacNameFa else res.profile1.zodiacNameEn}", style = MaterialTheme.typography.bodySmall, color = CosmicGold)
                    Text(text = if (isFa) res.profile1.elementFa else res.profile1.elementEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Person 2
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = res.person2, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(text = "${res.profile2.zodiacSymbol} ${if (isFa) res.profile2.zodiacNameFa else res.profile2.zodiacNameEn}", style = MaterialTheme.typography.bodySmall, color = CosmicPurple)
                    Text(text = if (isFa) res.profile2.elementFa else res.profile2.elementEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic Element Explanation
            Text(
                text = if (isFa) "پویایی عناصر متقابل:" else "Elemental Dynamics:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isFa) res.elementalDynamicFa else res.elementalDynamicEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Esoteric Advice
            Text(
                text = if (isFa) "تحلیل و رهنمود کهن:" else "Esoteric Guidance:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isFa) res.esotericAdviceFa else res.esotericAdviceEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Copy Action Button
            OutlinedButton(
                onClick = onCopy,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("copy_compat_button")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (isFa) "کپی تحلیل کامل سازگاری" else "Copy Compatibility Report")
            }
        }
    }
}

private fun formatCompatExport(res: CompatibilityResult, isFa: Boolean): String {
    return buildString {
        if (isFa) {
            appendLine("✧ سنجش سازگاری طالع و امواج کیهانی ✧")
            appendLine("طرف اول: ${res.person1} (فرزند ${res.mother1}) -> ${res.profile1.zodiacNameFa} [${res.profile1.elementFa}]")
            appendLine("طرف دوم: ${res.person2} (فرزند ${res.mother2}) -> ${res.profile2.zodiacNameFa} [${res.profile2.elementFa}]")
            appendLine("امتیاز هماهنگی: ${res.harmonyScore}%")
            appendLine("سطح پیوند: ${res.harmonyLevelFa}")
            appendLine("پویایی عناصر: ${res.elementalDynamicFa}")
            appendLine("رهنمود کهن: ${res.esotericAdviceFa}")
        } else {
            appendLine("✧ Cosmic Astrology Compatibility Report ✧")
            appendLine("Person 1: ${res.person1} (of ${res.mother1}) -> ${res.profile1.zodiacNameEn} [${res.profile1.elementEn}]")
            appendLine("Person 2: ${res.person2} (of ${res.mother2}) -> ${res.profile2.zodiacNameEn} [${res.profile2.elementEn}]")
            appendLine("Harmony Score: ${res.harmonyScore}%")
            appendLine("Status: ${res.harmonyLevelEn}")
            appendLine("Elemental Dynamic: ${res.elementalDynamicEn}")
            appendLine("Esoteric Advice: ${res.esotericAdviceEn}")
        }
    }
}
