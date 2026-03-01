package com.example.shedula.ui.screens.appointments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shedula.data.model.AppointmentStatus
import com.example.shedula.data.model.ConsultingType
import com.example.shedula.navigation.Screen
import com.example.shedula.ui.screens.appointments.AppointmentStore
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentDetailsScreen(
    appointmentId: String,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onReschedule: (String) -> Unit,
    onFeedback: (String, Int) -> Unit,
    onChat: (String) -> Unit,
    onReEngage: (String) -> Unit,
    onNavigate: (String) -> Unit
) {

    var showCancelledScreen by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(3) }
    val appointments by AppointmentStore.appointments.collectAsState()
    val appointment = appointments.find { it.id == appointmentId } ?: return

    var showCancelDialog by remember { mutableStateOf(false) }

    // 🔥 Confirm Cancel Dialog
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            icon = {
                Icon(
                    Icons.Outlined.Cancel,
                    null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Cancel Appointment?") },
            text = { Text("Are you sure you want to cancel this appointment?") },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelDialog = false
                        showCancelledScreen = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Yes, Cancel")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCancelDialog = false }
                ) {
                    Text("Keep")
                }
            }
        )
    }
    if (showCancelledScreen) {
        LaunchedEffect(showCancelledScreen) {

            onCancel() // update status once

            countdown = 3
            kotlinx.coroutines.delay(1000)
            countdown = 2
            kotlinx.coroutines.delay(1000)
            countdown = 1
            kotlinx.coroutines.delay(1000)

            onBack() // navigate after exactly 3 seconds
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Appointment Details", fontWeight = FontWeight.SemiBold, color = Grey10) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Grey10)
                    }
                },
                actions = {
                    IconButton(onClick = { onChat(appointment.doctorId) }) {
                        Icon(Icons.Outlined.Chat, "Chat", tint = Blue40)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        if (showCancelledScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(90.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Appointment Cancelled",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Returning in $countdown...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            return@Scaffold
        }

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
                    val doctor = com.example.shedula.data.repository.MockRepository.getDoctorById(appointment.doctorId)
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
                            color = Grey20
                        )
                        Text(
                            doctor?.hospital ?: appointment.hospital,
                            style = MaterialTheme.typography.bodySmall,
                            color = Grey40
                        )
                    }
                }
            }

            // 📅 Scheduled Appointment Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Scheduled Appointment", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Blue40)
                
                DetailItem(label = "Date & Hour", value = "${appointment.date} / ${appointment.time}")
                DetailItem(label = "Location", value = appointment.hospital)
                DetailItem(label = "Fees", value = "₹${appointment.fee}")
                DetailItem(label = "Token No.", value = "#${appointment.tokenNumber}")
            }

            HorizontalDivider(color = Grey95)

            // 👤 Patient Details Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Patient Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Blue40)
                
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        DetailItem(label = "Name", value = appointment.patientName)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        DetailItem(label = "Age", value = "27") // Static for now as requested
                    }
                }
                
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        DetailItem(label = "Sex", value = "Male") // Static for now
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        DetailItem(label = "Weight", value = "70 KG") // Static for now
                    }
                }
                
                DetailItem(label = "Complaint", value = "Fever") // Static for now
            }

            Spacer(Modifier.weight(1f))

            // 🎯 Action Buttons
            if (appointment.status == AppointmentStatus.UPCOMING) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { onNavigate(Screen.AppointmentCancellation.createRoute(appointment.id)) },
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Grey95, contentColor = Grey10)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }
                    
                    Button(
                        onClick = { onReschedule(appointment.doctorId) },
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue95, contentColor = Blue40)
                    ) {
                        Text("Reschedule", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                "* Reduce your waiting time and visiting time by paying the consulting fee upfront.",
                style = MaterialTheme.typography.bodySmall,
                color = Grey40,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // ⭐ Feedback Action for Past Appointments
            if (appointment.status == AppointmentStatus.PAST && appointment.rating == null) {
                Button(
                    onClick = { onFeedback(appointment.id, 0) }, // 0 is dummy, will navigate
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue40, contentColor = Color.White)
                ) {
                    Icon(Icons.Default.Star, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Rate Consultation", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(32.dp))
            } else if (appointment.status == AppointmentStatus.PAST && appointment.rating != null) {
                // Show already rated status
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Blue95)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Star, null, tint = Color(0xFFFFC107))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "You rated this consultation ${appointment.rating}/5",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Blue40
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Grey40, fontWeight = FontWeight.Medium)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = Grey10, fontWeight = FontWeight.Medium)
    }
}
@Composable
fun ModernFeedbackSection(
    doctorName: String,
    consultingTime: String,
    onSubmit: (Int, Int, Int) -> Unit
) {
    var consultRating by remember { mutableStateOf(0) }
    var hospitalRating by remember { mutableStateOf(0) }
    var waitingRating by remember { mutableStateOf(0) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Text(
                "Rate Your Experience",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                "$doctorName • $consultingTime",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ModernRatingRow(
                title = "Doctor Consultation",
                rating = consultRating,
                onRatingChange = { consultRating = it }
            )

            ModernRatingRow(
                title = "Hospital / Clinic",
                rating = hospitalRating,
                onRatingChange = { hospitalRating = it }
            )

            ModernRatingRow(
                title = "Waiting Time",
                rating = waitingRating,
                onRatingChange = { waitingRating = it }
            )

            Button(
                onClick = { onSubmit(consultRating, hospitalRating, waitingRating) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                enabled = consultRating > 0
            ) {
                Text("Submit Feedback")
            }
        }
    }
}
@Composable
fun ModernRatingRow(
    title: String,
    rating: Int,
    onRatingChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            for (i in 1..5) {
                IconButton(
                    onClick = { onRatingChange(i) }
                ) {
                    Icon(
                        imageVector = if (i <= rating)
                            Icons.Filled.Star
                        else
                            Icons.Outlined.StarBorder,
                        contentDescription = null,
                        tint = if (i <= rating)
                            Color(0xFFFFC107) // Amber
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
@Composable
fun ModernPastAppointmentCard(
    doctorName: String,
    specialization: String,
    date: String,
    time: String,
    hospital: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                AvatarCircle(
                    initials = doctorName.take(2),
                    size = 50,
                    fontSize = 18
                )

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        doctorName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        specialization,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AssistChip(
                    onClick = {},
                    label = { Text("Completed") }
                )
            }

            // 🔥 Modern Horizontal Info Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                InfoPill(Icons.Outlined.CalendarToday, date)
                InfoPill(Icons.Outlined.AccessTime, time)
                InfoPill(Icons.Outlined.LocalHospital, hospital)
            }

            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("View Details")
            }
        }
    }
}
@Composable
fun InfoPill(icon: ImageVector, text: String) {

    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}