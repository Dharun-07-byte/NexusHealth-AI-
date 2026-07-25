package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HealthViewModel
import kotlin.math.roundToInt

data class VaccineItem(val id: Int, val name: String, val dose: String, val dueDate: String, var isDone: Boolean)
data class MedicineItem(val id: Int, val name: String, val dosage: String, val time: String, var isTaken: Boolean)
data class FirstAidItem(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val steps: List<String>, val alert: String)
data class MythItem(val myth: String, val fact: String, val category: String)
data class NearbyFacility(val name: String, val type: String, val distance: String, val address: String, val phone: String, val isOpen24x7: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    viewModel: HealthViewModel
) {
    var selectedCategoryTab by remember { mutableIntStateOf(0) }

    val categories = listOf("Calculators & AQI", "Risk & Quiz", "Reminders & Scan", "Specialized Care", "First Aid & Nearby", "Admin Analytics")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Public Health Tools Suite",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Calculators, AI Risk, Quizzes, Scanners & Community Analytics",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Category Scrollable Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedCategoryTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryBlue,
                edgePadding = 12.dp
            ) {
                categories.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedCategoryTab == index,
                        onClick = { selectedCategoryTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedCategoryTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag("tools_tab_$index")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                when (selectedCategoryTab) {
                    0 -> CalculatorsView()
                    1 -> RiskAndQuizView(viewModel = viewModel)
                    2 -> RemindersAndScanView(viewModel = viewModel)
                    3 -> SpecializedCareView(viewModel = viewModel)
                    4 -> FirstAidAndNearbyView()
                    5 -> AdminAnalyticsView(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun CalculatorsView() {
    var heightCm by remember { mutableFloatStateOf(170f) }
    var weightKg by remember { mutableFloatStateOf(68f) }

    val heightM = heightCm / 100f
    val bmi = if (heightM > 0f) weightKg / (heightM * heightM) else 0f

    val (bmiCategory, bmiColor, bmiAdvice) = when {
        bmi < 18.5f -> Triple("Underweight", CautionYellow, "Consider nutrient-dense foods and consult a nutritionist.")
        bmi < 25.0f -> Triple("Normal Weight", SafeGreen, "Great job! Maintain balanced nutrition and regular physical activity.")
        bmi < 30.0f -> Triple("Overweight", WarningOrange, "Focus on portion control, reducing refined sugars, and 150 mins exercise/week.")
        else -> Triple("Obese Range", EmergencyRed, "Consult a healthcare provider for personalized metabolic and weight care.")
    }

    // Water Intake Calculator State
    val recommendedWaterLiters = String.format("%.1f", weightKg * 0.035f)
    val totalGlassesGoal = ((weightKg * 0.035f) / 0.25f).toInt()
    var glassesDrunk by remember { mutableIntStateOf(3) }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // BMI Calculator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("bmi_calculator_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.MonitorWeight, contentDescription = null, tint = PrimaryBlue)
                        Text("Interactive BMI Calculator", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Height: ${heightCm.roundToInt()} cm", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Weight: ${weightKg.roundToInt()} kg", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Height Slider", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = heightCm,
                        onValueChange = { heightCm = it },
                        valueRange = 120f..220f,
                        modifier = Modifier.testTag("bmi_height_slider")
                    )

                    Text("Weight Slider", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = weightKg,
                        onValueChange = { weightKg = it },
                        valueRange = 30f..150f,
                        modifier = Modifier.testTag("bmi_weight_slider")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bmiColor.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, bmiColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Calculated Body Mass Index", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${String.format("%.1f", bmi)} BMI", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = bmiColor)
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = bmiColor) {
                                    Text(bmiCategory, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(bmiAdvice, fontSize = 12.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // Water Intake Calculator & Tracker Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("water_calculator_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.WaterDrop, contentDescription = null, tint = TertiaryCyan)
                        Text("Hydration & Water Intake Calculator", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Based on your body weight (${weightKg.roundToInt()} kg), recommended daily water intake is $recommendedWaterLiters Liters (~$totalGlassesGoal glasses of 250ml).",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Today's Hydration", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$glassesDrunk / $totalGlassesGoal Glasses", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TertiaryCyan)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { if (glassesDrunk > 0) glassesDrunk-- },
                                shape = RoundedCornerShape(8.dp)
                            ) { Text("-1") }

                            Button(
                                onClick = { if (glassesDrunk < totalGlassesGoal + 5) glassesDrunk++ },
                                colors = ButtonDefaults.buttonColors(containerColor = TertiaryCyan),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+1 Glass (250ml)")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val waterProgress = if (totalGlassesGoal > 0) (glassesDrunk.toFloat() / totalGlassesGoal.toFloat()).coerceIn(0f, 1f) else 0f
                    LinearProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = TertiaryCyan,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Air Quality (AQI) & Environmental Health Advice Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("aqi_environmental_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Air, contentDescription = null, tint = PrimaryBlue)
                            Text("Environmental Health & Air Quality", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = CautionYellow) {
                            Text("AQI: 84 (Moderate)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Pollen Level", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("High (Tree / Grass)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("UV Index", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("6 (High Risk)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WarningOrange)
                        }
                        Column {
                            Text("Humidity", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("68% (Elevated)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PrimaryBlue.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryLight.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("AI Environmental Health Suggestion:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• Sensitive groups (asthma/allergies) should wear N95 mask outdoors.\n• Limit intense outdoor cardio activities between 12 PM - 4 PM due to high UV exposure.\n• Use SPF 30+ sunscreen if stepping outdoors.", fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RiskAndQuizView(viewModel: HealthViewModel) {
    val smoking by viewModel.riskSmoking.collectAsState()
    val alcohol by viewModel.riskAlcohol.collectAsState()
    val sedentary by viewModel.riskSedentary.collectAsState()
    val familyDiabetes by viewModel.riskFamilyDiabetes.collectAsState()
    val familyHypertension by viewModel.riskFamilyHypertension.collectAsState()

    val quizPoints by viewModel.quizPoints.collectAsState()
    val badges by viewModel.unlockedBadges.collectAsState()

    var activeSubTab by remember { mutableIntStateOf(0) } // 0: Risk Questionnaire, 1: Quiz Game, 2: Health Challenges

    // Calculated risk score
    val riskFactorsCount = listOf(smoking, alcohol, sedentary, familyDiabetes, familyHypertension).count { it }
    val (riskLevel, riskColor, riskAdvice) = when {
        riskFactorsCount >= 3 -> Triple("Elevated Relative Risk", EmergencyRed, "AI Prevention Advice: Elevated risk for Type 2 Diabetes & Cardiovascular stress. Prioritize 30 mins daily walking, reduce sodium/sugar, and schedule an annual preventive health checkup.")
        riskFactorsCount >= 1 -> Triple("Moderate Relative Risk", WarningOrange, "AI Prevention Advice: Moderate risk factors detected. Regular physical activity and balanced Mediterranean-style nutrition are highly recommended.")
        else -> Triple("Low Relative Risk", SafeGreen, "AI Prevention Advice: Outstanding lifestyle profile! Keep up regular hydration, 7-8 hrs sleep, and routine vaccinations.")
    }

    // Quiz Questions State
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var quizSubmitted by remember { mutableStateOf(false) }

    val quizQuestions = listOf(
        QuizQuestion("Which vitamin is primarily synthesized when human skin is exposed to sunlight?", listOf("Vitamin A", "Vitamin C", "Vitamin D", "Vitamin B12"), 2, "Vitamin D is produced in the skin in response to sunlight and is essential for bone health."),
        QuizQuestion("What is the primary transmission vector for Dengue Fever?", listOf("Contaminated water", "Aedes aegypti mosquito", "Airborne droplets", "Direct contact"), 1, "Dengue is transmitted by the bite of infected female Aedes mosquitoes."),
        QuizQuestion("How long should you wash your hands with soap and water to effectively eliminate pathogens?", listOf("5 seconds", "10 seconds", "At least 20 seconds", "60 seconds"), 2, "WHO recommends scrubbing hands with soap for at least 20 seconds.")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryBlue
        ) {
            Tab(selected = activeSubTab == 0, onClick = { activeSubTab = 0 }, text = { Text("Risk Assessment", fontSize = 11.sp) })
            Tab(selected = activeSubTab == 1, onClick = { activeSubTab = 1 }, text = { Text("Health Quiz", fontSize = 11.sp) })
            Tab(selected = activeSubTab == 2, onClick = { activeSubTab = 2 }, text = { Text("Challenges", fontSize = 11.sp) })
        }

        LazyColumn(
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (activeSubTab == 0) {
                // Health Risk Assessment Questionnaire
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("risk_assessment_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = PrimaryBlue)
                                Text("Lifestyle & Family History Risk Assessment", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Answer non-diagnostic lifestyle questions to estimate relative chronic health risk:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(12.dp))

                            RiskCheckboxRow("Tobacco / Smoking Habit", smoking) { viewModel.toggleRiskSmoking() }
                            RiskCheckboxRow("Regular Alcohol Consumption", alcohol) { viewModel.toggleRiskAlcohol() }
                            RiskCheckboxRow("Sedentary Lifestyle (<30m exercise/wk)", sedentary) { viewModel.toggleRiskSedentary() }
                            RiskCheckboxRow("Family History of Diabetes", familyDiabetes) { viewModel.toggleRiskFamilyDiabetes() }
                            RiskCheckboxRow("Family History of Hypertension", familyHypertension) { viewModel.toggleRiskFamilyHypertension() }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = riskColor.copy(alpha = 0.12f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, riskColor)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Calculated Risk Score", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Surface(shape = RoundedCornerShape(6.dp), color = riskColor) {
                                            Text(riskLevel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(riskAdvice, fontSize = 12.sp, lineHeight = 17.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("*Note: This tool provides educational health guidance, not a medical diagnosis.", fontSize = 10.sp, color = SlateTextSecondary)
                                }
                            }
                        }
                    }
                }
            } else if (activeSubTab == 1) {
                // Interactive Health Quiz Game
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.SportsEsports, contentDescription = null, tint = PrimaryBlue)
                                    Text("Public Health Quiz Challenge", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                                Surface(shape = RoundedCornerShape(20.dp), color = CautionYellow.copy(alpha = 0.2f)) {
                                    Text("⭐ $quizPoints Pts", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB78103), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Badges Display
                            Text("Unlocked Badges:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                badges.forEach { badge ->
                                    Surface(shape = RoundedCornerShape(12.dp), color = PrimaryBlue.copy(alpha = 0.12f)) {
                                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = SleekBorderLight)
                            Spacer(modifier = Modifier.height(16.dp))

                            val q = quizQuestions[currentQuestionIndex]
                            Text("Question ${currentQuestionIndex + 1} of ${quizQuestions.size}:", fontSize = 11.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                            Text(q.text, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))

                            q.options.forEachIndexed { optIdx, optText ->
                                val isSelected = selectedOptionIndex == optIdx
                                val isCorrect = optIdx == q.correctIndex
                                val btnColor = when {
                                    quizSubmitted && isCorrect -> SafeGreen
                                    quizSubmitted && isSelected && !isCorrect -> EmergencyRed
                                    isSelected -> PrimaryBlue
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }

                                OutlinedButton(
                                    onClick = { if (!quizSubmitted) selectedOptionIndex = optIdx },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = if (isSelected || (quizSubmitted && isCorrect)) btnColor.copy(alpha = 0.15f) else Color.Transparent),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected || (quizSubmitted && isCorrect)) btnColor else SleekBorderLight),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                ) {
                                    Text(optText, fontSize = 12.sp, color = if (isSelected || (quizSubmitted && isCorrect)) btnColor else SlateTextPrimary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (quizSubmitted) {
                                Surface(shape = RoundedCornerShape(10.dp), color = PrimaryBlue.copy(alpha = 0.08f)) {
                                    Text("Explanation: ${q.explanation}", fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(10.dp))
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            Button(
                                onClick = {
                                    if (!quizSubmitted) {
                                        if (selectedOptionIndex != null) {
                                            quizSubmitted = true
                                            if (selectedOptionIndex == q.correctIndex) {
                                                viewModel.addQuizPoints(50, "Quiz Master")
                                            }
                                        }
                                    } else {
                                        currentQuestionIndex = (currentQuestionIndex + 1) % quizQuestions.size
                                        selectedOptionIndex = null
                                        quizSubmitted = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (!quizSubmitted) "Submit Answer" else "Next Question")
                            }
                        }
                    }
                }
            } else {
                // Health Challenges
                item {
                    Text("Interactive Health Challenges", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }

                item { ChallengeCard("7-Day Water Challenge", "Drink at least 2.5L water daily for 7 days", "5/7 Days Done", 0.71f) }
                item { ChallengeCard("No Sugar Week", "Avoid soft drinks and added refined sugars", "3/7 Days Done", 0.42f) }
                item { ChallengeCard("Daily 8K Walking Steps", "Reach 8,000 steps every day", "7/7 Days Done (Completed!)", 1.0f) }
            }
        }
    }
}

@Composable
fun ChallengeCard(title: String, desc: String, statusText: String, progress: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(6.dp), color = PrimaryBlue.copy(alpha = 0.15f)) {
                    Text(statusText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = PrimaryBlue)
        }
    }
}

@Composable
fun RiskCheckboxRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
    }
}

data class QuizQuestion(val text: String, val options: List<String>, val correctIndex: Int, val explanation: String)

@Composable
fun RemindersView() {
    var vaccineList by remember {
        mutableStateOf(
            listOf(
                VaccineItem(1, "COVID-19 Booster", "Dose 3", "Aug 15, 2026", true),
                VaccineItem(2, "Annual Influenza (Flu)", "Seasonal", "Sep 10, 2026", false),
                VaccineItem(3, "Hepatitis B", "Dose 2", "Oct 05, 2026", false),
                VaccineItem(4, "Tetanus Toxoid (TT)", "Booster", "Nov 20, 2026", false)
            )
        )
    }

    var medicineList by remember {
        mutableStateOf(
            listOf(
                MedicineItem(1, "Paracetamol 500mg", "1 Tablet", "08:00 AM", true),
                MedicineItem(2, "Multivitamin Complex", "1 Capsule", "01:00 PM", false),
                MedicineItem(3, "ORSL Rehydration Drink", "200 ml", "06:00 PM", false)
            )
        )
    }

    var showAddVaccineDialog by remember { mutableStateOf(false) }
    var showAddMedDialog by remember { mutableStateOf(false) }

    var newVaccineName by remember { mutableStateOf("") }
    var newVaccineDose by remember { mutableStateOf("Dose 1") }

    var newMedName by remember { mutableStateOf("") }
    var newMedDosage by remember { mutableStateOf("1 Tablet") }
    var newMedTime by remember { mutableStateOf("09:00 AM") }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Vaccine Tracker Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Vaccination Schedule & History", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { showAddVaccineDialog = true }) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add Vaccine", tint = PrimaryBlue)
                }
            }
        }

        items(vaccineList) { v ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(v.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("${v.dose} • Due: ${v.dueDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    FilterChip(
                        selected = v.isDone,
                        onClick = {
                            vaccineList = vaccineList.map { item ->
                                if (item.id == v.id) item.copy(isDone = !item.isDone) else item
                            }
                        },
                        label = { Text(if (v.isDone) "Completed" else "Pending", fontSize = 11.sp) },
                        leadingIcon = {
                            if (v.isDone) Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SafeGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Daily Medicine Tracker Section
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Medicine Reminders", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { showAddMedDialog = true }) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add Medicine", tint = PrimaryBlue)
                }
            }
        }

        items(medicineList) { m ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Medication, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(m.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("${m.dosage} • Time: ${m.time}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Checkbox(
                        checked = m.isTaken,
                        onCheckedChange = { checked ->
                            medicineList = medicineList.map { item ->
                                if (item.id == m.id) item.copy(isTaken = checked) else item
                            }
                        }
                    )
                }
            }
        }
    }

    if (showAddVaccineDialog) {
        AlertDialog(
            onDismissRequest = { showAddVaccineDialog = false },
            title = { Text("Add Vaccine Schedule", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newVaccineName,
                        onValueChange = { newVaccineName = it },
                        label = { Text("Vaccine Name (e.g. Hepatitis B)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newVaccineDose,
                        onValueChange = { newVaccineDose = it },
                        label = { Text("Dose / Stage (e.g. Dose 1)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newVaccineName.isNotBlank()) {
                        vaccineList = vaccineList + VaccineItem(vaccineList.size + 1, newVaccineName, newVaccineDose, "Scheduled", false)
                        newVaccineName = ""
                        showAddVaccineDialog = false
                    }
                }) { Text("Save Vaccine") }
            },
            dismissButton = { TextButton(onClick = { showAddVaccineDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddMedDialog) {
        AlertDialog(
            onDismissRequest = { showAddMedDialog = false },
            title = { Text("Add Medicine Reminder", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newMedName,
                        onValueChange = { newMedName = it },
                        label = { Text("Medicine Name (e.g. Amoxicillin)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newMedDosage,
                        onValueChange = { newMedDosage = it },
                        label = { Text("Dosage (e.g. 500mg - 1 Pill)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newMedTime,
                        onValueChange = { newMedTime = it },
                        label = { Text("Daily Time (e.g. 09:00 AM)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newMedName.isNotBlank()) {
                        medicineList = medicineList + MedicineItem(medicineList.size + 1, newMedName, newMedDosage, newMedTime, false)
                        newMedName = ""
                        showAddMedDialog = false
                    }
                }) { Text("Save Medicine") }
            },
            dismissButton = { TextButton(onClick = { showAddMedDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun RemindersAndScanView(viewModel: HealthViewModel) {
    var activeSubTab by remember { mutableIntStateOf(0) } // 0: Reminders, 1: Food Scanner, 2: Prescription Reader & Med Info

    // Food Scanner State
    var scannedFoodResult by remember { mutableStateOf<String?>(null) }
    var searchMedQuery by remember { mutableStateOf("") }
    var medInfoResult by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryBlue
        ) {
            Tab(selected = activeSubTab == 0, onClick = { activeSubTab = 0 }, text = { Text("Meds & Vaccines", fontSize = 11.sp) })
            Tab(selected = activeSubTab == 1, onClick = { activeSubTab = 1 }, text = { Text("Food Scanner", fontSize = 11.sp) })
            Tab(selected = activeSubTab == 2, onClick = { activeSubTab = 2 }, text = { Text("OCR Prescription", fontSize = 11.sp) })
        }

        if (activeSubTab == 0) {
            RemindersView()
        } else if (activeSubTab == 1) {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("food_scanner_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("AI Food & Nutrition Scanner", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Scan food or dish photos for instant calorie & macro breakdown:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    scannedFoodResult = "🥗 Simulated Scan: Mediterranean Chicken & Quinoa Bowl\n\n• Calories: ~420 kcal\n• Protein: 34g\n• Carbohydrates: 38g\n• Healthy Fats: 12g\n\nAI Assessment: High protein, rich in fiber & heart-healthy fats. Excellent choice for blood sugar management!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Upload / Scan Food Image")
                            }

                            if (scannedFoodResult != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Surface(shape = RoundedCornerShape(12.dp), color = SafeGreen.copy(alpha = 0.1f), border = androidx.compose.foundation.BorderStroke(1.dp, SafeGreen)) {
                                    Text(scannedFoodResult!!, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    DietAndWorkoutView()
                }
            }
        } else {
            // OCR Prescription & Med Search
            LazyColumn(
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("ocr_prescription_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = PrimaryBlue)
                                Text("AI OCR Prescription Reader", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("Extract medicine names, timing & create automated reminders from photo:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    medInfoResult = "📋 Extracted Prescription Data:\n\n1. Amoxicillin 500mg - 1 Capsule (Morning / Night x 5 days)\n2. Paracetamol 650mg - 1 Tablet (SOS for Fever)\n3. Cetirizine 10mg - 1 Tablet (At Bedtime)\n\n✅ 3 Reminder schedules generated automatically!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Scanner, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Scan Doctor's Prescription Image")
                            }

                            if (medInfoResult != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(shape = RoundedCornerShape(12.dp), color = PrimaryBlue.copy(alpha = 0.08f)) {
                                    Text(medInfoResult!!, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Medicine Information Assistant", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = searchMedQuery,
                                onValueChange = { searchMedQuery = it },
                                label = { Text("Search medicine (e.g. Metformin, Paracetamol)") },
                                trailingIcon = {
                                    IconButton(onClick = { viewModel.sendMessageToAI("Tell me purpose, side effects, storage and precautions for $searchMedQuery") }) {
                                        Icon(Icons.Default.Search, contentDescription = "Search", tint = PrimaryBlue)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpecializedCareView(viewModel: HealthViewModel) {
    val activeProfile by viewModel.activeFamilyProfile.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Child Growth, 1: Women's Health, 2: Senior Citizen Care

    Column(modifier = Modifier.fillMaxSize()) {
        // Active Profile Selector Header
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            color = PrimaryBlue.copy(alpha = 0.08f)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.FamilyRestroom, contentDescription = null, tint = PrimaryBlue)
                    Column {
                        Text("Active Family Profile:", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(activeProfile, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    viewModel.familyProfiles.forEach { prof ->
                        FilterChip(
                            selected = activeProfile == prof,
                            onClick = { viewModel.setFamilyProfile(prof) },
                            label = { Text(prof.take(6) + "..", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryBlue, selectedLabelColor = Color.White)
                        )
                    }
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryBlue
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Child Growth", fontSize = 11.sp) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Women's Health", fontSize = 11.sp) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Senior Care", fontSize = 11.sp) })
        }

        LazyColumn(
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (selectedTab == 0) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Pediatric & Child Growth Tracker", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Child: Leo (Age: 6 Years) • Height: 116 cm • Weight: 21 kg", fontSize = 12.sp, color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(shape = RoundedCornerShape(10.dp), color = SafeGreen.copy(alpha = 0.12f)) {
                                Text("WHO Growth Chart Status: 62nd Percentile (Healthy Growth Curve)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SafeGreen, modifier = Modifier.padding(10.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("• Mandatory Vaccinations: MMR Dose 2 completed.\n• Recommended daily sleep: 9–11 hours.\n• Calcium intake: 800mg/day.", fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
            } else if (selectedTab == 1) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Women's Health & Wellness Assistant", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Educational Modules & Self-Care Guidance:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("🌸 Menstrual Health: Cycle tracking & period symptom management.\n🤰 Pregnancy Care: Trimester milestones, folic acid & iron supplementation.\n🩸 Anemia Prevention: Iron-rich dietary recommendations (spinach, legumes, vitamin C).\n🩺 PCOS & Menopause Guidance: Lifestyle strategies for hormonal balance.", fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            } else {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Senior Citizen Health Assistant", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Care Profile: Grandma Mary (74 Years)", fontSize = 12.sp, color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("👵 Fall Prevention: Keep walkways clutter-free, install grab bars in bathrooms.\n🩺 Blood Pressure & Diabetes Log: Target BP < 130/80 mmHg, Fasting Glucose < 110 mg/dL.\n🧠 Memory Exercises: Daily word puzzles & mild joint-friendly arthritis stretches.", fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FirstAidAndNearbyView() {
    var subTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab, containerColor = MaterialTheme.colorScheme.surface, contentColor = PrimaryBlue) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Emergency First Aid", fontSize = 11.sp) })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Nearby Hospitals & 24/7", fontSize = 11.sp) })
        }

        if (subTab == 0) FirstAidView() else NearbyCareView()
    }
}

@Composable
fun AdminAnalyticsView(viewModel: HealthViewModel) {
    val role by viewModel.userRole.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("admin_dashboard_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Analytics, contentDescription = null, tint = PrimaryBlue)
                            Text("Public Health Admin Analytics", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = PrimaryBlue) {
                            Text(role, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Total Triage Assessments", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("3,420", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                        Column {
                            Text("Active Outbreak Alerts", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("4 Active", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EmergencyRed)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = SleekBorderLight)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Most Searched Diseases & Trends:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    AnalyticsStatRow("Dengue Fever Vector", "42% of queries", 0.42f, PrimaryBlue)
                    AnalyticsStatRow("Influenza A (H1N1)", "28% of queries", 0.28f, WarningOrange)
                    AnalyticsStatRow("Type 2 Diabetes", "18% of queries", 0.18f, SafeGreen)
                    AnalyticsStatRow("Respiratory Distress / Asthma", "12% of queries", 0.12f, TertiaryCyan)
                }
            }
        }
    }
}

@Composable
fun AnalyticsStatRow(label: String, detail: String, progress: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, fontSize = 11.sp, color = SlateTextSecondary)
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = color)
    }
}

@Composable
fun FirstAidView() {
    val context = LocalContext.current
    val firstAidList = listOf(
        FirstAidItem(
            "Burns & Scalds Care",
            Icons.Default.LocalFireDepartment,
            listOf(
                "Hold burned area under cool running tap water for at least 10-20 minutes.",
                "Remove tight items (rings, watches) before swelling begins.",
                "Cover loosely with sterile non-stick bandage or clean film.",
                "DO NOT apply ice, butter, grease, or pop blisters."
            ),
            "If burn covers large area, face, or hands, seek emergency care immediately."
        ),
        FirstAidItem(
            "Cuts & Heavy Bleeding",
            Icons.Default.MedicalServices,
            listOf(
                "Apply direct, continuous pressure on wound with a sterile gauze or clean cloth.",
                "Elevate the injured limb above heart level if possible.",
                "Keep pressure held firmly for at least 10-15 minutes continuously without lifting cloth.",
                "Apply sterile bandage once bleeding slows down."
            ),
            "If blood spurts, bleeds through multiple bandages, or wound is deep, call 911 immediately."
        ),
        FirstAidItem(
            "Snake Bite Emergency",
            Icons.Default.BugReport,
            listOf(
                "Keep victim calm and completely still. Movement spreads venom faster.",
                "Immobilize bitten limb and keep it below heart level.",
                "Remove tight rings or clothing near the bite zone.",
                "DO NOT cut wound, DO NOT apply tourniquet, DO NOT attempt to suck venom."
            ),
            "Transport victim immediately to nearest hospital with antivenom capability."
        ),
        FirstAidItem(
            "Dog / Animal Bite",
            Icons.Default.Pets,
            listOf(
                "Wash bite thoroughly with mild soap and running water for at least 15 minutes.",
                "Apply an antiseptic solution (povidone-iodine) or antibacterial cream.",
                "Cover with a clean bandage.",
                "Consult a clinic for Rabies Post-Exposure Prophylaxis (PEP) and Tetanus shot within 24h."
            ),
            "Report stray animal bites to local public health authority."
        ),
        FirstAidItem(
            "Fainting (Syncope)",
            Icons.Default.AccessibilityNew,
            listOf(
                "Position person flat on their back and elevate legs about 12 inches (30 cm).",
                "Loosen tight collars, belts, or restrictive clothing.",
                "Check breathing and pulse. Ensure adequate fresh air circulation.",
                "If person doesn't regain consciousness within 1 minute, turn onto recovery side."
            ),
            "Seek medical evaluation to rule out cardiac or neurological causes."
        ),
        FirstAidItem(
            "Nose Bleeding (Epistaxis)",
            Icons.Default.Face,
            listOf(
                "Sit upright and lean slightly FORWARD (do not tilt head backward).",
                "Pinch soft part of nose firmly with thumb and index finger continuously for 10 minutes.",
                "Breathe through mouth during pinching.",
                "Apply cold compress over bridge of nose."
            ),
            "If bleeding persists beyond 20 minutes, seek emergency room care."
        ),
        FirstAidItem(
            "Choking (Heimlich Maneuver)",
            Icons.Default.Warning,
            listOf(
                "Stand behind person, wrap arms around waist.",
                "Make a fist with one hand, place thumb side above navel.",
                "Grasp fist with other hand and give quick upward abdominal thrusts.",
                "For infants: Give 5 gentle back blows between shoulder blades followed by 5 chest thrusts."
            ),
            "Call 911 immediately if person becomes unconscious or turns blue."
        )
    )

    LazyColumn(
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Emergency First Aid Protocols", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        items(firstAidList) { item ->
            var expanded by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = item.icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (expanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = SleekBorderLight)
                        Spacer(modifier = Modifier.height(10.dp))

                        item.steps.forEachIndexed { idx, step ->
                            Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                Text("${idx + 1}. ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                Text(step, fontSize = 12.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmergencyBackground,
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmergencyBorder)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = EmergencyRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(item.alert, fontSize = 11.sp, color = EmergencyRed, fontWeight = FontWeight.Medium)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:911"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) {
                            Text("Call 911 Emergency Services", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WellnessAndMythsView() {
    var subTab by remember { mutableIntStateOf(0) } // 0: Breathing & Mental Health, 1: Myth vs Fact, 2: Diet & Exercise

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = subTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryBlue
        ) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Mental Health", fontSize = 12.sp) })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Myth vs Fact", fontSize = 12.sp) })
            Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text("Diet & Workout", fontSize = 12.sp) })
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (subTab) {
            0 -> MentalHealthView()
            1 -> MythVsFactView()
            2 -> DietAndWorkoutView()
        }
    }
}

@Composable
fun MentalHealthView() {
    var isBreathingActive by remember { mutableStateOf(false) }
    var breathingPhase by remember { mutableStateOf("Tap to Start 4-7-8 Breathing") }

    val infiniteTransition = rememberInfiniteTransition(label = "BreathingCircle")
    val circleSize by infiniteTransition.animateFloat(
        initialValue = 100f,
        targetValue = if (isBreathingActive) 180f else 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Size"
    )

    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("4-7-8 Guided Relaxation Breathing", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Inhale 4s • Hold 7s • Exhale 8s to calm nerve tension.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(24.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(200.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.1f))
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryBlue,
                            modifier = Modifier.size(circleSize.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (isBreathingActive) "Breathe..." else "START",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { isBreathingActive = !isBreathingActive },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text(if (isBreathingActive) "Stop Exercise" else "Start 4-7-8 Breathing")
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Stress Management & Sleep Hygiene Tips", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Limit screen time 1 hour before sleep to boost natural melatonin production.", fontSize = 12.sp, lineHeight = 17.sp)
                    Text("• Practice daily 15-minute mindfulness walks or journaling.", fontSize = 12.sp, lineHeight = 17.sp)
                    Text("• Maintain regular sleep/wake cycles even on weekends.", fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}

@Composable
fun MythVsFactView() {
    val myths = listOf(
        MythItem("Antibiotics cure viral infections like influenza or dengue.", "Antibiotics strictly destroy bacteria. They have ZERO effect on viral infections like flu, COVID-19, or dengue.", "Infectious Disease"),
        MythItem("Dengue mosquitoes only bite during the night.", "Aedes mosquitoes (dengue vector) bite primarily during early morning and late afternoon before dusk.", "Vector-Borne"),
        MythItem("Eating raw garlic or drinking hot lemon juice cures COVID-19.", "While garlic and lemon provide vitamins, no food or herbal cure eliminates viral pathogens.", "Nutrition Myth"),
        MythItem("If you don't have symptoms, you don't have high blood pressure.", "Hypertension is a silent condition. Blood pressure should be screened regularly regardless of symptoms.", "Cardiovascular")
    )

    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(myths) { item ->
            var revealed by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth().clickable { revealed = !revealed },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = if (revealed) SafeGreen.copy(alpha = 0.1f) else EmergencyBackground)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (revealed) SafeGreen else EmergencyRed
                        ) {
                            Text(
                                if (revealed) "VERIFIED FACT" else "COMMON MYTH",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(item.category, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (!revealed) {
                        Text("MYTH: \"${item.myth}\"", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmergencyRed)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Tap card to reveal verified medical fact...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("FACT: ${item.fact}", fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, color = SafeGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun DietAndWorkoutView() {
    var goal by remember { mutableStateOf("Immunity Boost & Health") }

    val dietPlan = when (goal) {
        "Weight Loss" -> "High protein (lean chicken, lentils, fish), complex carbs (oats, brown rice), 5 servings vegetables, restrict refined sugar."
        "Diabetes Care" -> "Low glycemic index foods (whole grains, green leafy vegetables), avoid sugary beverages, monitor portion sizes."
        else -> "Balanced plate: 50% vegetables/fruits, 25% lean protein, 25% whole grains + 2.5L water daily."
    }

    val workoutPlan = when (goal) {
        "Weight Loss" -> "30 mins brisk walking / jogging + 15 mins HIIT bodyweight exercises 5x/week."
        "Diabetes Care" -> "20 mins post-meal moderate walking + resistance band exercises."
        else -> "150 minutes moderate physical activity per week (Yoga, Swimming, Aerobics)."
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Select Health & Fitness Goal", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Immunity Boost & Health", "Weight Loss", "Diabetes Care").forEach { g ->
                    FilterChip(
                        selected = goal == g,
                        onClick = { goal = g },
                        label = { Text(g, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryBlue, selectedLabelColor = Color.White)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = PrimaryBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nutrition & Dietary Guideline", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(dietPlan, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = PrimaryBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Recommended Daily Exercise Routine", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(workoutPlan, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}

@Composable
fun NearbyCareView() {
    val context = LocalContext.current
    val facilities = listOf(
        NearbyFacility("City General Hospital & Emergency", "Government Hospital", "0.8 km", "124 Central Ave", "911", true),
        NearbyFacility("St. Mary Public Health Clinic", "Community Clinic", "1.4 km", "88 Healthcare Blvd", "+1-800-555-0199", false),
        NearbyFacility("24/7 Apex Care Pharmacy", "Pharmacy", "0.3 km", "12 Main St", "+1-800-555-0144", true),
        NearbyFacility("Metro Trauma & Emergency Center", "Private Hospital", "2.1 km", "405 Express Way", "911", true)
    )

    LazyColumn(
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("GPS-Simulated Nearby Medical Facilities", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        items(facilities) { f ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(f.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            if (f.isOpen24x7) {
                                Surface(shape = RoundedCornerShape(4.dp), color = SafeGreen) {
                                    Text("24/7", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                }
                            }
                        }
                        Text("${f.type} • ${f.distance} away", fontSize = 12.sp, color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                        Text(f.address, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${f.phone}"))
                        context.startActivity(intent)
                    }) {
                        Icon(Icons.Default.Call, contentDescription = "Call", tint = PrimaryBlue)
                    }
                }
            }
        }
    }
}
