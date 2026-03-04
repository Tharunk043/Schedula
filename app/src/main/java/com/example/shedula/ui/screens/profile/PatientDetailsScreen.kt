package com.example.shedula.ui.screens.profile

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.data.model.FamilyMember
import com.example.shedula.ui.components.AvatarCircle
import com.example.shedula.ui.components.PrimaryButton
import com.example.shedula.viewmodel.PatientDetailsViewModel

/**
 * Redesigned PatientDetailsScreen — no ambiguity.
 *
 * Step A: Who is this for?
 *   ┌──────────────────────────────┐
 *   │  ● Myself  (→ auto-fill)     │
 *   │  ○ Family Member  (→ list)   │
 *   │  ○ New Patient    (→ form)   │
 *   └──────────────────────────────┘
 *
 * Step B (conditional):
 *   - Myself: pre-filled non-editable summary + complaint picker
 *   - Family Member: scrollable family card list + complaint picker
 *   - New Patient: blank form (name/age/gender/weight/complaint)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailsScreen(
    appointmentId: String = "",
    mode: String = "new",
    onBack: () -> Unit,
    onComplete: () -> Unit,
    vm: PatientDetailsViewModel = viewModel()
) {
    LaunchedEffect(mode) { vm.setMode(mode) }
    val uiState by vm.uiState.collectAsState()
    LaunchedEffect(uiState.isSaved) { if (uiState.isSaved) onComplete() }

    val complaintOptions = listOf(
        "Chest Pain", "Headache", "Fever", "Body Ache",
        "Skin Rash", "Diabetes Follow-up", "Blood Pressure", "Other"
    )
    var complaintExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patient Details", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    PrimaryButton(
                        text = "Continue to Review",
                        onClick = { vm.onSubmit(appointmentId) },
                        enabled = uiState.name.isNotBlank() &&
                                uiState.age.isNotBlank() &&
                                uiState.complaint.isNotBlank()
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // ── Step A: Who is this appointment for? ──────────────
            Text(
                "Who is this appointment for?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            PatientTypeSelector(
                selectedType = uiState.patientType,
                onTypeSelect = { vm.onPatientTypeSelect(it) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // ── Step B: Animated content based on selection ────────
            AnimatedContent(
                targetState = uiState.patientType,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "patient_type"
            ) { type ->
                when (type) {
                    PatientType.MYSELF -> MyselfSection(
                        uiState = uiState,
                        complaintOptions = complaintOptions,
                        complaintExpanded = complaintExpanded,
                        onComplaintExpand = { complaintExpanded = it },
                        onComplaintSelect = { vm.onComplaintChange(it); complaintExpanded = false }
                    )
                    PatientType.FAMILY_MEMBER -> FamilySection(
                        uiState = uiState,
                        complaintOptions = complaintOptions,
                        complaintExpanded = complaintExpanded,
                        onComplaintExpand = { complaintExpanded = it },
                        onComplaintSelect = { vm.onComplaintChange(it); complaintExpanded = false },
                        onMemberSelect = { vm.onFamilyMemberSelect(it) }
                    )
                    PatientType.NEW_PATIENT -> NewPatientForm(
                        uiState = uiState,
                        genderExpanded = genderExpanded,
                        onGenderExpand = { genderExpanded = it },
                        complaintExpanded = complaintExpanded,
                        onComplaintExpand = { complaintExpanded = it },
                        onNameChange = vm::onNameChange,
                        onAgeChange = vm::onAgeChange,
                        onGenderSelect = { vm.onGenderChange(it); genderExpanded = false },
                        onWeightChange = vm::onWeightChange,
                        onComplaintSelect = { vm.onComplaintChange(it); complaintExpanded = false },
                        complaintOptions = complaintOptions
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ── Patient Type Icons ────────────────────────────────────────────────────────

enum class PatientType { MYSELF, FAMILY_MEMBER, NEW_PATIENT }

@Composable
private fun PatientTypeSelector(
    selectedType: PatientType,
    onTypeSelect: (PatientType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PatientTypeCard(
            icon = Icons.Outlined.Person,
            title = "Myself",
            subtitle = "Use your own profile information",
            isSelected = selectedType == PatientType.MYSELF,
            onClick = { onTypeSelect(PatientType.MYSELF) }
        )
        PatientTypeCard(
            icon = Icons.Outlined.People,
            title = "Family Member",
            subtitle = "Select from your saved family profiles",
            isSelected = selectedType == PatientType.FAMILY_MEMBER,
            onClick = { onTypeSelect(PatientType.FAMILY_MEMBER) }
        )
        PatientTypeCard(
            icon = Icons.Outlined.PersonAdd,
            title = "New Patient",
            subtitle = "Enter details for a new person",
            isSelected = selectedType == PatientType.NEW_PATIENT,
            onClick = { onTypeSelect(PatientType.NEW_PATIENT) }
        )
    }
}

@Composable
private fun PatientTypeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                             else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null,
                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                           else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (isSelected) {
                Icon(Icons.Filled.CheckCircle, null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp))
            } else {
                Icon(Icons.Outlined.Circle, null,
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(22.dp))
            }
        }
    }
}

// ── Section A: Myself ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyselfSection(
    uiState: com.example.shedula.viewmodel.PatientDetailsUiState,
    complaintOptions: List<String>,
    complaintExpanded: Boolean,
    onComplaintExpand: (Boolean) -> Unit,
    onComplaintSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Your Profile", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        // Auto-fill card (non-editable)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarCircle(initials = "RT", size = 48, fontSize = 16)
                Column {
                    Text(uiState.name.ifBlank { "Rahul Teja" },
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Age ${uiState.age.ifBlank { "28" }} • ${uiState.gender}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Complaint (only thing they need to fill)
        Text("What's the reason for your visit?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        ComplaintDropdown(
            selected = uiState.complaint,
            options = complaintOptions,
            expanded = complaintExpanded,
            onExpand = onComplaintExpand,
            onSelect = onComplaintSelect
        )
    }
}

// ── Section B: Family Member ──────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FamilySection(
    uiState: com.example.shedula.viewmodel.PatientDetailsUiState,
    complaintOptions: List<String>,
    complaintExpanded: Boolean,
    onComplaintExpand: (Boolean) -> Unit,
    onComplaintSelect: (String) -> Unit,
    onMemberSelect: (FamilyMember) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Select Family Member", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        if (uiState.familyMembers.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.PeopleOutline, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
                    Text("No family members added yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            uiState.familyMembers.forEach { member ->
                val isSelected = uiState.selectedFamilyMemberId == member.id
                Card(
                    onClick = { onMemberSelect(member) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                         else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AvatarCircle(initials = member.initials.take(2), size = 42, fontSize = 14)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("${member.relation} • Age ${member.age}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isSelected) {
                            Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        if (uiState.selectedFamilyMemberId != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("Reason for visit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            ComplaintDropdown(
                selected = uiState.complaint,
                options = complaintOptions,
                expanded = complaintExpanded,
                onExpand = onComplaintExpand,
                onSelect = onComplaintSelect
            )
        }
    }
}

// ── Section C: New Patient Form ───────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewPatientForm(
    uiState: com.example.shedula.viewmodel.PatientDetailsUiState,
    genderExpanded: Boolean,
    onGenderExpand: (Boolean) -> Unit,
    complaintExpanded: Boolean,
    onComplaintExpand: (Boolean) -> Unit,
    onNameChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onGenderSelect: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onComplaintSelect: (String) -> Unit,
    complaintOptions: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Patient Information", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Outlined.Person, null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = uiState.age,
                onValueChange = onAgeChange,
                label = { Text("Age") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            // Gender dropdown
            ExposedDropdownMenuBox(
                expanded = genderExpanded,
                onExpandedChange = onGenderExpand,
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = uiState.gender,
                    onValueChange = {},
                    label = { Text("Gender") },
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = genderExpanded, onDismissRequest = { onGenderExpand(false) }) {
                    listOf("Male", "Female", "Other").forEach { opt ->
                        DropdownMenuItem(text = { Text(opt) }, onClick = { onGenderSelect(opt) })
                    }
                }
            }
        }

        OutlinedTextField(
            value = uiState.weight,
            onValueChange = onWeightChange,
            label = { Text("Weight (kg) — optional") },
            leadingIcon = { Icon(Icons.Outlined.FitnessCenter, null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Text("Reason for visit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        ComplaintDropdown(
            selected = uiState.complaint,
            options = complaintOptions,
            expanded = complaintExpanded,
            onExpand = onComplaintExpand,
            onSelect = onComplaintSelect
        )
    }
}

// ── Shared Complaint Dropdown ─────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComplaintDropdown(
    selected: String,
    options: List<String>,
    expanded: Boolean,
    onExpand: (Boolean) -> Unit,
    onSelect: (String) -> Unit
) {
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = onExpand) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text("Select Complaint") },
            leadingIcon = { Icon(Icons.Outlined.MedicalServices, null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { onExpand(false) }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = { onSelect(opt) }
                )
            }
        }
    }
}
