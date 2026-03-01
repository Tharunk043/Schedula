package com.example.shedula.ui.screens.appointments


import com.example.shedula.data.model.Appointment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AppointmentStore {

    private val _appointments =
        MutableStateFlow<List<Appointment>>(emptyList())

    val appointments: StateFlow<List<Appointment>> =
        _appointments.asStateFlow()

    fun setInitial(list: List<Appointment>) {
        _appointments.value = list
    }

    fun add(appointment: Appointment) {
        _appointments.value = _appointments.value + appointment
    }

    fun update(updated: Appointment) {
        _appointments.value =
            _appointments.value.map {
                if (it.id == updated.id) updated else it
            }
    }
}