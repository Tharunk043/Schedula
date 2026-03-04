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
import com.example.shedula.data.repository.MockRepository.appointments
import com.example.shedula.ui.screens.appointments.AppointmentStore
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.util.*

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
    val selectedFilter: String = "All",
    val upcomingAppointmentsCount: Int = 0
)

val specializations = listOf("All", "Cardiologist", "Orthopedic", "Dermatologist", "Neurologist", "Pediatrician", "Gastroenterologist")

class SearchViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        observeAppointments()
    }

    private fun observeAppointments() {
        viewModelScope.launch {
            AppointmentStore.appointments.collect { list ->

                val upcomingCount = list.count {
                    it.status == AppointmentStatus.UPCOMING
                }

                _uiState.update {
                    it.copy(upcomingAppointmentsCount = upcomingCount)
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            query = query,
            doctors = MockRepository.searchDoctors(query)
        )
    }

    fun onFilterSelect(filter: String) {
        val filtered = if (filter == "All")
            MockRepository.doctors
        else
            MockRepository.doctors.filter {
                it.specialization.contains(filter, true)
            }

        _uiState.value = _uiState.value.copy(
            selectedFilter = filter,
            doctors = filtered
        )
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

enum class BookingStep { CONSULTING_TYPE, DATE, TIME, CONFIRM }

data class BookingUiState(
    val doctor: Doctor? = null,
    val step: BookingStep = BookingStep.CONSULTING_TYPE,
    val selectedDate: String = "",
    val selectedTime: String = "",
    val consultingType: ConsultingType = ConsultingType.CLINIC,
    val availableSlots: List<String> = MockRepository.timeSlots,
    val isConfirmed: Boolean = false,
    val createdAppointmentId: String? = null,
    val rescheduleId: String? = null,
    val originalAppointment: Appointment? = null,
    val bookedSlots: List<String> = emptyList(),
    val bookedDates: List<Long> = emptyList()
)

class BookingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun loadDoctor(doctorId: String) {
        _uiState.value = _uiState.value.copy(
            doctor = MockRepository.getDoctorById(doctorId)
        )
    }

    fun loadRescheduleData(rescheduleId: String) {
        val appointment = AppointmentStore.appointments.value.find { it.id == rescheduleId }
        if (appointment != null) {
            _uiState.value = _uiState.value.copy(
                rescheduleId = rescheduleId,
                originalAppointment = appointment,
                selectedDate = appointment.date,
                selectedTime = appointment.time,
                consultingType = appointment.consultingType
            )
        }
    }

    fun onDateSelect(date: String) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
    }

    fun onCustomDateSelect(timestamp: Long?) {
        if (timestamp == null) return
        val date = Date(timestamp)
        val format = SimpleDateFormat("dd MMMM, yy", Locale.getDefault())
        val formattedDate = format.format(date)
        _uiState.value = _uiState.value.copy(selectedDate = formattedDate)
    }

    fun onConsultingTypeSelect(type: ConsultingType) {
        _uiState.value = _uiState.value.copy(consultingType = type)
    }

    fun onConsultingTypeNext() {
        _uiState.value = _uiState.value.copy(step = BookingStep.DATE)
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

        if (state.rescheduleId != null && state.originalAppointment != null) {
            // 🔄 Reschedule: update existing appointment
            val updatedAppointment = state.originalAppointment.copy(
                date = state.selectedDate,
                time = state.selectedTime,
                consultingType = state.consultingType,
                status = AppointmentStatus.UPCOMING
            )
            AppointmentStore.update(updatedAppointment)
            _uiState.value = state.copy(
                isConfirmed = true,
                createdAppointmentId = updatedAppointment.id
            )
        } else {
            val newAppointment = Appointment(
                id = "APT-${System.currentTimeMillis()}",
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
                status = AppointmentStatus.UPCOMING
            )
            AppointmentStore.add(newAppointment)
            _uiState.value = state.copy(
                isConfirmed = true,
                createdAppointmentId = newAppointment.id
            )
        }
    }
    fun onBack() {
        _uiState.value = _uiState.value.copy(
            step = when (_uiState.value.step) {
                BookingStep.CONSULTING_TYPE -> BookingStep.CONSULTING_TYPE
                BookingStep.DATE -> BookingStep.CONSULTING_TYPE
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
    val familyMembers: List<FamilyMember> = MockRepository.familyMembers,
    val selectedFamilyMemberId: String? = null,
    val name: String = "",
    val age: String = "",
    val gender: String = "Male",
    val weight: String = "",
    val complaint: String = "",
    val isSaved: Boolean = false,
    // Which type of patient this booking is for
    val patientType: com.example.shedula.ui.screens.profile.PatientType =
        com.example.shedula.ui.screens.profile.PatientType.MYSELF
)

class PatientDetailsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PatientDetailsUiState())
    val uiState: StateFlow<PatientDetailsUiState> = _uiState.asStateFlow()

    fun setMode(mode: String) {
        // Auto-select MYSELF by default and prefill basic profile info
        onPatientTypeSelect(com.example.shedula.ui.screens.profile.PatientType.MYSELF)
    }

    fun onPatientTypeSelect(type: com.example.shedula.ui.screens.profile.PatientType) {
        when (type) {
            com.example.shedula.ui.screens.profile.PatientType.MYSELF -> {
                // Auto-fill from logged-in user profile (mocked)
                _uiState.value = _uiState.value.copy(
                    patientType = type,
                    name = "Rahul Teja",
                    age = "28",
                    gender = "Male",
                    weight = "70",
                    complaint = "",
                    selectedFamilyMemberId = null
                )
            }
            com.example.shedula.ui.screens.profile.PatientType.FAMILY_MEMBER -> {
                _uiState.value = _uiState.value.copy(
                    patientType = type,
                    name = "",
                    age = "",
                    gender = "Male",
                    weight = "",
                    complaint = "",
                    selectedFamilyMemberId = null
                )
            }
            com.example.shedula.ui.screens.profile.PatientType.NEW_PATIENT -> {
                _uiState.value = _uiState.value.copy(
                    patientType = type,
                    name = "",
                    age = "",
                    gender = "Male",
                    weight = "",
                    complaint = "",
                    selectedFamilyMemberId = null
                )
            }
        }
    }

    fun onNameChange(v: String) { _uiState.value = _uiState.value.copy(name = v, selectedFamilyMemberId = null) }
    fun onAgeChange(v: String) { _uiState.value = _uiState.value.copy(age = v, selectedFamilyMemberId = null) }
    fun onGenderChange(v: String) { _uiState.value = _uiState.value.copy(gender = v, selectedFamilyMemberId = null) }
    fun onWeightChange(v: String) { _uiState.value = _uiState.value.copy(weight = v, selectedFamilyMemberId = null) }
    fun onComplaintChange(v: String) { _uiState.value = _uiState.value.copy(complaint = v) }

    fun onFamilyMemberSelect(member: FamilyMember?) {
        if (member == null) {
            _uiState.value = _uiState.value.copy(
                selectedFamilyMemberId = null,
                name = "",
                age = "",
                gender = "Male",
                weight = ""
            )
        } else {
            _uiState.value = _uiState.value.copy(
                selectedFamilyMemberId = member.id,
                name = member.name,
                age = member.age.toString(),
                gender = if (member.relation.contains("wife", true) || member.relation.contains("mother", true) || member.relation.contains("daughter", true)) "Female" else "Male",
                weight = "" // Mock data doesn't have weight, so keep it empty for user to fill
            )
        }
    }

    fun onSubmit(appointmentId: String) {
        val state = _uiState.value
        val appointments = AppointmentStore.appointments.value
        val appointment = appointments.find { it.id == appointmentId }
        
        if (appointment != null) {
            val updated = appointment.copy(
                patientName = state.name,
                patientAge = state.age,
                patientGender = state.gender,
                patientWeight = state.weight,
                complaint = state.complaint
            )
            AppointmentStore.update(updated)
        }
        
        _uiState.value = state.copy(isSaved = true) 
    }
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
        // Cascade: cancel and shift token numbers of others in same slot
        AppointmentStore.cancelAndReorderTokens(id)
    }

    fun submitFeedback(appointmentId: String, rating: Int) {
        val appointment = appointments.value.find { it.id == appointmentId } ?: return
        AppointmentStore.update(
            appointment.copy(rating = rating)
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
// ─────────────────────────────────────────────────────────────────────────────
// Profile ViewModel
// ─────────────────────────────────────────────────────────────────────────────

data class ProfileUiState(
    val name: String = "Rahul Teja",
    val phone: String = "+91 9876543210",
    val profileImageUri: String? = null,
    val appointmentCount: Int = 12,
    val recordCount: Int = 5,
    val isLoading: Boolean = false
)

class ProfileViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        // In a real app, we'd load this from a repository or user preference
    }

    fun onImageSelected(uri: String?) {
        _uiState.update { it.copy(profileImageUri = uri) }
    }

    fun updateName(newName: String) {
        _uiState.update { it.copy(name = newName) }
    }
}
