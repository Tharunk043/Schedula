package com.example.shedula.ui.screens.engagement

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.data.model.AppointmentStatus
import com.example.shedula.ui.components.AppointmentCard
import com.example.shedula.ui.components.BottomNavBar
import com.example.shedula.ui.components.EmptyStateView
import com.example.shedula.viewmodel.AppointmentsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    onNavigate: (String) -> Unit,
    onAppointmentClick: (String) -> Unit,
    currentRoute: String = "reminders",
    vm: AppointmentsViewModel = viewModel()
) {

    val appointments by vm.appointments.collectAsState()

    val upcomingAppointments = appointments
        .filter { it.status == AppointmentStatus.UPCOMING }
        .sortedBy { it.date }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Upcoming Reminders",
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

        if (upcomingAppointments.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    icon = Icons.Outlined.Notifications,
                    title = "No Upcoming Appointments",
                    subtitle = "Your booked appointments will appear here"
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        "Next Visits",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(upcomingAppointments) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onClick = { onAppointmentClick(appointment.id) }
                    )
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}