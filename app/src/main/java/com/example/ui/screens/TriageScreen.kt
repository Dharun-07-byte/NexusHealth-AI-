package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TriageScreen(
    viewModel: HealthViewModel,
    onNavigateToChat: () -> Unit
) {
    val selectedSymptom by viewModel.selectedSymptom.collectAsState()
    val symptomSeverity by viewModel.symptomSeverity.collectAsState()
    val bodyTemp by viewModel.bodyTemperature.collectAsState()
    val durationDays by viewModel.symptomDurationDays.collectAsState()
    val hasRiskFactors by viewModel.hasRiskFactors.collectAsState()
    val triageTier by viewModel.triageTier.collectAsState()
    val triageRec by viewModel.triageRecommendation.collectAsState()

    var savedSnackbarVisible by remember { mutableStateOf(false) }

    val symptomsList = listOf(
        "Fever & Chills",
        "Cough & Respiratory",
        "Chest Pain / Shortness of Breath",
        "Rash & Skin Lesions",
        "Severe Headache & Eye Pain",
        "Abdominal Pain & Vomiting"
    )

    val severitiesList = listOf("Mild", "Moderate", "Severe", "Critical Red Flag")

    val tierColor by animateColorAsState(
        targetValue = when (triageTier) {
            1 -> EmergencyRed
            2 -> WarningOrange
            else -> SafeGreen
        },
        label = "TierColor"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Clinical Symptom Triage Matrix",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "WHO / CDC 3-Tier Risk Evaluator",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.saveCurrentTriageToJournal()
                            savedSnackbarVisible = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("triage_save_journal_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save to Journal", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onNavigateToChat,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("triage_consult_ai_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = null,
                            tint = PrimaryTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Consult AI", fontWeight = FontWeight.Bold, color = PrimaryTeal)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Calculated Triage Result Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("triage_result_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = tierColor.copy(alpha = 0.12f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, tierColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = tierColor,
                                    modifier = Modifier.size(12.dp)
                                ) {}
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (triageTier) {
                                        1 -> "TIER 1: EMERGENCY RED FLAG"
                                        2 -> "TIER 2: HIGH RISK URGENT CARE"
                                        else -> "TIER 3: MILD / HOME CARE"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tierColor
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = tierColor
                            ) {
                                Text(
                                    text = "TIER $triageTier",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = triageRec,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Step 1: Select Primary Symptom
            item {
                Text(
                    text = "1. Select Primary Symptom",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    symptomsList.forEach { symptom ->
                        val isSelected = selectedSymptom == symptom
                        Surface(
                            onClick = { viewModel.setSelectedSymptom(symptom) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) PrimaryTeal else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().testTag("symptom_chip_$symptom")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = symptom,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Step 2: Body Temperature Slider
            item {
                Text(
                    text = "2. Body Temperature: ${String.format("%.1f", bodyTemp)}°C (${String.format("%.1f", (bodyTemp * 9 / 5) + 32)}°F)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(4.dp))

                val tempStatus = when {
                    bodyTemp >= 40.0f -> "Dangerously High Fever (>40.0°C)"
                    bodyTemp >= 38.5f -> "High Fever (38.5°C - 39.9°C)"
                    bodyTemp >= 37.5f -> "Low-Grade Fever (37.5°C - 38.4°C)"
                    else -> "Normal Range (36.0°C - 37.4°C)"
                }

                Text(
                    text = tempStatus,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        bodyTemp >= 39.0f -> EmergencyRed
                        bodyTemp >= 38.0f -> WarningOrange
                        else -> SafeGreen
                    }
                )

                Slider(
                    value = bodyTemp,
                    onValueChange = { viewModel.setBodyTemperature(it) },
                    valueRange = 36.0f..41.0f,
                    steps = 50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("body_temp_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryTeal,
                        activeTrackColor = PrimaryTeal
                    )
                )
            }

            // Step 3: Symptom Duration (Days)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3. Symptom Duration",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedIconButton(
                            onClick = { if (durationDays > 1) viewModel.setSymptomDurationDays(durationDays - 1) },
                            modifier = Modifier.size(32.dp).testTag("duration_minus_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                        }

                        Text(
                            text = "$durationDays day(s)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        OutlinedIconButton(
                            onClick = { if (durationDays < 14) viewModel.setSymptomDurationDays(durationDays + 1) },
                            modifier = Modifier.size(32.dp).testTag("duration_plus_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Step 4: Symptom Severity Level
            item {
                Text(
                    text = "4. Symptom Severity Level",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    severitiesList.forEach { severity ->
                        val isSelected = symptomSeverity == severity
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setSymptomSeverity(severity) },
                            label = { Text(severity, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).testTag("severity_chip_$severity"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (severity.contains("Red Flag")) EmergencyRed else PrimaryTeal,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Step 5: High Risk Criteria Toggle
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "High-Risk Factors Present?",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Asthma, Diabetes, Hypertension, Senior (>65), Immunocompromised, or Pregnancy.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = hasRiskFactors,
                            onCheckedChange = { viewModel.setHasRiskFactors(it) },
                            modifier = Modifier.testTag("risk_factors_switch")
                        )
                    }
                }
            }

            if (savedSnackbarVisible) {
                item {
                    Snackbar(
                        action = {
                            TextButton(onClick = { savedSnackbarVisible = false }) {
                                Text("OK", color = Color.White)
                            }
                        },
                        containerColor = PrimaryTeal,
                        contentColor = Color.White,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Triage record successfully saved to Health Journal!")
                    }
                }
            }
        }
    }
}
