package com.example.shedula.ui.screens.appointments

import com.example.shedula.data.model.Appointment
import com.example.shedula.data.model.AppointmentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Global in-memory store for all appointments.
 * Each time slot (doctorId + date + time) holds MAX 1 appointment.
 * When that appointment is cancelled the slot opens back up for others.
 */
object AppointmentStore {

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments.asStateFlow()

    fun setInitial(list: List<Appointment>) { _appointments.value = list }
    fun add(appointment: Appointment) { _appointments.value = _appointments.value + appointment }
    fun update(updated: Appointment) {
        _appointments.value = _appointments.value.map { if (it.id == updated.id) updated else it }
    }

    /**
     * Returns true if the slot is already taken by an UPCOMING appointment.
     * A CANCELLED appointment means the slot is FREE again.
     */
    fun isSlotTaken(doctorId: String, date: String, time: String): Boolean =
        _appointments.value.any {
            it.doctorId == doctorId &&
            it.date == date &&
            it.time == time &&
            it.status == AppointmentStatus.UPCOMING
        }

    /**
     * Returns all time-strings that are taken for a given doctor+date.
     * BookingScreen collects appointments as StateFlow so this stays reactive.
     */
    fun takenSlotsFor(doctorId: String, date: String): List<String> =
        _appointments.value
            .filter { it.doctorId == doctorId && it.date == date && it.status == AppointmentStatus.UPCOMING }
            .map { it.time }

    /** How many of the 12 fixed slots are still free for a given doctor+date. */
    fun availableSlotsCountFor(doctorId: String, date: String): Int =
        12 - takenSlotsFor(doctorId, date).size

    /** Token number = slot index (1-based) among the 12 fixed slots. */
    fun slotIndexForTime(time: String): Int {
        val allSlots = listOf(
            "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM",  // Morning
            "01:00 PM", "02:00 PM", "03:00 PM", "03:30 PM",  // Afternoon
            "05:00 PM", "05:30 PM", "06:00 PM", "06:30 PM"   // Evening
        )
        return (allSlots.indexOf(time) + 1).coerceAtLeast(1)
    }

    /**
     * Cancels an appointment — slot immediately becomes available for others.
     * Since 1 slot = 1 patient, no cascade reorder needed.
     */
    fun cancelAndReorderTokens(cancelledId: String) {
        _appointments.value = _appointments.value.map { appt ->
            if (appt.id == cancelledId) {
                val shouldRefund = appt.paymentStatus == com.example.shedula.data.model.PaymentStatus.PAID && 
                                 appt.paymentMethod != com.example.shedula.data.model.PaymentMethod.CLINIC
                
                appt.copy(
                    status = AppointmentStatus.CANCELLED,
                    refundStatus = if (shouldRefund) com.example.shedula.data.model.RefundStatus.PROCESSING 
                                   else com.example.shedula.data.model.RefundStatus.NOT_APPLICABLE,
                    refundId = if (shouldRefund) "REF-${System.currentTimeMillis()}" else null
                )
            } else appt
        }
    }
}