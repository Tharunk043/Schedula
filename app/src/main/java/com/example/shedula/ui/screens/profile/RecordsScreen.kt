package com.example.shedula.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.data.model.Appointment
import com.example.shedula.data.model.AppointmentStatus
import com.example.shedula.ui.components.BottomNavBar
import com.example.shedula.viewmodel.AppointmentsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    onNavigate: (String) -> Unit,
    currentRoute: String = "records",
    vm: AppointmentsViewModel = viewModel()
) {

    val appointments by vm.appointments.collectAsState()

    val history = appointments
        .filter {
            it.status == AppointmentStatus.PAST ||
                    it.status == AppointmentStatus.UPCOMING||
                    it.status == AppointmentStatus.CANCELLED ||
                    it.status == AppointmentStatus.RESCHEDULED ||
                    it.status == AppointmentStatus.DOCTOR_CANCELLED
        }
        .sortedByDescending { it.date }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Appointment Records",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedRoute = currentRoute,
                onItemSelected = onNavigate
            )
        }
    ) { padding ->

        if (history.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No appointment history yet",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                itemsIndexed(history) { index, appointment ->

                    val showMonthHeader =
                        index == 0 ||
                                history[index - 1].date.take(7) != appointment.date.take(7)

                    if (showMonthHeader) {
                        MonthHeader(appointment.date)
                    }

                    TimelineHistoryCard(appointment)
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun MonthHeader(date: String) {
    Text(
        text = date.take(7), // YYYY-MM
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun TimelineHistoryCard(appointment: Appointment) {

    val (color, icon, label) = when (appointment.status) {

        AppointmentStatus.PAST ->
            Triple(Color(0xFF4CAF50), Icons.Default.CheckCircle, "Consulted")

        AppointmentStatus.CANCELLED ->
            Triple(Color(0xFFF44336), Icons.Default.Cancel, "Cancelled")

        AppointmentStatus.RESCHEDULED ->
            Triple(Color(0xFFFF9800), Icons.Default.Refresh, "Rescheduled")

        AppointmentStatus.DOCTOR_CANCELLED ->
            Triple(Color(0xFF9C27B0), Icons.Default.Block, "Doctor Cancelled")

        else ->
            Triple(Color(0xFFFF9800), Icons.Default.Info, "Booked")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {

        // Timeline Column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, CircleShape)
            )

            Spacer(
                Modifier
                    .width(2.dp)
                    .height(70.dp)
                    .background(color.copy(alpha = 0.3f))
            )
        }

        Spacer(Modifier.width(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {

            Column(Modifier.padding(18.dp)) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(color.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = color)
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {

                        Text(
                            appointment.doctorName,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "${appointment.date} • ${appointment.time}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AssistChip(
                        onClick = {},
                        label = { Text(label) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = color.copy(alpha = 0.12f),
                            labelColor = color
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    appointment.hospital,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    "Token #${appointment.tokenNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}