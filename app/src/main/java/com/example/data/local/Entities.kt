package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "user" or "ai"
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isEmergency: Boolean = false,
    val topic: String = "General"
)

@Entity(tableName = "symptom_logs")
data class SymptomLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val symptomName: String,
    val severity: String, // "Mild", "Moderate", "Severe"
    val temperature: Float = 37.0f,
    val triageTier: Int = 3, // 1 (Red Flag), 2 (High Risk), 3 (Education)
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "health_articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val fullText: String,
    val prevention: String,
    val symptomsList: String,
    val isBookmarked: Boolean = false
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val type: String // "Hotline", "Hospital", "Personal"
)
