package com.example.shedula.ui.screens.reviews

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shedula.data.model.ConsultingType
import com.example.shedula.data.model.PaymentMethod
import com.example.shedula.data.model.PaymentStatus
import com.example.shedula.data.repository.MockRepository
import com.example.shedula.ui.components.*
import com.example.shedula.ui.screens.appointments.AppointmentStore

/**
 * ReviewDetailsScreen — shows a full appointment summary and navigates to
 * the dedicated PaymentScreen when the user taps "Proceed to Pay".
 * No more popup dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewDetailsScreen(
    appointmentId: String,
    onBack: () -> Unit,
    onPaymentSuccess: (String) -> Unit,
    onNavigateToPayment: (String) -> Unit = { onPaymentSuccess(it) }
) {
    val appointments by AppointmentStore.appointments.collectAsState()
    val appointment = appointments.find { it.id == appointmentId } ?: return
    val doctor = MockRepository.getDoctorById(appointment.doctorId)
    val isOnline = appointment.consultingType == ConsultingType.ONLINE

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Appointment Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Button(
                        onClick = { onNavigateToPayment(appointmentId) },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Outlined.Lock, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Proceed to Pay ₹${appointment.fee}", fontWeight = FontWeight.Bold)
                    }

                    // "Pay at Clinic" only for in-clinic
                    if (!isOnline) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                            val updated = appointment.copy(
                                paymentMethod = PaymentMethod.CLINIC,
                                paymentStatus = PaymentStatus.PENDING
                            )
                            AppointmentStore.update(updated)
                            onPaymentSuccess(appointmentId)
                        },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.LocalHospital, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pay at Clinic", fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ── Doctor Card ───────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    AvatarImage(
                        imageResId = doctor?.imageResId,
                        initials = appointment.doctorInitials,
                        size = 56,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(appointment.doctorName, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold)
                        Text(appointment.doctorSpecialization, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(appointment.hospital, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    // Consult type badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isOnline) Icons.Outlined.VideoCall else Icons.Outlined.LocalHospital,
                                null, tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(if (isOnline) "Online" else "Clinic",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ── Patient Details ───────────────────────────────────
            SummarySection(title = "Patient Details") {
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem("Name", appointment.patientName, Modifier.weight(1f))
                    DetailItem("Age", appointment.patientAge ?: "N/A", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem("Sex", appointment.patientGender ?: "N/A", Modifier.weight(1f))
                    DetailItem("Weight", if (appointment.patientWeight.isNullOrEmpty()) "N/A" else "${appointment.patientWeight} kg", Modifier.weight(1f))
                }
                DetailItem("Complaint", appointment.complaint ?: "N/A")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // ── Appointment Details ───────────────────────────────
            SummarySection(title = "Appointment Details") {
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem("Date", appointment.date, Modifier.weight(1f))
                    DetailItem("Time", appointment.time, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem("Type", if (isOnline) "Video Call" else "In-Clinic", Modifier.weight(1f))
                    DetailItem("Fee", "₹${appointment.fee}", Modifier.weight(1f))
                }
                if (isOnline) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ) {
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.VideoCall, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("Video link will be sent to your registered mobile number 15 minutes before the appointment.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // ── Fee Summary ───────────────────────────────────────
            SummarySection(title = "Fee Summary") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Consultation Fee", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹${appointment.fee}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Platform Charge", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹0", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("₹${appointment.fee}", style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SummarySection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        content()
    }
}

@Composable
private fun DetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold)
    }
}
