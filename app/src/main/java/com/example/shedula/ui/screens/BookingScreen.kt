package com.example.shedula.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.data.model.ConsultingType
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*
import com.example.shedula.viewmodel.BookingStep
import com.example.shedula.viewmodel.BookingViewModel

private val quickDates = listOf("Today", "Tomorrow", "Wed, 25 Feb", "Thu, 26 Feb", "Fri, 27 Feb", "Sat, 28 Feb")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    doctorId: String,
    onBack: () -> Unit,
    onPatientDetails: (String) -> Unit,
    vm: BookingViewModel = viewModel()
) {
    LaunchedEffect(doctorId) { vm.loadDoctor(doctorId) }
    val uiState by vm.uiState.collectAsState()
    val doctor = uiState.doctor

    if (doctor == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    // Step progress labels
    val steps = listOf("Date & Type", "Time Slot", "Confirm")
    val stepIndex = when (uiState.step) {
        BookingStep.DATE -> 0
        BookingStep.TIME -> 1
        BookingStep.CONFIRM -> 2
    }

    if (uiState.isConfirmed) {
        // Success Screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Blue40, Teal40))),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Green90, RoundedCornerShape(50.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(60.dp), tint = Green40)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Booking Confirmed! 🎉", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Your appointment with ${doctor.name} is confirmed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            InfoRow(Icons.Outlined.CalendarToday, uiState.selectedDate, textStyle = MaterialTheme.typography.bodyMedium)
                            InfoRow(Icons.Outlined.AccessTime, uiState.selectedTime, textStyle = MaterialTheme.typography.bodyMedium)
                            InfoRow(Icons.Outlined.ConfirmationNumber, "Token #${uiState.generatedTokenNumber}", textStyle = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    PrimaryButton("Add Patient Details", onClick = { onPatientDetails("new") }, icon = Icons.Filled.PersonAdd)
                    Spacer(Modifier.height(12.dp))
                    SecondaryButton("Add to Calendar", onClick = {}, icon = Icons.Outlined.Event)
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Appointment") },
                navigationIcon = {
                    IconButton(onClick = { if (stepIndex == 0) onBack() else vm.onBack() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Step indicator
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.forEachIndexed { i, label ->
                    val isActive = i == stepIndex
                    val isDone = i < stepIndex
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(
                                    if (isActive || isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(2.dp)
                                )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            AnimatedContent(targetState = uiState.step, label = "booking_step",
                transitionSpec = { slideInHorizontally { it } togetherWith slideOutHorizontally { -it } }
            ) { step ->
                when (step) {
                    BookingStep.DATE -> DateStep(vm)
                    BookingStep.TIME -> TimeStep(vm)
                    BookingStep.CONFIRM -> ConfirmStep(vm, doctor.name, doctor.fee)
                }
            }
        }
    }
}

@Composable
private fun DateStep(vm: BookingViewModel) {
    val uiState by vm.uiState.collectAsState()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("Select Date")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickDates) { date ->
                FilterChip(
                    selected = uiState.selectedDate == date,
                    onClick = { vm.onDateSelect(date) },
                    label = { Text(date) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
        SectionHeader("Consulting Type")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ConsultingType.entries.forEach { type ->
                val selected = uiState.consultingType == type
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    onClick = { vm.onConsultingTypeSelect(type) }
                ) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(
                            if (type == ConsultingType.ONLINE) Icons.Outlined.VideoCameraFront else Icons.Outlined.LocalHospital,
                            null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(type.name.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton(
            text = "Next",
            onClick = vm::onNextFromDate,
            enabled = uiState.selectedDate.isNotEmpty(),
            icon = Icons.Filled.ArrowForward
        )
    }
}

@Composable
private fun TimeStep(vm: BookingViewModel) {
    val uiState by vm.uiState.collectAsState()
    val unavailableSlots = listOf("10:00 AM", "11:30 AM", "02:00 PM")

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("Select Time Slot")
        Text("Available slots for ${uiState.selectedDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(uiState.availableSlots) { slot ->
                TimeSlotChip(
                    time = slot,
                    isSelected = uiState.selectedTime == slot,
                    isAvailable = slot !in unavailableSlots,
                    onClick = { vm.onTimeSelect(slot) }
                )
            }
        }
        PrimaryButton(
            text = "Next",
            onClick = vm::onNextFromTime,
            enabled = uiState.selectedTime.isNotEmpty(),
            icon = Icons.Filled.ArrowForward
        )
    }
}

@Composable
private fun ConfirmStep(vm: BookingViewModel, doctorName: String, fee: Int) {
    val uiState by vm.uiState.collectAsState()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("Confirm Booking")
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoRow(Icons.Outlined.Person, "Doctor: $doctorName", textStyle = MaterialTheme.typography.bodyLarge)
                HorizontalDivider()
                InfoRow(Icons.Outlined.CalendarToday, uiState.selectedDate, textStyle = MaterialTheme.typography.bodyLarge)
                HorizontalDivider()
                InfoRow(Icons.Outlined.AccessTime, uiState.selectedTime, textStyle = MaterialTheme.typography.bodyLarge)
                HorizontalDivider()
                InfoRow(
                    if (uiState.consultingType == ConsultingType.ONLINE) Icons.Outlined.VideoCameraFront else Icons.Outlined.LocalHospital,
                    uiState.consultingType.name.lowercase().replaceFirstChar { it.uppercase() },
                    textStyle = MaterialTheme.typography.bodyLarge
                )
                HorizontalDivider()
                Row {
                    InfoRow(Icons.Outlined.CurrencyRupee, "Consultation Fee", textStyle = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.weight(1f))
                    Text("₹$fee", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton("Confirm & Pay ₹$fee", onClick = vm::onConfirmBooking, icon = Icons.Filled.Payment)
    }
}
