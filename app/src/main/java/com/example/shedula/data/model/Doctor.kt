package com.example.shedula.data.model

data class Doctor(
    val id: String,
    val name: String,
    val specialization: String,
    val hospital: String,
    val rating: Double,
    val reviewCount: Int,
    val experience: Int,
    val patientCount: Int,          // ✅ ADD THIS
    val about: String,
    val services: List<String>,
    val fee: Int,
    val imageInitials: String,
    val availableToday: Boolean = true,
    val location: String,
    val languages: List<String>
)