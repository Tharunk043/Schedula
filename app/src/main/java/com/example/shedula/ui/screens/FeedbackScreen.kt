package com.example.shedula.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.ui.components.*
import com.example.shedula.viewmodel.FeedbackViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(
    appointmentId: String,
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: FeedbackViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()

    LaunchedEffect(uiState.isSubmitted) {
        if (uiState.isSubmitted) onDone()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rate Your Experience") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.Star, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text("How was your appointment?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Your feedback helps us improve", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            FeedbackRatingSection("Overall Experience", Icons.Outlined.Star, uiState.overallRating, vm::onOverallRating)
            FeedbackRatingSection("Doctor's Consultation", Icons.Outlined.MedicalServices, uiState.doctorRating, vm::onDoctorRating)
            FeedbackRatingSection("Waiting Time", Icons.Outlined.AccessTime, uiState.waitingRating, vm::onWaitingRating)

            OutlinedTextField(
                value = uiState.comment,
                onValueChange = vm::onCommentChange,
                label = { Text("Additional Comments") },
                placeholder = { Text("Share your experience...") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(16.dp)
            )

            AnimatedVisibility(visible = uiState.overallRating > 0 && uiState.doctorRating > 0 && uiState.waitingRating > 0) {
                PrimaryButton("Submit Feedback", onClick = vm::onSubmit, icon = Icons.Filled.Check)
            }
        }
    }
}

@Composable
private fun FeedbackRatingSection(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, rating: Int, onRatingChange: (Int) -> Unit) {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            RatingBar(rating = rating, onRatingChange = onRatingChange, starSize = 36)
        }
    }
}
