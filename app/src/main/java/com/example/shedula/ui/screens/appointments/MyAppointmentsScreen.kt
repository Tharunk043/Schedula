package com.example.shedula.ui.screens.appointments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shedula.data.model.AppointmentStatus
import com.example.shedula.ui.components.*
import com.example.shedula.viewmodel.AppointmentsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAppointmentsScreen(
    vm: AppointmentsViewModel,   // 🔥 NO default viewModel() here
    onAppointmentClick: (String) -> Unit,
    onNavigate: (String) -> Unit,
    currentRoute: String = "my_appointments",
    initialTab: Int = 0,
    feedbackSuccess: Boolean = false
) {

    val appointments by vm.appointments.collectAsState()
    val upcomingCount = appointments.count {
        it.status == AppointmentStatus.UPCOMING
    }

    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackSuccess) {
        if (feedbackSuccess) {
            snackbarHostState.showSnackbar("Feedback submitted successfully 🎉")
        }
    }

    val tabs = listOf("Upcoming", "Past", "Cancelled")

    val filtered = when (selectedTab) {
        0 -> appointments.filter { it.status == AppointmentStatus.UPCOMING }
        1 -> appointments.filter { it.status == AppointmentStatus.PAST }
        2 -> appointments.filter { it.status == AppointmentStatus.CANCELLED }
        else -> emptyList()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "My Appointments",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { onNavigate("reminders") }) {
                        BadgedBox(
                            badge = {
                                if (upcomingCount > 0) {
                                    Badge {
                                        Text(upcomingCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Outlined.Notifications,
                                contentDescription = "Notifications"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedRoute = currentRoute,
                onItemSelected = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate("search_doctor") }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Book Appointment")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            ScrollableTabRow(
                selectedTabIndex = selectedTab
            ) {
                tabs.forEachIndexed { index, text ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(text) }
                    )
                }
            }

            if (filtered.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        icon = when (selectedTab) {
                            0 -> Icons.Outlined.CalendarToday
                            1 -> Icons.Outlined.CheckCircle
                            else -> Icons.Outlined.Cancel
                        },
                        title = when (selectedTab) {
                            0 -> "No Upcoming Appointments"
                            1 -> "No Past Appointments"
                            else -> "No Cancelled Appointments"
                        },
                        subtitle = "Tap the + button to book a new appointment",
                        actionText = if (selectedTab == 0) "Book Now" else null,
                        onAction = if (selectedTab == 0) {
                            { onNavigate("search_doctor") }
                        } else null
                    )
                }

            } else {

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { appointment ->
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
}