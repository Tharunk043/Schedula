package com.example.shedula.ui.screens.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*

@Composable
fun BookingSuccessScreen(
    appointmentId: String,
    isReschedule: Boolean = false,
    onViewAppointments: () -> Unit
) {
    val appointments by AppointmentStore.appointments.collectAsState()
    val appointment = appointments.find { it.id == appointmentId } ?: return

    val successTitle = if (isReschedule) "Reschedule Successful!" else "Booking Successful!"
    val successMessage = if (isReschedule) 
        "Your appointment has been successfully rescheduled. Everything is set."
        else "Your appointment has been successfully booked. You will receive a notification shortly."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 🎉 Success Icon
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Blue40.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Check,
                contentDescription = "Success",
                modifier = Modifier.size(50.dp),
                tint = Blue40
            )
        }

        Spacer(Modifier.height(32.dp))

        Text(
            successTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Grey10
        )

        Spacer(Modifier.height(12.dp))

        Text(
            successMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = Grey40,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(48.dp))

        // 📋 Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Grey95)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SuccessDetailItem("Doctor", appointment.doctorName)
                SuccessDetailItem("Patient", appointment.patientName)
                SuccessDetailItem("Hospital", appointment.hospital)
                SuccessDetailItem("Date & Time", "${appointment.date} at ${appointment.time}")
                SuccessDetailItem("Token No.", "#${appointment.tokenNumber}")
            }
        }

        Spacer(Modifier.height(48.dp))

        PrimaryButton(
            text = "View Appointments",
            onClick = onViewAppointments
        )

        Spacer(Modifier.height(16.dp))
        
        TextButton(onClick = onViewAppointments) {
            Text("Back to Home", color = Grey40)
        }
    }
}

@Composable
private fun SuccessDetailItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Grey40)
        Text(value, style = MaterialTheme.typography.bodySmall, color = Grey10, fontWeight = FontWeight.SemiBold)
    }
}
