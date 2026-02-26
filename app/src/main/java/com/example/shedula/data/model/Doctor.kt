package com.example.shedula.data.model

data class Doctor(
    val id: String,
    val name: String,
    val specialization: String,
    val hospital: String,
    val rating: Double,
    val reviewCount: Int,
    val experience: Int,
    val patientCount: Int,
    val about: String,
    val services: List<String>,
    val fee: Int,
    val imageInitials: String,
    val imageResId: Int? = null,
    val availableToday: Boolean = true,
    val location: String,
    val languages: List<String>
)