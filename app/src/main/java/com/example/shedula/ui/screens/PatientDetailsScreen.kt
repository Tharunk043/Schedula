package com.example.shedula.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.ui.components.*
import com.example.shedula.viewmodel.PatientDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailsScreen(
    onBack: () -> Unit,
    onPaymentDone: () -> Unit,
    vm: PatientDetailsViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val genderOptions = listOf("Male", "Female", "Other")
    val complaintOptions = listOf("Chest Pain", "Headache", "Fever", "Body Ache", "Skin Rash", "Other")
    var genderExpanded by remember { mutableStateOf(false) }
    var complaintExpanded by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onPaymentDone()
    }

    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            icon = { Icon(Icons.Filled.Payment, null) },
            title = { Text("Complete Payment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose your payment method:")
                    listOf("UPI", "Credit / Debit Card", "Net Banking", "Pay at Clinic").forEach { method ->
                        Card(
                            onClick = { vm.onSubmit(); showPaymentDialog = false },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(method, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showPaymentDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patient Details") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader("Who is this appointment for?")
            OutlinedTextField(
                value = uiState.name, onValueChange = vm::onNameChange,
                label = { Text("Full Name") }, leadingIcon = { Icon(Icons.Filled.Person, null) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = uiState.age, onValueChange = vm::onAgeChange,
                    label = { Text("Age") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp), singleLine = true
                )
                OutlinedTextField(
                    value = uiState.weight, onValueChange = vm::onWeightChange,
                    label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp), singleLine = true
                )
            }

            // Gender dropdown
            ExposedDropdownMenuBox(expanded = genderExpanded, onExpandedChange = { genderExpanded = it }) {
                OutlinedTextField(
                    value = uiState.gender,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gender") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(14.dp)
                )
                ExposedDropdownMenu(expanded = genderExpanded, onDismissRequest = { genderExpanded = false }) {
                    genderOptions.forEach { opt ->
                        DropdownMenuItem(text = { Text(opt) }, onClick = { vm.onGenderChange(opt); genderExpanded = false })
                    }
                }
            }

            // Complaint dropdown
            ExposedDropdownMenuBox(expanded = complaintExpanded, onExpandedChange = { complaintExpanded = it }) {
                OutlinedTextField(
                    value = uiState.complaint,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Chief Complaint") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = complaintExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(14.dp)
                )
                ExposedDropdownMenu(expanded = complaintExpanded, onDismissRequest = { complaintExpanded = false }) {
                    complaintOptions.forEach { opt ->
                        DropdownMenuItem(text = { Text(opt) }, onClick = { vm.onComplaintChange(opt); complaintExpanded = false })
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = "Proceed to Payment",
                onClick = { showPaymentDialog = true },
                enabled = uiState.name.isNotBlank() && uiState.age.isNotBlank() && uiState.complaint.isNotBlank(),
                icon = Icons.Filled.Payment
            )
        }
    }
}
