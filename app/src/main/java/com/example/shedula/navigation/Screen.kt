package com.example.shedula.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object SearchDoctor : Screen("search_doctor")
    object DoctorProfile : Screen("doctor_profile/{doctorId}") {
        fun createRoute(doctorId: String) = "doctor_profile/$doctorId"
    }
    object Booking : Screen("booking/{doctorId}?rescheduleId={rescheduleId}") {
        fun createRoute(doctorId: String, rescheduleId: String? = null) = 
            "booking/$doctorId${if (rescheduleId != null) "?rescheduleId=$rescheduleId" else ""}"
    }
    object PatientDetails : Screen("patient_details/{appointmentId}/{mode}") {
        fun createRoute(appointmentId: String, mode: String) = "patient_details/$appointmentId/$mode"
    }
    object AppointmentCancellation : Screen("appointment_cancellation/{appointmentId}") {
        fun createRoute(appointmentId: String) = "appointment_cancellation/$appointmentId"
    }
    object ReviewDetails : Screen("review_details/{appointmentId}") {
        fun createRoute(appointmentId: String) = "review_details/$appointmentId"
    }
    object Payment : Screen("payment/{appointmentId}") {
        fun createRoute(appointmentId: String) = "payment/$appointmentId"
    }
    object RescheduleConfirm : Screen("reschedule_confirm/{appointmentId}/{newDate}/{newTime}") {
        fun createRoute(appointmentId: String, newDate: String, newTime: String) =
            "reschedule_confirm/$appointmentId/${newDate.replace("/","|").replace(" ","_")}/${newTime.replace(":","-").replace(" ","_")}"
    }
    object BookingSuccess : Screen("booking_success/{appointmentId}?isReschedule={isReschedule}") {
        fun createRoute(appointmentId: String, isReschedule: Boolean = false) = 
            "booking_success/$appointmentId?isReschedule=$isReschedule"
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
    object SavedAddresses : Screen("saved_addresses")
}
