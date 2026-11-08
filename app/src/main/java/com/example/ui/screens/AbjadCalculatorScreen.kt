package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicShareCard
import com.example.ui.components.LetterBreakdownCard
import com.example.ui.theme.CosmicGold
import com.example.viewmodel.CosmicViewModel

@Composable
fun AbjadCalculatorScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian

    val nameInput by viewModel.calcNameInput.collectAsState()
    val motherInput by viewModel.calcMotherInput.collectAsState()
    val calculationResult by viewModel.calculationResult.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Intro Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = CosmicGold,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isFa) "محاسبه ابجد کبیر و صغیر و طالع فلکی" else "Abjad & Cosmic Astrology Calculator",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isFa)
                            "قواعد دقیق: حروف (گ، چ، پ، ژ) با ارزش صفر، همراه با تعیین کوکب، طبع و عنصر"
                        else
                            "Strict rules: G, Ch, P, Zh evaluated as ZERO; computes ruling planet & elemental matrix",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Name Input
        OutlinedTextField(
            value = nameInput,
            onValueChange = { viewModel.onCalcNameChanged(it) },
            label = { Text(if (isFa) "نام شخص" else "Individual's Name") },
            placeholder = { Text(if (isFa) "مثال: آرش، کوروش، سارا..." else "e.g. Cyrus, Oliver, Elena...") },
            leadingIcon = {
                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            trailingIcon = {
                if (nameInput.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onCalcNameChanged("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_calc_name"),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Mother's Name Input (Optional)
        OutlinedTextField(
            value = motherInput,
            onValueChange = { viewModel.onCalcMotherChanged(it) },
            label = { Text(if (isFa) "نام مادر (اختیاری جهت طالع‌بینی)" else "Mother's Name (Optional for Astrology)") },
            placeholder = { Text(if (isFa) "جهت استخراج برج، طبع و کوکب حاکم" else "For Zodiac, Element & Ruling Planet") },
            leadingIcon = {
                Icon(Icons.Default.PersonOutline, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            },
            trailingIcon = {
                if (motherInput.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onCalcMotherChanged("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_calc_mother"),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Results Section
        AnimatedVisibility(
            visible = calculationResult != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            calculationResult?.let { res ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Detailed Breakdown Card
                    LetterBreakdownCard(
                        breakdowns = res.breakdowns,
                        isPersian = isFa
                    )

                    // 2. Cosmic Astrological Profile & Export Card
                    CosmicShareCard(
                        result = res,
                        isPersian = isFa
                    )
                }
            }
        }

        // Empty State Helper
        if (calculationResult == null) {
            Spacer(modifier = Modifier.height(40.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "✧ ☉ ☽ ♈ ♉ ♊ ♋ ♌ ♍ ♎ ♏ ♐ ♑ ♒ ♓ ✧",
                    fontSize = 18.sp,
                    color = CosmicGold.copy(alpha = 0.6f),
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isFa) "نام مورد نظر را وارد نمایید" else "Enter a name to begin calculation",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isFa)
                        "محاسبه بلافاصله با تفکیک دقیق حروف، سنجش سعد و نحس و تعیین طالع فلکی انجام می‌شود."
                    else
                        "Instant Abjad computation with letter breakdown, Sa'd/Nahs energy resonance, and zodiac matrix.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
