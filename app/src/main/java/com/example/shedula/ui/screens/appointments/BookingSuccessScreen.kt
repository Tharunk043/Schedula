package com.example.shedula.ui.screens.appointments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.shedula.data.model.ConsultingType
import com.example.shedula.data.model.PaymentMethod
import com.example.shedula.data.model.PaymentStatus
import com.example.shedula.ui.components.PrimaryButton
import com.example.shedula.ui.components.HospitalMap
import com.example.shedula.ui.components.addToCalendar
import com.example.shedula.ui.theme.Blue40

@Composable
fun BookingSuccessScreen(
    appointmentId: String,
    isReschedule: Boolean = false,
    onViewAppointments: () -> Unit
) {
    val appointments by AppointmentStore.appointments.collectAsState()
    val appointment = appointments.find { it.id == appointmentId } ?: return

    val isOnline = appointment.consultingType == ConsultingType.ONLINE

    // Payment info derived from model fields
    val paymentLabel = when (appointment.paymentMethod) {
        PaymentMethod.UPI   -> "UPI"
        PaymentMethod.CLINIC -> "Pay at Clinic"
        PaymentMethod.NOT_SET -> if (isReschedule) "Carried Over" else "Pending"
    }
    val paymentStatusLabel = when (appointment.paymentStatus) {
        PaymentStatus.PAID    -> "Paid ✓"
        PaymentStatus.PENDING -> "Pending"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Spacer(Modifier.height(48.dp))

        // ── Success icon ──────────────────────────────────────
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(
                    if (isReschedule) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.primaryContainer
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Check,
                contentDescription = "Success",
                modifier = Modifier.size(52.dp),
                tint = if (isReschedule) MaterialTheme.colorScheme.tertiary
                       else MaterialTheme.colorScheme.primary
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            if (isReschedule) "Reschedule Successful!" else "Booking Confirmed!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            if (isReschedule)
                "Your appointment has been rescheduled successfully."
            else
                "Your appointment is confirmed. Check your details below.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        // ── Appointment ID badge ──────────────────────────────
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Appointment ID", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(appointment.id,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text("CONFIRMED", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Summary card ──────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SuccessRow(icon = Icons.Outlined.Person,       label = "Doctor",   value = appointment.doctorName)
                SuccessRow(icon = Icons.Outlined.PersonPin,    label = "Patient",  value = appointment.patientName)
                SuccessRow(icon = Icons.Outlined.LocalHospital,label = "Hospital", value = appointment.hospital)
                SuccessRow(
                    icon = if (isOnline) Icons.Outlined.VideoCall else Icons.Outlined.CalendarToday,
                    label = "Date & Time",
                    value = "${appointment.date} at ${appointment.time}"
                )
                SuccessRow(
                    icon = if (isOnline) Icons.Outlined.VideoCall else Icons.Outlined.LocalHospital,
                    label = "Type",
                    value = if (isOnline) "Video Consultation" else "In-Clinic Visit"
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // ── Payment section ────────────────────────────
                SuccessRow(
                    icon = Icons.Outlined.Payments,
                    label = "Payment Method",
                    value = paymentLabel
                )
                SuccessRow(
                    icon = Icons.Outlined.CheckCircle,
                    label = "Payment Status",
                    value = paymentStatusLabel,
                    valueColor = when (appointment.paymentStatus) {
                        PaymentStatus.PAID -> androidx.compose.ui.graphics.Color(0xFF43A047)
                        PaymentStatus.PENDING -> MaterialTheme.colorScheme.error
                    }
                )
                SuccessRow(
                    icon = Icons.Outlined.Receipt,
                    label = "Amount",
                    value = "₹${appointment.fee}"
                )
            }
        }

        if (appointment.paymentMethod == PaymentMethod.CLINIC) {
            Spacer(Modifier.height(24.dp))
            Text(
                "Hospital Location", 
                style = MaterialTheme.typography.titleSmall, 
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Spacer(Modifier.height(12.dp))
            HospitalMap(hospitalName = appointment.hospital)
        }

        Spacer(Modifier.height(12.dp))

        // Online link notice
        if (isOnline) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Text("Video link will be sent to your phone 15 minutes before the appointment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(24.dp))

        PrimaryButton(text = "View My Appointments", onClick = onViewAppointments)

        Spacer(Modifier.height(12.dp))
        
        val context = LocalContext.current
        OutlinedButton(
            onClick = { addToCalendar(context, appointment) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Outlined.Event, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Add to Calendar", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = onViewAppointments) {
            Text("Back to Home", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SuccessRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
        }
    }
}
