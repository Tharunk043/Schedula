package com.example.shedula.ui.screens.reviews

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shedula.data.repository.MockRepository
import com.example.shedula.ui.components.*
import com.example.shedula.ui.screens.appointments.AppointmentStore
import com.example.shedula.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewDetailsScreen(
    appointmentId: String,
    onBack: () -> Unit,
    onPaymentSuccess: (String) -> Unit
) {
    val appointments by AppointmentStore.appointments.collectAsState()
    val appointment = appointments.find { it.id == appointmentId } ?: return
    var showPaymentDialog by remember { mutableStateOf(false) }

    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            icon = { Icon(Icons.Filled.Payment, null, tint = Blue40) },
            title = { Text("Payment Method", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select how you'd like to pay:", style = MaterialTheme.typography.bodyMedium)
                    listOf("UPI (GPay, PhonePe)", "Credit / Debit Card", "Net Banking", "Pay at Clinic").forEach { method ->
                        Card(
                            onClick = { 
                                showPaymentDialog = false
                                onPaymentSuccess(appointmentId) 
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Grey95),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(method, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showPaymentDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Review Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // 👨‍⚕️ Doctor Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Grey95)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val doctor = MockRepository.getDoctorById(appointment.doctorId)
                    AvatarImage(
                        imageResId = doctor?.imageResId,
                        initials = appointment.doctorInitials,
                        size = 56,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            appointment.doctorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Grey10
                        )
                        Text(
                            appointment.doctorSpecialization,
                            style = MaterialTheme.typography.bodySmall,
                            color = Grey40
                        )
                        Text(
                            appointment.hospital,
                            style = MaterialTheme.typography.bodySmall,
                            color = Grey40
                        )
                    }
                }
            }

            // 👤 Patient Details Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Patient Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Blue40)
                
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem(label = "Name", value = appointment.patientName, modifier = Modifier.weight(1f))
                    DetailItem(label = "Age", value = appointment.patientAge ?: "N/A", modifier = Modifier.weight(1f))
                }
                
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem(label = "Sex", value = appointment.patientGender ?: "N/A", modifier = Modifier.weight(1f))
                    DetailItem(label = "Weight", value = if (appointment.patientWeight.isNullOrEmpty()) "N/A" else "${appointment.patientWeight} KG", modifier = Modifier.weight(1f))
                }
                
                DetailItem(label = "Complaint", value = appointment.complaint ?: "N/A")
            }

            HorizontalDivider(color = Grey95)

            // 📅 Appointment Details Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Appointment Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Blue40)
                
                DetailItem(label = "Date & Hour", value = "${appointment.date} / ${appointment.time}")
                DetailItem(label = "Fees", value = "₹${appointment.fee}")
                DetailItem(label = "Token No.", value = "#${appointment.tokenNumber}")
            }

            Spacer(Modifier.weight(1f))

            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "* Reduce your waiting time and visiting time by paying the consulting fee upfront.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Blue40,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                
                PrimaryButton(
                    text = "Make Payment",
                    onClick = { showPaymentDialog = true }
                )
            }
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Grey40, fontWeight = FontWeight.Medium)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = Grey10, fontWeight = FontWeight.SemiBold)
    }
}
