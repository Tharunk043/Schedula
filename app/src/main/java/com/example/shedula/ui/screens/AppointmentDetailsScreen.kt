package com.example.shedula.ui.screens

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
import com.example.shedula.ui.screens.AppointmentStore
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentDetailsScreen(
    appointmentId: String,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onReschedule: (String) -> Unit,
    onFeedback: (String) -> Unit,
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
                title = { Text("Appointment Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // 🎨 Beautiful Gradient Header (same as before)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = if (appointment.status == AppointmentStatus.CANCELLED) {
                            Brush.horizontalGradient(
                                listOf(Color(0xFFB71C1C), Color(0xFFD32F2F))
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(Blue40, Teal40)
                            )
                        }
                    )
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarCircle(
                        appointment.doctorInitials,
                        size = 60,
                        fontSize = 20,
                        backgroundColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                        textColor = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            appointment.doctorName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            appointment.doctorSpecialization,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // 🟢 Token + Queue (only upcoming)
            if (appointment.status == AppointmentStatus.UPCOMING) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Token Number")
                            Text(
                                "#${appointment.tokenNumber}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        VerticalDivider(modifier = Modifier.height(50.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Queue Position")
                            Text(
                                "${appointment.queuePosition}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // 🔴 Cancelled Banner
            if (appointment.status == AppointmentStatus.CANCELLED) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    )
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Cancel,
                            null,
                            tint = Color(0xFFB71C1C)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "This appointment has been cancelled.",
                            color = Color(0xFFB71C1C),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 📋 Details Card (same as before)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoRow(Icons.Outlined.CalendarToday, appointment.date)
                    HorizontalDivider()
                    InfoRow(Icons.Outlined.AccessTime, appointment.time)
                    HorizontalDivider()
                    InfoRow(Icons.Outlined.LocalHospital, appointment.hospital)
                    HorizontalDivider()
                    InfoRow(
                        if (appointment.consultingType == ConsultingType.ONLINE)
                            Icons.Outlined.VideoCameraFront
                        else Icons.Outlined.Chair,
                        appointment.consultingType.name
                    )
                }
            }
            if (appointment.status == AppointmentStatus.PAST) {
                ModernFeedbackSection(
                    doctorName = appointment.doctorName,
                    consultingTime = "${appointment.date}, ${appointment.time}",
                    onSubmit = { consult, hospital, waiting ->
                        onNavigate("my_appointments?feedbackSuccess=true")
                    }
                )
            }
            // 🎯 Action Buttons
            if (appointment.status == AppointmentStatus.UPCOMING) {

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    PrimaryButton(
                        text = "Reschedule",
                        onClick = { onReschedule(appointment.doctorId) },
                        icon = Icons.Filled.Schedule
                    )

                    SecondaryButton(
                        text = "Chat with Doctor",
                        onClick = { onChat(appointment.doctorId) },
                        icon = Icons.Outlined.Chat
                    )

                    OutlinedButton(
                        onClick = { showCancelDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Outlined.Cancel, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Cancel Appointment")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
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