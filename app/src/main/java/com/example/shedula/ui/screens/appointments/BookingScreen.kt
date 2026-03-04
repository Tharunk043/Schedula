package com.example.shedula.ui.screens.appointments

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.data.model.ConsultingType
import com.example.shedula.data.model.Doctor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*
import com.example.shedula.viewmodel.BookingStep
import com.example.shedula.viewmodel.BookingViewModel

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

    val stepIndex = when (uiState.step) {
        BookingStep.CONSULTING_TYPE -> 0
        BookingStep.DATE -> 1
        BookingStep.TIME -> 2
        BookingStep.CONFIRM -> 3
    }

    val buttonText = when (uiState.step) {
        BookingStep.CONSULTING_TYPE -> "Continue"
        BookingStep.DATE -> "Continue"
        BookingStep.TIME -> "Continue"
        BookingStep.CONFIRM -> "Proceed to Fill Details"
    }

    val buttonEnabled = when (uiState.step) {
        BookingStep.CONSULTING_TYPE -> true
        BookingStep.DATE -> uiState.selectedDate.isNotEmpty()
        BookingStep.TIME -> uiState.selectedTime.isNotEmpty()
        BookingStep.CONFIRM -> true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    val titleText = when {
                        uiState.rescheduleId != null -> "Reschedule Appointment"
                        uiState.step == BookingStep.CONFIRM -> "Confirm Appointment"
                        else -> "Book Appointment"
                    }
                    Text(titleText, fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = { if (uiState.step == BookingStep.CONSULTING_TYPE) onBack() else vm.onBack() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    PrimaryButton(
                        text = buttonText,
                        onClick = {
                            when (uiState.step) {
                                BookingStep.CONSULTING_TYPE -> vm.onConsultingTypeNext()
                                BookingStep.DATE -> vm.onNextFromDate()
                                BookingStep.TIME -> vm.onNextFromTime()
                                BookingStep.CONFIRM -> {
                                    vm.onConfirmBooking()
                                    val appointmentId = vm.uiState.value.createdAppointmentId
                                    if (appointmentId != null) {
                                        if (uiState.rescheduleId != null) {
                                            onPatientDetails("reschedule")
                                        } else {
                                            onPatientDetails("new")
                                        }
                                    }
                                }
                            }
                        },
                        enabled = buttonEnabled
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Progress Stepper ──────────────────────────────────
            item {
                BookingProgressStepper(currentStep = stepIndex)
            }

            // ── Doctor Summary Card ───────────────────────────────
            item {
                DoctorSummaryCard(doctor = doctor, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            }

            // ── Step Content ───────────────────────────────────────
            item {
                AnimatedContent(
                    targetState = uiState.step,
                    transitionSpec = {
                        slideInHorizontally { it } + fadeIn() togetherWith
                        slideOutHorizontally { -it } + fadeOut()
                    },
                    label = "booking_step"
                ) { step ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        when (step) {
                            BookingStep.CONSULTING_TYPE -> ConsultingTypeStep(vm)
                            BookingStep.DATE -> FigmaDateStep(vm)
                            BookingStep.TIME -> FigmaTimeStep(vm)
                            BookingStep.CONFIRM -> FigmaConfirmStep(vm, doctor)
                        }
                    }
                }
            }
        }
    }
}

// ── Progress Stepper ──────────────────────────────────────────────────────────

@Composable
fun BookingProgressStepper(currentStep: Int) {
    val steps = listOf("Type", "Date", "Time", "Confirm")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            val isDone = index < currentStep
            val isActive = index == currentStep

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isDone -> MaterialTheme.colorScheme.primary
                                isActive -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    color = if (isActive || isDone) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .height(2.dp)
                        .padding(bottom = 16.dp)
                        .background(
                            if (index < currentStep) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

// ── Doctor Summary Card ───────────────────────────────────────────────────────

@Composable
fun DoctorSummaryCard(doctor: Doctor, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarImage(
                imageResId = doctor.imageResId,
                initials = doctor.imageInitials,
                size = 52,
                fontSize = 18
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(doctor.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(doctor.specialization, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                    Text("${doctor.hospital}, ${doctor.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    "₹${doctor.fee}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ── Step 1: Consulting Type ───────────────────────────────────────────────────

@Composable
fun ConsultingTypeStep(vm: BookingViewModel) {
    val uiState by vm.uiState.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(top = 8.dp)) {
        Column {
            Text(
                "How would you like to consult?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Choose your preferred consultation mode",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        ConsultingTypeCard(
            icon = Icons.Outlined.LocalHospital,
            title = "In-Clinic Visit",
            subtitle = "Visit the doctor at their clinic. Best for physical examination.",
            badges = listOf("Physical exam", "Lab tests"),
            isSelected = uiState.consultingType == ConsultingType.CLINIC,
            onClick = { vm.onConsultingTypeSelect(ConsultingType.CLINIC) }
        )

        ConsultingTypeCard(
            icon = Icons.Outlined.VideoCall,
            title = "Video Consultation",
            subtitle = "Consult from home via video call. Quick and convenient.",
            badges = listOf("From home", "Save time"),
            isSelected = uiState.consultingType == ConsultingType.ONLINE,
            onClick = { vm.onConsultingTypeSelect(ConsultingType.ONLINE) }
        )

        // Info note
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(
                    "You can reschedule or cancel up to 2 hours before your appointment at no charge.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ConsultingTypeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badges: List<String>,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                             else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon, null,
                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                           else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (isSelected) {
                        Icon(Icons.Filled.CheckCircle, null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp))
                    }
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    badges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                badge,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Step 2: Date — 7-day strip with live slot availability ───────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FigmaDateStep(vm: BookingViewModel) {
    val uiState by vm.uiState.collectAsState()
    val doctor = uiState.doctor ?: return

    // Live: recomposes when any appointment is added or cancelled
    val allAppointments by AppointmentStore.appointments.collectAsState()

    val displayFmt = remember { java.text.SimpleDateFormat("dd MMMM, yy", java.util.Locale.getDefault()) }
    val dayNameFmt = remember { java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault()) }
    val dayNumFmt  = remember { java.text.SimpleDateFormat("d",   java.util.Locale.getDefault()) }

    // Build next 7 days
    val next7 = remember {
        (0..6).map { offset ->
            java.util.Calendar.getInstance().also { it.add(java.util.Calendar.DAY_OF_YEAR, offset) }
        }
    }

    // Full DatePicker dialog for dates beyond 7 days
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { vm.onCustomDateSelect(it) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }

    Column(modifier = Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // ── Header + legend ────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Select Date", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AvailDot(Color(0xFF43A047)); Text("8+",   style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AvailDot(Color(0xFFFFA726)); Text("4–7",  style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AvailDot(Color(0xFFEF5350)); Text("1–3",  style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // ── 7-day horizontal strip ─────────────────────────────
        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Each of the 7 days
            items(next7.size) { idx ->
                val cal     = next7[idx]
                val dateStr = displayFmt.format(cal.time)
                val isSelected = uiState.selectedDate == dateStr
                val available  = remember(allAppointments, dateStr) {
                    AppointmentStore.availableSlotsCountFor(doctor.id, dateStr)
                }
                val availColor = when {
                    available == 0 -> MaterialTheme.colorScheme.outlineVariant
                    available <= 3 -> Color(0xFFEF5350)
                    available <= 7 -> Color(0xFFFFA726)
                    else           -> Color(0xFF43A047)
                }

                Card(
                    onClick = { if (available > 0) vm.onDateSelect(dateStr) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                                         else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else if (available == 0) MaterialTheme.colorScheme.outlineVariant
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.width(72.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(vertical = 14.dp, horizontal = 8.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Day name / "Today"
                        Text(
                            text = if (idx == 0) "Today" else dayNameFmt.format(cal.time),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        // Date number (big)
                        Text(
                            text = dayNumFmt.format(cal.time),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = when {
                                isSelected   -> MaterialTheme.colorScheme.onPrimary
                                available == 0 -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                else         -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                        // Slots-left badge
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                                    else availColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (available == 0) "Full" else "$available left",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else availColor
                            )
                        }
                    }
                }
            }

            // "More" chip — opens full DatePicker dialog
            item {
                Card(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.width(72.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(vertical = 14.dp, horizontal = 8.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.DateRange, null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp))
                        Text("More", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ── Selected date confirmation pill ────────────────────
        if (uiState.selectedDate.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarToday, null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp))
                        Text(uiState.selectedDate,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    Icon(Icons.Filled.CheckCircle, null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun AvailDot(color: Color) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
}

// ── Step 3: Time (12 fixed slots, 1 person per slot) ────────────────────────

@Composable
private fun FigmaTimeStep(vm: BookingViewModel) {
    val uiState by vm.uiState.collectAsState()
    val doctor = uiState.doctor ?: return

    // Live taken-slot list: recomposes whenever someone books or cancels
    val allAppointments by AppointmentStore.appointments.collectAsState()
    val takenSlots = remember(allAppointments, uiState.selectedDate) {
        AppointmentStore.takenSlotsFor(doctor.id, uiState.selectedDate)
    }

    // Fixed 12 slots
    val morningSlots    = listOf("09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM")
    val afternoonSlots  = listOf("01:00 PM", "02:00 PM", "03:00 PM", "03:30 PM")
    val eveningSlots    = listOf("05:00 PM", "05:30 PM", "06:00 PM", "06:30 PM")

    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 8.dp)) {
        Column {
            Text("Choose Time Slot", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.CalendarToday, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                Text(uiState.selectedDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(8.dp))
                // Live slot availability count
                val availCount = 12 - takenSlots.size
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (availCount > 4) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        "$availCount slots left",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (availCount > 4) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        SlotLabel("Morning (4 slots)")
        SlotGrid(
            slots = morningSlots,
            selectedSlot = uiState.selectedTime,
            takenSlots = takenSlots,
            onSlotSelect = { vm.onTimeSelect(it) }
        )

        SlotLabel("Afternoon (4 slots)")
        SlotGrid(
            slots = afternoonSlots,
            selectedSlot = uiState.selectedTime,
            takenSlots = takenSlots,
            onSlotSelect = { vm.onTimeSelect(it) }
        )

        SlotLabel("Evening (4 slots)")
        SlotGrid(
            slots = eveningSlots,
            selectedSlot = uiState.selectedTime,
            takenSlots = takenSlots,
            onSlotSelect = { vm.onTimeSelect(it) }
        )

        // Legend
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(color = MaterialTheme.colorScheme.primary, label = "Selected")
            LegendItem(color = MaterialTheme.colorScheme.surfaceVariant, label = "Taken")
            LegendItem(color = MaterialTheme.colorScheme.surface, label = "Available", bordered = true)
        }
    }
}

@Composable
private fun SlotLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun LegendItem(color: Color, label: String, bordered: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
                .then(if (bordered) Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape) else Modifier)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// Replaced by SlotGrid below — kept for compile compatibility in case it's called elsewhere

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlotGrid(
    slots: List<String>,
    selectedSlot: String,
    takenSlots: List<String>,
    onSlotSelect: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        slots.forEach { slot ->
            val isSelected = selectedSlot == slot
            val isTaken = takenSlots.contains(slot)

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.dp,
                        when {
                            isTaken -> MaterialTheme.colorScheme.outlineVariant
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        },
                        RoundedCornerShape(20.dp)
                    )
                    .background(
                        when {
                            isTaken -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surface
                        }
                    )
                    .clickable(enabled = !isTaken) { onSlotSelect(slot) }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    slot,
                    color = when {
                        isTaken -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// Legacy shim so any remaining call to FlowRowPills still compiles
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowPills(
    items: List<String>,
    selectedItem: String,
    bookedSlots: List<String>,
    slotOccupancy: Map<String, Int> = emptyMap(),
    onItemSelected: (String) -> Unit
) = SlotGrid(slots = items, selectedSlot = selectedItem, takenSlots = bookedSlots, onSlotSelect = onItemSelected)

// ── Step 4: Confirm ───────────────────────────────────────────────────────────

@Composable
private fun FigmaConfirmStep(vm: BookingViewModel, doctor: Doctor) {
    val uiState by vm.uiState.collectAsState()
    val isOnline = uiState.consultingType == ConsultingType.ONLINE

    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 8.dp)) {
        Text("Review & Confirm", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        // ── Appointment Details Card ──
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Appointment Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                ConfirmRow(icon = Icons.Outlined.EventAvailable, label = "Date & Time", value = "${uiState.selectedDate} at ${uiState.selectedTime}")
                ConfirmRow(
                    icon = if (isOnline) Icons.Outlined.VideoCall else Icons.Outlined.LocalHospital,
                    label = "Consultation",
                    value = if (isOnline) "Video Consultation" else "In-Clinic Visit"
                )
                ConfirmRow(icon = Icons.Outlined.LocationOn, label = "Location",
                    value = if (isOnline) "Online — link sent via SMS" else "${doctor.hospital}, ${doctor.location}")
            }
        }

        // ── Fee Breakdown Card ──
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Fee Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                FeeRow(label = "Consultation Fee", amount = "₹${doctor.fee}")
                FeeRow(label = "Service Charge", amount = "₹0")
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("₹${doctor.fee}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // ── Cancellation Policy ──
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Cancellation Policy", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    Text("Free cancellation up to 2 hours before the appointment. Late cancellations may incur a ₹50 charge.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        Text(
            "* Reduce waiting time by paying the consultation fee upfront during the next step.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ConfirmRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp).padding(top = 2.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun FeeRow(label: String, amount: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
