package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: HealthViewModel,
    onNavigateToChat: () -> Unit
) {
    val context = LocalContext.current

    val loggedInName by viewModel.userName.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val activeFamilyProfile by viewModel.activeFamilyProfile.collectAsState()

    var name by remember { mutableStateOf(loggedInName) }
    var age by remember { mutableStateOf("32") }
    var gender by remember { mutableStateOf("Male") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var allergies by remember { mutableStateOf("Penicillin, Peanut Dust") }
    var chronicConditions by remember { mutableStateOf("Mild Asthma") }
    var emergencyContactName by remember { mutableStateOf("Jane Doe (Spouse)") }
    var emergencyContactPhone by remember { mutableStateOf("+1-555-0198") }

    var isEditing by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(5) }
    var feedbackToast by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "User Health Profile & Summary",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Role: $userRole • Profile: $activeFamilyProfile",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { isEditing = !isEditing }) {
                        Icon(
                            imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = PrimaryBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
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
            // Header Avatar Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("profile_header_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(loggedInName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Role: $userRole • Blood: $bloodGroup", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text("Family Member: $activeFamilyProfile", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
            }

            // Editable Personal Info Fields
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Personal Medical Metadata", fontSize = 15.sp, fontWeight = FontWeight.Bold)

                        if (isEditing) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood Group") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Known Allergies") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = chronicConditions, onValueChange = { chronicConditions = it }, label = { Text("Chronic Conditions") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = emergencyContactName, onValueChange = { emergencyContactName = it }, label = { Text("Emergency Contact Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = emergencyContactPhone, onValueChange = { emergencyContactPhone = it }, label = { Text("Emergency Phone") }, modifier = Modifier.fillMaxWidth())
                            Button(onClick = { isEditing = false }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue), modifier = Modifier.fillMaxWidth()) {
                                Text("Save Metadata")
                            }
                        } else {
                            ProfileDetailRow("Known Allergies", allergies, Icons.Default.Warning)
                            ProfileDetailRow("Chronic Diseases", chronicConditions, Icons.Default.MedicalServices)
                            ProfileDetailRow("Emergency Contact", "$emergencyContactName ($emergencyContactPhone)", Icons.Default.ContactPhone)
                        }
                    }
                }
            }

            // Action Buttons: AI Health Report & App Feedback
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Export & App Feedback", fontSize = 15.sp, fontWeight = FontWeight.Bold)

                        Button(
                            onClick = { showReportDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Summarize, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate AI Health Summary Report")
                        }

                        OutlinedButton(
                            onClick = { showFeedbackDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.RateReview, contentDescription = null, tint = PrimaryBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submit App Feedback & Rating", color = PrimaryBlue)
                        }
                    }
                }
            }

            if (feedbackToast) {
                item {
                    Snackbar(containerColor = SafeGreen, contentColor = Color.White) {
                        Text("Thank you for your feedback! It helps improve public health AI safety.")
                    }
                }
            }
        }

        // AI Health Summary Report Modal
        if (showReportDialog) {
            AlertDialog(
                onDismissRequest = { showReportDialog = false },
                title = { Text("AI Health Summary Report", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Patient Name: $name (Age: $age, Blood: $bloodGroup)")
                        Text("Allergies: $allergies")
                        Text("Chronic Conditions: $chronicConditions")
                        Divider()
                        Text("WHO/CDC Public Health Summary:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("• Triage logs and symptom history saved locally in offline Room DB.\n• Consulted AI regarding primary respiratory & fever prevention protocols.\n• Recommended next steps: Maintain annual flu/boosters and monitor hydration.", fontSize = 12.sp, lineHeight = 17.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val sendIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, "Nexus Health AI Summary Report for $name\nBlood Group: $bloodGroup\nAllergies: $allergies")
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export Health Report"))
                            showReportDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) { Text("Export Report") }
                },
                dismissButton = { TextButton(onClick = { showReportDialog = false }) { Text("Close") } }
            )
        }

        // Feedback Dialog
        if (showFeedbackDialog) {
            AlertDialog(
                onDismissRequest = { showFeedbackDialog = false },
                title = { Text("Rate Chatbot & Report Feedback", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Your rating helps improve evidence-based public health responses:", fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { star ->
                                IconButton(onClick = { rating = star }) {
                                    Icon(
                                        imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Star $star",
                                        tint = CautionYellow
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = feedbackText,
                            onValueChange = { feedbackText = it },
                            label = { Text("Feedback or suggestions...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        feedbackToast = true
                        showFeedbackDialog = false
                    }) { Text("Submit Feedback") }
                },
                dismissButton = { TextButton(onClick = { showFeedbackDialog = false }) { Text("Cancel") } }
            )
        }
    }
}

@Composable
fun ProfileDetailRow(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
