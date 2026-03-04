package com.example.shedula.ui.screens.reviews
import androidx.compose.ui.res.painterResource
import com.example.shedula.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.shedula.data.repository.MockRepository
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleReviewScreen(
    doctorId: String,
    onBack: () -> Unit
) {
    val doctor = MockRepository.getDoctorById(doctorId)
    var showConfirmDialog by remember { mutableStateOf(false) }
    var hasReviewed by remember { mutableStateOf(false) }
    var displayRating by remember { mutableStateOf(0) }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = "Google",
                    tint = Color.Unspecified
                )
            },
            title = { Text("Open Google Review?") },
            text = { Text("You'll be redirected to Google Maps to leave a review for ${doctor?.hospital}. This helps other patients find great doctors!") },
            confirmButton = {
                Button(onClick = { hasReviewed = true; showConfirmDialog = false }) {
                    Text("Yes, Review Now")
                }
            },
            dismissButton = { TextButton(onClick = { showConfirmDialog = false }) { Text("Later") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rate on Google") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (hasReviewed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Green40, Teal40)), RoundedCornerShape(24.dp))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.height(16.dp))
                        Text("Thank You! 🙏", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        Text("Your review helps others find great doctors.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), textAlign = TextAlign.Center)
                    }
                }
                SecondaryButton("Back to Home", onClick = onBack)
                return@Column
            }

            // Doctor card
            doctor?.let {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(it.imageInitials, size = 64, fontSize = 22)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(it.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(it.specialization, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text(it.hospital, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, null, modifier = Modifier.size(16.dp), tint = Color(0xFFFFC107))
                                Text(" ${it.rating} (${it.reviewCount} reviews)", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Rate before review
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Rate your experience", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    RatingBar(rating = displayRating, onRatingChange = { displayRating = it }, starSize = 48)
                    Spacer(Modifier.height(8.dp))
                    val ratingLabel = listOf("", "Poor", "Fair", "Good", "Very Good", "Excellent")
                    if (displayRating > 0) {
                        Text(ratingLabel.getOrElse(displayRating) { "" }, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Google review prompt
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_google),
                        contentDescription = "Google",
                        modifier = Modifier.size(40.dp),
                        tint = Color.Unspecified
                    )
                    Text("Share on Google", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF4285F4))
                    Text(
                        "Help others find this doctor by sharing your experience on Google Maps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = "Write a Google Review",
                onClick = { showConfirmDialog = true },
                icon = Icons.Filled.OpenInNew,
                enabled = displayRating > 0
            )
            SecondaryButton("Maybe Later", onClick = onBack)
        }
    }
}
