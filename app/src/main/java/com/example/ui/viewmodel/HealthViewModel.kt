package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.HealthRepository
import com.example.data.repository.GroundedSearchResult
import com.example.data.repository.WebSourceInfo
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OutbreakData(
    val disease: String,
    val region: String,
    val alertLevel: String, // "CRITICAL", "HIGH", "MODERATE", "LOW"
    val reportedCases: Int,
    val trend: String, // "UP", "DOWN", "STABLE"
    val advisory: String
)

data class OutbreakAlert(
    val id: String,
    val diseaseName: String,
    val region: String,
    val alertLevel: String, // "CRITICAL", "HIGH", "MODERATE", "LOW"
    val activeCases: Int,
    val caseSpikePercent: Int, // e.g. 48 for +48% spike
    val isSpikeAlert: Boolean, // whether sudden spike detected
    val advisoryText: String,
    val timestamp: String,
    val distanceKm: Double = 1.8
)

class HealthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HealthRepository
    val chatMessages: StateFlow<List<ChatEntity>>
    val symptomLogs: StateFlow<List<SymptomLogEntity>>
    val articles: StateFlow<List<ArticleEntity>>
    val emergencyContacts: StateFlow<List<EmergencyContactEntity>>

    // Chat State
    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Triage Interactive Tool State
    private val _selectedSymptom = MutableStateFlow("Fever & Chills")
    val selectedSymptom: StateFlow<String> = _selectedSymptom.asStateFlow()

    private val _symptomSeverity = MutableStateFlow("Moderate")
    val symptomSeverity: StateFlow<String> = _symptomSeverity.asStateFlow()

    private val _bodyTemperature = MutableStateFlow(37.8f)
    val bodyTemperature: StateFlow<Float> = _bodyTemperature.asStateFlow()

    private val _symptomDurationDays = MutableStateFlow(2)
    val symptomDurationDays: StateFlow<Int> = _symptomDurationDays.asStateFlow()

    private val _hasRiskFactors = MutableStateFlow(false)
    val hasRiskFactors: StateFlow<Boolean> = _hasRiskFactors.asStateFlow()

    // Calculated Triage Outcome
    private val _triageTier = MutableStateFlow(3) // 1: Red Flag Emergency, 2: High Risk Telemed, 3: Mild Home Care
    val triageTier: StateFlow<Int> = _triageTier.asStateFlow()

    private val _triageRecommendation = MutableStateFlow("")
    val triageRecommendation: StateFlow<String> = _triageRecommendation.asStateFlow()

    // Public Health Outbreaks Surveillance List
    private val _outbreakReports = MutableStateFlow<List<OutbreakData>>(emptyList())
    val outbreakReports: StateFlow<List<OutbreakData>> = _outbreakReports.asStateFlow()

    // Anonymous Outbreak Log Toast/Message State
    private val _userReportSuccess = MutableStateFlow(false)
    val userReportSuccess: StateFlow<Boolean> = _userReportSuccess.asStateFlow()

    // Authentication State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userName = MutableStateFlow("Dr. Alex Morgan")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userRole = MutableStateFlow("Public Health Officer") // User or Public Health Admin
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    // Family Member Profile Selection
    private val _activeFamilyProfile = MutableStateFlow("Self (Primary)")
    val activeFamilyProfile: StateFlow<String> = _activeFamilyProfile.asStateFlow()

    val familyProfiles = listOf("Self (Primary)", "Child (Leo - 6 yrs)", "Senior (Grandma Mary - 74 yrs)")

    // Health Risk Assessment State
    private val _riskSmoking = MutableStateFlow(false)
    val riskSmoking: StateFlow<Boolean> = _riskSmoking.asStateFlow()

    private val _riskAlcohol = MutableStateFlow(false)
    val riskAlcohol: StateFlow<Boolean> = _riskAlcohol.asStateFlow()

    private val _riskSedentary = MutableStateFlow(true)
    val riskSedentary: StateFlow<Boolean> = _riskSedentary.asStateFlow()

    private val _riskFamilyDiabetes = MutableStateFlow(true)
    val riskFamilyDiabetes: StateFlow<Boolean> = _riskFamilyDiabetes.asStateFlow()

    private val _riskFamilyHypertension = MutableStateFlow(false)
    val riskFamilyHypertension: StateFlow<Boolean> = _riskFamilyHypertension.asStateFlow()

    // Quiz Game Points & Badges
    private val _quizPoints = MutableStateFlow(120)
    val quizPoints: StateFlow<Int> = _quizPoints.asStateFlow()

    private val _unlockedBadges = MutableStateFlow(listOf("Public Health Scholar", "Dengue Awareness Champion"))
    val unlockedBadges: StateFlow<List<String>> = _unlockedBadges.asStateFlow()

    // User Location & Regional Outbreak Alerts State
    private val _userLocationRegion = MutableStateFlow("South Metropolitan Zone")
    val userLocationRegion: StateFlow<String> = _userLocationRegion.asStateFlow()

    val availableRegions = listOf(
        "South Metropolitan Zone",
        "Northern District",
        "Eastern Rural Sector",
        "Central Urban Area"
    )

    private val _regionalAlerts = MutableStateFlow<List<OutbreakAlert>>(emptyList())
    val regionalAlerts: StateFlow<List<OutbreakAlert>> = _regionalAlerts.asStateFlow()

    // Notification Listener State for Sudden Case Spikes
    private val _notificationListenerEnabled = MutableStateFlow(true)
    val notificationListenerEnabled: StateFlow<Boolean> = _notificationListenerEnabled.asStateFlow()

    private val _activeSpikeNotification = MutableStateFlow<OutbreakAlert?>(null)
    val activeSpikeNotification: StateFlow<OutbreakAlert?> = _activeSpikeNotification.asStateFlow()

    // Google Search Grounding Public Health & Outbreak Search State
    private val _searchQuery = MutableStateFlow("Dengue fever outbreak updates")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchLoading = MutableStateFlow(false)
    val isSearchLoading: StateFlow<Boolean> = _isSearchLoading.asStateFlow()

    private val _groundedSearchResult = MutableStateFlow<GroundedSearchResult?>(null)
    val groundedSearchResult: StateFlow<GroundedSearchResult?> = _groundedSearchResult.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun executeGroundedOutbreakSearch(queryOverride: String? = null) {
        val q = queryOverride ?: _searchQuery.value
        if (q.isBlank()) return
        _isSearchLoading.value = true
        viewModelScope.launch {
            try {
                val result = repository.searchPublicHealthGroundedInfo(q)
                _groundedSearchResult.value = result
            } catch (e: Exception) {
                _groundedSearchResult.value = GroundedSearchResult(
                    query = q,
                    summaryText = "Unable to execute live grounded search at this time. Please verify network connection."
                )
            } finally {
                _isSearchLoading.value = false
            }
        }
    }

    init {
        val database = HealthDatabase.getDatabase(application)
        repository = HealthRepository(database.healthDao())

        chatMessages = repository.chatMessages.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        symptomLogs = repository.symptomLogs.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        articles = repository.articles.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        emergencyContacts = repository.emergencyContacts.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            loadOutbreakSurveillance()
            fetchRegionalAlertsForLocation(_userLocationRegion.value)
            calculateTriage()
            executeGroundedOutbreakSearch("Dengue fever outbreak updates")
        }
    }

    private fun loadOutbreakSurveillance() {
        _outbreakReports.value = listOf(
            OutbreakData(
                disease = "Dengue Fever",
                region = "South Metropolitan Zone",
                alertLevel = "HIGH",
                reportedCases = 1240,
                trend = "UP",
                advisory = "Aedes mosquito vector control in progress. Clear standing water."
            ),
            OutbreakData(
                disease = "Influenza A (H1N1)",
                region = "Northern District",
                alertLevel = "MODERATE",
                reportedCases = 890,
                trend = "STABLE",
                advisory = "Annual flu vaccination available at community health centers."
            ),
            OutbreakData(
                disease = "Waterborne Diarrheal Illness",
                region = "Eastern Rural Sector",
                alertLevel = "CRITICAL",
                reportedCases = 310,
                trend = "UP",
                advisory = "Boil drinking water before consumption. Free ORS packets distributed."
            ),
            OutbreakData(
                disease = "Respiratory Syncytial Virus (RSV)",
                region = "Central Urban Area",
                alertLevel = "LOW",
                reportedCases = 145,
                trend = "DOWN",
                advisory = "Standard hand hygiene and pediatric monitoring advised."
            )
        )
    }

    // Triage Setters
    fun setSelectedSymptom(symptom: String) {
        _selectedSymptom.value = symptom
        calculateTriage()
    }

    fun setSymptomSeverity(severity: String) {
        _symptomSeverity.value = severity
        calculateTriage()
    }

    fun setBodyTemperature(temp: Float) {
        _bodyTemperature.value = temp
        calculateTriage()
    }

    fun setSymptomDurationDays(days: Int) {
        _symptomDurationDays.value = days
        calculateTriage()
    }

    fun setHasRiskFactors(hasRisk: Boolean) {
        _hasRiskFactors.value = hasRisk
        calculateTriage()
    }

    fun calculateTriage() {
        val temp = _bodyTemperature.value
        val severity = _symptomSeverity.value
        val duration = _symptomDurationDays.value
        val risk = _hasRiskFactors.value
        val symptom = _selectedSymptom.value

        // Tier 1: Emergency Red Flag Criteria
        if (temp >= 40.0f || severity == "Critical Red Flag" ||
            symptom.contains("Chest Pain") || symptom.contains("Difficulty Breathing") ||
            (temp >= 39.5f && duration >= 4)) {
            _triageTier.value = 1
            _triageRecommendation.value = "🚨 TIER 1: EMERGENCY MEDICAL RED FLAG\n" +
                    "Your indicators show potential acute health distress. Immediately call 911 or visit the nearest emergency hospital department."
            return
        }

        // Tier 2: High Risk Telemedicine / Urgent Care Criteria
        if (severity == "Severe" || temp >= 38.5f || (duration >= 3 && risk) || risk) {
            _triageTier.value = 2
            _triageRecommendation.value = "⚠️ TIER 2: URGENT CLINICAL EVALUATION ADVISED\n" +
                    "Your symptoms indicate elevated risk due to duration or underlying factors. Schedule an urgent care appointment or teleconsultation with a doctor within 24 hours."
            return
        }

        // Tier 3: Mild / Home Care & Self Monitoring
        _triageTier.value = 3
        _triageRecommendation.value = "🟢 TIER 3: MILD SYMPTOMS & HOME SELF-CARE\n" +
                "Symptoms appear mild and manageable at home. Maintain hydration, rest, monitor temperature every 6 hours, and re-assess if symptoms worsen."
    }

    fun saveCurrentTriageToJournal() {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val log = SymptomLogEntity(
            date = currentDate,
            symptomName = _selectedSymptom.value,
            severity = _symptomSeverity.value,
            temperature = _bodyTemperature.value,
            triageTier = _triageTier.value,
            notes = "Duration: ${_symptomDurationDays.value} day(s). High Risk Factors: ${if (_hasRiskFactors.value) "Yes" else "No"}."
        )

        viewModelScope.launch {
            repository.addSymptomLog(log)
        }
    }

    fun sendMessageToAI(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _isChatLoading.value = true

            val isEmergency = repository.isEmergencyQuery(query)
            // Save User Message
            repository.saveMessage(sender = "user", text = query, isEmergency = isEmergency)

            // Get AI response
            val aiResponse = repository.askGeminiHealthAssistant(query)

            // Save AI Message
            repository.saveMessage(sender = "ai", text = aiResponse, isEmergency = isEmergency)

            _isChatLoading.value = false
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    fun deleteLog(id: Long) {
        viewModelScope.launch {
            repository.deleteSymptomLog(id)
        }
    }

    fun submitAnonymousOutbreakReport(disease: String, district: String) {
        viewModelScope.launch {
            _userReportSuccess.value = true
            // Update local outbreak counter visually
            val updated = _outbreakReports.value.map { outbreak ->
                if (outbreak.disease.contains(disease, ignoreCase = true)) {
                    outbreak.copy(reportedCases = outbreak.reportedCases + 1)
                } else outbreak
            }
            _outbreakReports.value = updated
        }
    }

    fun resetReportSuccess() {
        _userReportSuccess.value = false
    }

    // Auth Actions
    fun loginUser(name: String, role: String) {
        _userName.value = name
        _userRole.value = role
        _isLoggedIn.value = true
    }

    fun logoutUser() {
        _isLoggedIn.value = false
    }

    fun setFamilyProfile(profile: String) {
        _activeFamilyProfile.value = profile
    }

    fun toggleRiskSmoking() { _riskSmoking.value = !_riskSmoking.value }
    fun toggleRiskAlcohol() { _riskAlcohol.value = !_riskAlcohol.value }
    fun toggleRiskSedentary() { _riskSedentary.value = !_riskSedentary.value }
    fun toggleRiskFamilyDiabetes() { _riskFamilyDiabetes.value = !_riskFamilyDiabetes.value }
    fun toggleRiskFamilyHypertension() { _riskFamilyHypertension.value = !_riskFamilyHypertension.value }

    fun addQuizPoints(points: Int, badge: String? = null) {
        _quizPoints.value = _quizPoints.value + points
        if (badge != null && !_unlockedBadges.value.contains(badge)) {
            _unlockedBadges.value = _unlockedBadges.value + badge
        }
    }

    // Regional Disease Alerts & Notification Listener Logic
    fun fetchRegionalAlertsForLocation(region: String) {
        val masterAlertsList = listOf(
            OutbreakAlert(
                id = "ALERT_101",
                diseaseName = "Dengue Fever Vector",
                region = "South Metropolitan Zone",
                alertLevel = "HIGH",
                activeCases = 1240,
                caseSpikePercent = 48,
                isSpikeAlert = true,
                advisoryText = "Mosquito vector activity peaked (+48%). Clear standing water & apply DEET repellent.",
                timestamp = "10 mins ago",
                distanceKm = 1.8
            ),
            OutbreakAlert(
                id = "ALERT_102",
                diseaseName = "Chikungunya Outbreak",
                region = "South Metropolitan Zone",
                alertLevel = "MODERATE",
                activeCases = 310,
                caseSpikePercent = 15,
                isSpikeAlert = false,
                advisoryText = "Monitor joint pain & fever. Consult local health center if fever lasts >48h.",
                timestamp = "2 hours ago",
                distanceKm = 3.2
            ),
            OutbreakAlert(
                id = "ALERT_103",
                diseaseName = "Influenza A (H1N1)",
                region = "Northern District",
                alertLevel = "MODERATE",
                activeCases = 890,
                caseSpikePercent = 35,
                isSpikeAlert = true,
                advisoryText = "Seasonal influenza surge (+35%). Free vaccinations available at Northern Health Clinic.",
                timestamp = "1 hour ago",
                distanceKm = 12.5
            ),
            OutbreakAlert(
                id = "ALERT_104",
                diseaseName = "Avian Flu Precaution",
                region = "Northern District",
                alertLevel = "LOW",
                activeCases = 42,
                caseSpikePercent = 5,
                isSpikeAlert = false,
                advisoryText = "Avoid direct contact with live poultry markets in Northern District.",
                timestamp = "5 hours ago",
                distanceKm = 15.0
            ),
            OutbreakAlert(
                id = "ALERT_105",
                diseaseName = "Waterborne Diarrheal Illness",
                region = "Eastern Rural Sector",
                alertLevel = "CRITICAL",
                activeCases = 310,
                caseSpikePercent = 65,
                isSpikeAlert = true,
                advisoryText = "Boil all drinking water in Eastern Sector. Free ORS rehydration packets distributed.",
                timestamp = "30 mins ago",
                distanceKm = 24.1
            ),
            OutbreakAlert(
                id = "ALERT_106",
                diseaseName = "Respiratory Syncytial Virus (RSV)",
                region = "Central Urban Area",
                alertLevel = "MODERATE",
                activeCases = 415,
                caseSpikePercent = 28,
                isSpikeAlert = true,
                advisoryText = "Pediatric RSV surge in Central Urban Area. Practice strict hand hygiene in daycares.",
                timestamp = "15 mins ago",
                distanceKm = 5.4
            )
        )

        val filtered = masterAlertsList.filter { it.region.equals(region, ignoreCase = true) }
        _regionalAlerts.value = filtered

        runNotificationListener(filtered)
    }

    private fun runNotificationListener(alerts: List<OutbreakAlert>) {
        if (!_notificationListenerEnabled.value) return

        // Notification Listener intercepts sudden case spikes (caseSpikePercent >= 20 or isSpikeAlert == true)
        val spike = alerts.firstOrNull { it.isSpikeAlert || it.caseSpikePercent >= 20 }
        _activeSpikeNotification.value = spike
    }

    fun setUserLocationRegion(region: String) {
        _userLocationRegion.value = region
        fetchRegionalAlertsForLocation(region)
    }

    fun toggleNotificationListener() {
        val newStatus = !_notificationListenerEnabled.value
        _notificationListenerEnabled.value = newStatus
        if (newStatus) {
            runNotificationListener(_regionalAlerts.value)
        } else {
            _activeSpikeNotification.value = null
        }
    }

    fun simulateSuddenCaseSpike(diseaseName: String = "Dengue Fever Vector", spikePercent: Int = 72) {
        val currentRegion = _userLocationRegion.value
        val currentList = _regionalAlerts.value

        val updatedList = if (currentList.any { it.diseaseName.contains(diseaseName, ignoreCase = true) }) {
            currentList.map { alert ->
                if (alert.diseaseName.contains(diseaseName, ignoreCase = true)) {
                    alert.copy(
                        caseSpikePercent = spikePercent,
                        isSpikeAlert = true,
                        alertLevel = "CRITICAL",
                        activeCases = alert.activeCases + 210,
                        timestamp = "JUST NOW"
                    )
                } else alert
            }
        } else {
            currentList + OutbreakAlert(
                id = "ALERT_SIM_${System.currentTimeMillis()}",
                diseaseName = diseaseName,
                region = currentRegion,
                alertLevel = "CRITICAL",
                activeCases = 1450,
                caseSpikePercent = spikePercent,
                isSpikeAlert = true,
                advisoryText = "EMERGENCY: Sudden $spikePercent% case spike in $diseaseName detected in $currentRegion!",
                timestamp = "JUST NOW",
                distanceKm = 1.2
            )
        }

        _regionalAlerts.value = updatedList

        val spike = updatedList.firstOrNull { it.diseaseName.contains(diseaseName, ignoreCase = true) }
        if (_notificationListenerEnabled.value && spike != null) {
            _activeSpikeNotification.value = spike
        }
    }

    fun dismissSpikeNotification() {
        _activeSpikeNotification.value = null
    }
}
