package com.example.shedula.ui.screens.profile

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.Blue40
import com.example.shedula.ui.theme.Grey10
import com.example.shedula.ui.theme.Grey20
import com.example.shedula.ui.theme.Grey90
import com.example.shedula.ui.theme.Grey95
import com.example.shedula.viewmodel.PatientDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailsScreen(
    appointmentId: String = "",
    mode: String = "new",
    onBack: () -> Unit,
    onComplete: () -> Unit,
    vm: PatientDetailsViewModel = viewModel()
) {
    LaunchedEffect(mode) {
        vm.setMode(mode)
    }
    val uiState by vm.uiState.collectAsState()
    val genderOptions = listOf("Male", "Female", "Other")
    val complaintOptions = listOf("Chest Pain", "Headache", "Fever", "Body Ache", "Skin Rash", "Other")
    var genderExpanded by remember { mutableStateOf(false) }
    var complaintExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onComplete()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patient Details", fontWeight = FontWeight.SemiBold, color = Grey10) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = Grey10) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            
            Text("Select Family Member", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Grey10)
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // "New" option
                FamilyMemberChip(
                    name = "New",
                    isSelected = uiState.selectedFamilyMemberId == null,
                    onClick = { vm.onFamilyMemberSelect(null) }
                )
                
                uiState.familyMembers.forEach { member ->
                    FamilyMemberChip(
                        name = member.name.split(" ").first(),
                        isSelected = uiState.selectedFamilyMemberId == member.id,
                        onClick = { vm.onFamilyMemberSelect(member) }
                    )
                }
            }

            HorizontalDivider(color = Grey95)

            Text("Patient Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Grey10)

            OutlinedTextField(
                value = uiState.name, onValueChange = vm::onNameChange,
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
            )
            
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = uiState.age, onValueChange = vm::onAgeChange,
                    label = { Text("Age") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp), singleLine = true
                )
                
                // Gender Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(expanded = genderExpanded, onExpandedChange = { genderExpanded = it }) {
                        OutlinedTextField(
                            value = uiState.gender, onValueChange = {}, readOnly = true,
                            label = { Text("Gender") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = genderExpanded, onDismissRequest = { genderExpanded = false }) {
                            genderOptions.forEach { opt ->
                                DropdownMenuItem(text = { Text(opt) }, onClick = { vm.onGenderChange(opt); genderExpanded = false })
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = uiState.weight, onValueChange = vm::onWeightChange,
                    label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp), singleLine = true
                )
                
                // Complaint Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(expanded = complaintExpanded, onExpandedChange = { complaintExpanded = it }) {
                        OutlinedTextField(
                            value = uiState.complaint, onValueChange = {}, readOnly = true,
                            label = { Text("Complaint") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = complaintExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = complaintExpanded, onDismissRequest = { complaintExpanded = false }) {
                            complaintOptions.forEach { opt ->
                                DropdownMenuItem(text = { Text(opt) }, onClick = { vm.onComplaintChange(opt); complaintExpanded = false })
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            
            PrimaryButton(
                text = "Continue to Review",
                onClick = { vm.onSubmit(appointmentId) },
                enabled = uiState.name.isNotBlank() && uiState.age.isNotBlank() && uiState.complaint.isNotBlank()
            )
            
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FamilyMemberChip(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, if (isSelected) Blue40 else Grey90, RoundedCornerShape(20.dp))
            .background(if (isSelected) Blue40 else Color.White)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name,
            color = if (isSelected) Color.White else Grey20,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
