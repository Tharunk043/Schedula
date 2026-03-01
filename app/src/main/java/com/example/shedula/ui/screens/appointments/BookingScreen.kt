package com.example.shedula.ui.screens.appointments

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.data.model.ConsultingType
import com.example.shedula.data.model.Doctor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.sp
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*
import com.example.shedula.viewmodel.BookingStep
import com.example.shedula.viewmodel.BookingViewModel
// Trigger lint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    doctorId: String,
    onBack: () -> Unit,
    onViewAppointments: () -> Unit,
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


    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { 
                    val titleText = when {
                        uiState.rescheduleId != null -> "Reschedule Appointment"
                        uiState.step == BookingStep.CONFIRM -> "Review Details"
                        else -> "Book Appointment"
                    }
                    Text(titleText, fontWeight = FontWeight.SemiBold, color = Grey10) 
                },
                navigationIcon = {
                    IconButton(onClick = { if (uiState.step == BookingStep.DATE) onBack() else vm.onBack() }) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Grey10)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 16.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    PrimaryButton(
                        text = if (uiState.step == BookingStep.CONFIRM) "Review Details" else "Continue",
                        onClick = {
                            when (uiState.step) {
                                BookingStep.DATE -> vm.onNextFromDate()
                                BookingStep.TIME -> vm.onNextFromTime()
                                BookingStep.CONFIRM -> {
                                    vm.onConfirmBooking()
                                    val appointmentId = vm.uiState.value.createdAppointmentId
                                    if (appointmentId != null) {
                                        if (uiState.rescheduleId != null) {
                                            // 🔄 If rescheduling, skip patient details and go to review
                                            onPatientDetails("reschedule") 
                                        } else {
                                            onPatientDetails("new")
                                        }
                                    }
                                }
                            }
                        },
                        enabled = when (uiState.step) {
                            BookingStep.DATE -> uiState.selectedDate.isNotEmpty()
                            BookingStep.TIME -> uiState.selectedTime.isNotEmpty()
                            BookingStep.CONFIRM -> true
                        }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            
            // Doctor Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Grey90),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarImage(
                            imageResId = doctor.imageResId,
                            initials = doctor.imageInitials,
                            size = 56,
                            fontSize = 20
                        )
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(doctor.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Grey10)
                            Text(doctor.specialization, style = MaterialTheme.typography.bodySmall, color = Grey20)
                            Text("${doctor.hospital}, ${doctor.location}", style = MaterialTheme.typography.bodySmall, color = Grey20)
                        }
                    }
                }
            }

            // Step Content
            item {
                AnimatedContent(
                    targetState = uiState.step, 
                    label = "booking_step"
                ) { step ->
                    when (step) {
                        BookingStep.DATE -> FigmaDateStep(vm)
                        BookingStep.TIME -> FigmaTimeStep(vm)
                        BookingStep.CONFIRM -> FigmaConfirmStep(vm, doctor)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FigmaDateStep(vm: BookingViewModel) {
    val uiState by vm.uiState.collectAsState()
    val days = listOf("Today", "Tomorrow", "Next Available Day", "Next Available Week")
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    vm.onCustomDateSelect(datePickerState.selectedDateMillis)
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Choose Day", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Grey10)
        
        days.forEach { day ->
            val isSelected = uiState.selectedDate == day
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { vm.onDateSelect(day) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(day, style = MaterialTheme.typography.bodyMedium, color = Grey10, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                if (isSelected) {
                    Icon(Icons.Outlined.CheckCircle, "Selected", tint = Blue40)
                }
            }
            HorizontalDivider(color = Grey95)
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Choose Date", style = MaterialTheme.typography.bodyMedium, color = Grey10, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Filled.DateRange, "Calendar", tint = Blue40)
        }
        
        if (uiState.selectedDate.isNotEmpty() && !days.contains(uiState.selectedDate)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(uiState.selectedDate, style = MaterialTheme.typography.bodySmall, color = Blue40, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Outlined.CheckCircle, "Selected", tint = Blue40)
            }
            HorizontalDivider(color = Grey95)
        }
    }
}

@Composable
private fun FigmaTimeStep(vm: BookingViewModel) {
    val uiState by vm.uiState.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text("Selected Date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Grey10)
        Text(uiState.selectedDate, style = MaterialTheme.typography.bodyMedium, color = Grey20)
        
        Spacer(Modifier.height(8.dp))
        Text("Choose Time", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Grey10)

        // Morning
        Text("Morning", style = MaterialTheme.typography.bodyMedium, color = Blue40, fontWeight = FontWeight.SemiBold)
        FlowRowPills(
            items = listOf("09:00 AM", "09:30 AM", "10:30 AM", "11:00 AM"),
            selectedItem = uiState.selectedTime,
            onItemSelected = { vm.onTimeSelect(it) }
        )

        // Evening
        Text("Evening", style = MaterialTheme.typography.bodyMedium, color = Blue40, fontWeight = FontWeight.SemiBold)
        FlowRowPills(
            items = listOf("02:00 PM", "05:00 PM", "06:00 PM"),
            selectedItem = uiState.selectedTime,
            onItemSelected = { vm.onTimeSelect(it) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowPills(items: List<String>, selectedItem: String, onItemSelected: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items.forEach { item ->
            val isSelected = selectedItem == item
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.dp,
                        if (isSelected) Blue40 else Grey90,
                        RoundedCornerShape(20.dp)
                    )
                    .background(if (isSelected) Blue40 else Color.White)
                    .clickable { onItemSelected(item) }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    item,
                    color = if (isSelected) Color.White else Grey20,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun FigmaConfirmStep(vm: BookingViewModel, doctor: Doctor) {
    val uiState by vm.uiState.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Appointment Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Blue40)
        
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Grey90),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Date & Hour", style = MaterialTheme.typography.bodyMedium, color = Grey20)
                    Text("${uiState.selectedDate} / ${uiState.selectedTime}", style = MaterialTheme.typography.bodyMedium, color = Grey10, fontWeight = FontWeight.Medium)
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Fees", style = MaterialTheme.typography.bodyMedium, color = Grey20)
                    Text("₹${doctor.fee}", style = MaterialTheme.typography.bodyMedium, color = Grey10, fontWeight = FontWeight.Medium)
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Token No.", style = MaterialTheme.typography.bodyMedium, color = Grey20)
                    Text("#14", style = MaterialTheme.typography.bodyMedium, color = Grey10, fontWeight = FontWeight.Medium)
                }
            }
        }
        
        Text(
            "* Reduce your waiting time and visiting time by paying the consulting fee upfront.",
            style = MaterialTheme.typography.bodySmall,
            color = Blue40
        )
    }
}
