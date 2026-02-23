package com.example.shedula.viewmodel
import kotlinx.coroutines.flow.update
import androidx.lifecycle.ViewModel
import com.example.shedula.data.model.*
import com.example.shedula.data.repository.MockRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import com.example.shedula.ui.screens.AppointmentStore

// ─────────────────────────────────────────────────────────────────────────────
// Login ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class LoginUiState(
    val phone: String = "",
    val otp: String = "",
    val showOtpField: Boolean = false,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val countdown: Int = 30
)

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onPhoneChange(phone: String) {
        if (_uiState.value.showOtpField) return
        _uiState.value = _uiState.value.copy(phone = phone.filter { it.isDigit() }.take(10), error = null)
    }

    fun onOtpChange(otp: String) {
        _uiState.value = _uiState.value.copy(otp = otp.filter { it.isDigit() }.take(6), error = null)
        if (_uiState.value.otp.length == 6) {
            verifyOtp()
        }
    }

    fun onSendOtpClick() {
        val phone = _uiState.value.phone
        if (phone.length < 10) {
            _uiState.value = _uiState.value.copy(error = "Please enter a valid 10-digit number")
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true)
        // Simulate network delay
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            showOtpField = true,
            error = null,
            countdown = 30
        )
        startCountdown()
    }

    private fun startCountdown() {
        viewModelScope.launch {
            while (_uiState.value.countdown > 0) {
                delay(1000)
                _uiState.value = _uiState.value.copy(countdown = _uiState.value.countdown - 1)
            }
        }
    }

    fun verifyOtp() {
        if (_uiState.value.otp == "123456") { // Mock OTP
            _uiState.value = _uiState.value.copy(isLoading = true)
            _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
        } else if (_uiState.value.otp.length == 6) {
            _uiState.value = _uiState.value.copy(error = "Invalid OTP. Try 123456")
        }
    }

    fun onResendOtp() {
        _uiState.value = _uiState.value.copy(otp = "", error = null, countdown = 30)
        // Simulate resend
    }

    fun onBackToPhone() {
        _uiState.value = _uiState.value.copy(showOtpField = false, otp = "")
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Search ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class SearchUiState(
    val query: String = "",
    val doctors: List<Doctor> = MockRepository.doctors,
    val isLoading: Boolean = false,
    val selectedFilter: String = "All"
)

val specializations = listOf("All", "Cardiologist", "Orthopedic", "Dermatologist", "Neurologist", "Pediatrician", "Gastroenterologist")

class SearchViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            query = query,
            doctors = MockRepository.searchDoctors(query)
        )
    }

    fun onFilterSelect(filter: String) {
        val filtered = if (filter == "All") MockRepository.doctors
        else MockRepository.doctors.filter { it.specialization.contains(filter, true) }
        _uiState.value = _uiState.value.copy(selectedFilter = filter, doctors = filtered)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Doctor Profile ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class DoctorProfileUiState(
    val doctor: Doctor? = null,
    val isLoading: Boolean = true
)

class DoctorProfileViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DoctorProfileUiState())
    val uiState: StateFlow<DoctorProfileUiState> = _uiState.asStateFlow()

    fun loadDoctor(doctorId: String) {
        val doctor = MockRepository.getDoctorById(doctorId)
        _uiState.value = DoctorProfileUiState(doctor = doctor, isLoading = false)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Booking ViewModel
// ─────────────────────────────────────────────────────────────────────────────

enum class BookingStep { DATE, TIME, CONFIRM }

data class BookingUiState(
    val doctor: Doctor? = null,
    val step: BookingStep = BookingStep.DATE,
    val selectedDate: String = "",
    val selectedTime: String = "",
    val consultingType: ConsultingType = ConsultingType.CLINIC,
    val availableSlots: List<String> = MockRepository.timeSlots,
    val isConfirmed: Boolean = false,
    val generatedTokenNumber: Int = (1..50).random()
)

class BookingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun loadDoctor(doctorId: String) {
        _uiState.value = _uiState.value.copy(
            doctor = MockRepository.getDoctorById(doctorId)
        )
    }

    fun onDateSelect(date: String) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
    }

    fun onConsultingTypeSelect(type: ConsultingType) {
        _uiState.value = _uiState.value.copy(consultingType = type)
    }

    fun onNextFromDate() {
        if (_uiState.value.selectedDate.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(step = BookingStep.TIME)
        }
    }

    fun onTimeSelect(time: String) {
        _uiState.value = _uiState.value.copy(selectedTime = time)
    }

    fun onNextFromTime() {
        if (_uiState.value.selectedTime.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(step = BookingStep.CONFIRM)
        }
    }

    fun onConfirmBooking() {

        val state = _uiState.value
        val doctor = state.doctor ?: return

        // 🔥 Create new appointment
        val newAppointment = Appointment(
            id = "A${System.currentTimeMillis()}",
            doctorId = doctor.id,
            doctorName = doctor.name,
            doctorSpecialization = doctor.specialization,
            doctorInitials = doctor.imageInitials,
            date = state.selectedDate,
            time = state.selectedTime,
            hospital = doctor.hospital,
            consultingType = state.consultingType,
            patientName = "Self",
            fee = doctor.fee,
            status = AppointmentStatus.UPCOMING,
            tokenNumber = state.generatedTokenNumber,
            queuePosition = (1..10).random()
        )

        // 🔥 Add to global store
        AppointmentStore.add(newAppointment)

        // ✅ Mark confirmed
        _uiState.value = state.copy(isConfirmed = true)
    }
    fun onBack() {
        _uiState.value = _uiState.value.copy(
            step = when (_uiState.value.step) {
                BookingStep.DATE -> BookingStep.DATE
                BookingStep.TIME -> BookingStep.DATE
                BookingStep.CONFIRM -> BookingStep.TIME
            }
        )
    }
}
// ─────────────────────────────────────────────────────────────────────────────
// Patient Details ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class PatientDetailsUiState(
    val name: String = "",
    val age: String = "",
    val gender: String = "Male",
    val weight: String = "",
    val complaint: String = "",
    val isSaved: Boolean = false
)

class PatientDetailsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PatientDetailsUiState())
    val uiState: StateFlow<PatientDetailsUiState> = _uiState.asStateFlow()

    fun onNameChange(v: String) { _uiState.value = _uiState.value.copy(name = v) }
    fun onAgeChange(v: String) { _uiState.value = _uiState.value.copy(age = v) }
    fun onGenderChange(v: String) { _uiState.value = _uiState.value.copy(gender = v) }
    fun onWeightChange(v: String) { _uiState.value = _uiState.value.copy(weight = v) }
    fun onComplaintChange(v: String) { _uiState.value = _uiState.value.copy(complaint = v) }
    fun onSubmit() { _uiState.value = _uiState.value.copy(isSaved = true) }
}

// ─────────────────────────────────────────────────────────────────────────────
// Appointments ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class AppointmentsUiState(
    val allAppointments: List<Appointment> = MockRepository.appointments,
    val selectedTab: Int = 0
)

class AppointmentsViewModel : ViewModel() {

    init {
        if (AppointmentStore.appointments.value.isEmpty()) {
            AppointmentStore.setInitial(MockRepository.appointments)
        }
    }

    val appointments = AppointmentStore.appointments

    fun cancelAppointment(id: String) {
        val appointment =
            appointments.value.find { it.id == id } ?: return

        AppointmentStore.update(
            appointment.copy(status = AppointmentStatus.CANCELLED)
        )
    }

    fun rescheduleAppointment(
        id: String,
        newDate: String,
        newTime: String
    ) {
        val appointment =
            appointments.value.find { it.id == id } ?: return

        AppointmentStore.update(
            appointment.copy(
                date = newDate,
                time = newTime,
                status = AppointmentStatus.RESCHEDULED   // 🔥 VERY IMPORTANT
            )
        )
    }
    fun getFilteredAppointments(selectedTab: Int): List<Appointment> {
        return when (selectedTab) {
            0 -> appointments.value.filter { it.status == AppointmentStatus.UPCOMING }
            1 -> appointments.value.filter { it.status == AppointmentStatus.PAST }
            2 -> appointments.value.filter { it.status == AppointmentStatus.CANCELLED }
            else -> emptyList()
        }
    }

    fun getAppointmentHistory(): List<Appointment> {
        return appointments.value.filter {
            it.status != AppointmentStatus.UPCOMING
        }
    }
}
// ─────────────────────────────────────────────────────────────────────────────
// Feedback ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class FeedbackUiState(
    val overallRating: Int = 0,
    val waitingRating: Int = 0,
    val doctorRating: Int = 0,
    val comment: String = "",
    val isSubmitted: Boolean = false
)

class FeedbackViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FeedbackUiState())
    val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()

    fun onOverallRating(r: Int) { _uiState.value = _uiState.value.copy(overallRating = r) }
    fun onWaitingRating(r: Int) { _uiState.value = _uiState.value.copy(waitingRating = r) }
    fun onDoctorRating(r: Int) { _uiState.value = _uiState.value.copy(doctorRating = r) }
    fun onCommentChange(c: String) { _uiState.value = _uiState.value.copy(comment = c) }
    fun onSubmit() { _uiState.value = _uiState.value.copy(isSubmitted = true) }
}

// ─────────────────────────────────────────────────────────────────────────────
// Family ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class FamilyUiState(
    val members: List<FamilyMember> = MockRepository.familyMembers,
    val showAddDialog: Boolean = false
)





// UI State

class FamilyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FamilyUiState())
    val uiState: StateFlow<FamilyUiState> = _uiState

    fun addMember(name: String, relation: String, age: Int) {

        val newMember = FamilyMember(
            id = System.currentTimeMillis().toString(),   // simple unique id
            name = name,
            relation = relation,
            age = age,
            initials = name
                .split(" ")
                .map { it.first().uppercase() }
                .joinToString("")
        )

        _uiState.update { current ->
            current.copy(
                members = current.members + newMember
            )
        }
    }
}
// ─────────────────────────────────────────────────────────────────────────────
// Support ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class SupportUiState(
    val tickets: List<SupportTicket> = MockRepository.supportTickets,
    val selectedTab: Int = 0
)

class SupportViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SupportUiState())
    val uiState: StateFlow<SupportUiState> = _uiState.asStateFlow()

    fun onTabSelect(i: Int) { _uiState.value = _uiState.value.copy(selectedTab = i) }
    fun getFilteredTickets(): List<SupportTicket> {
        return if (_uiState.value.selectedTab == 0)
            _uiState.value.tickets.filter { it.status == TicketStatus.OPEN }
        else
            _uiState.value.tickets.filter { it.status == TicketStatus.RESOLVED }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Chat ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class ChatUiState(
    val doctor: Doctor? = null,
    val messages: List<ChatMessage> = MockRepository.chatMessages,
    val input: String = ""
)

class ChatViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun loadDoctor(doctorId: String) {
        _uiState.value = _uiState.value.copy(doctor = MockRepository.getDoctorById(doctorId))
    }

    fun onInputChange(v: String) { _uiState.value = _uiState.value.copy(input = v) }

    fun onSendMessage() {
        val text = _uiState.value.input.trim()
        if (text.isEmpty()) return
        val newMsg = ChatMessage(
            id = "M${_uiState.value.messages.size + 1}",
            message = text,
            isFromUser = true,
            timestamp = "Now",
            senderName = "You"
        )
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + newMsg,
            input = ""
        )
    }
}
