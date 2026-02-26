package com.example.shedula.data.model

enum class AppointmentStatus { UPCOMING, PAST, CANCELLED ,RESCHEDULED,DOCTOR_CANCELLED}
enum class ConsultingType { CLINIC, ONLINE }

data class Appointment(
    val id: String,
    val doctorId: String,
    val doctorName: String,
    val doctorSpecialization: String,
    val doctorInitials: String,
    val date: String,
    val time: String,
    val hospital: String,
    val consultingType: ConsultingType,
    val patientName: String,
    val patientAge: String? = null,
    val patientGender: String? = null,
    val patientWeight: String? = null,
    val complaint: String? = null,
    val fee: Int,
    val status: AppointmentStatus,
    val tokenNumber: Int,
    val queuePosition: Int,
    val rating: Int? = null
)
