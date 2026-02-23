package com.example.shedula.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SearchDoctor : Screen("search_doctor")
    object DoctorProfile : Screen("doctor_profile/{doctorId}") {
        fun createRoute(doctorId: String) = "doctor_profile/$doctorId"
    }
    object Booking : Screen("booking/{doctorId}") {
        fun createRoute(doctorId: String) = "booking/$doctorId"
    }
    object PatientDetails : Screen("patient_details/{appointmentId}") {
        fun createRoute(appointmentId: String) = "patient_details/$appointmentId"
    }
    object MyAppointments : Screen("my_appointments")
    object AppointmentDetails : Screen("appointment_details/{appointmentId}") {
        fun createRoute(appointmentId: String) = "appointment_details/$appointmentId"
    }
    object Chat : Screen("chat/{doctorId}") {
        fun createRoute(doctorId: String) = "chat/$doctorId"
    }
    object Feedback : Screen("feedback/{appointmentId}") {
        fun createRoute(appointmentId: String) = "feedback/$appointmentId"
    }
    object Reminders : Screen("reminders")
    object ReEngagement : Screen("re_engagement/{appointmentId}") {
        fun createRoute(appointmentId: String) = "re_engagement/$appointmentId"
    }
    object FamilyManagement : Screen("family_management")
    object Support : Screen("support")
    object GoogleReview : Screen("google_review/{doctorId}") {
        fun createRoute(doctorId: String) = "google_review/$doctorId"
    }
    object Profile : Screen("profile")
    object RateApp : Screen("rate_app")
    object Records : Screen("records")
    object PersonalInformation : Screen("personal_information")
}
