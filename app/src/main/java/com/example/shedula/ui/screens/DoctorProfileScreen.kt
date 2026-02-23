package com.example.shedula.ui.screens

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*
import com.example.shedula.viewmodel.DoctorProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorProfileScreen(
    doctorId: String,
    onBack: () -> Unit,
    onBookAppointment: (String) -> Unit,
    onChat: (String) -> Unit,
    vm: DoctorProfileViewModel = viewModel()
) {
    LaunchedEffect(doctorId) { vm.loadDoctor(doctorId) }
    val uiState by vm.uiState.collectAsState()
    val doctor = uiState.doctor

    if (uiState.isLoading || doctor == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 12.dp
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onChat(doctorId) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Chat, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Chat")
                    }

                    Button(
                        onClick = { onBookAppointment(doctorId) },
                        modifier = Modifier.weight(2f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Book Appointment")
                    }
                }
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 🔷 Premium Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Blue40, Teal40)
                            )
                        )
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Icon(Icons.Default.ArrowBack, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }

                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(top = 50.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AvatarCircle(
                            initials = doctor.imageInitials,
                            size = 96,
                            fontSize = 32,
                            backgroundColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f),
                            textColor = MaterialTheme.colorScheme.onPrimary
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            doctor.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )

                        Text(
                            doctor.specialization,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )

                        Spacer(Modifier.height(8.dp))

                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    if (doctor.availableToday) "Available Today"
                                    else "Not Available Today"
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    if (doctor.availableToday) Icons.Default.CheckCircle
                                    else Icons.Default.Cancel,
                                    null
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (doctor.availableToday)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.errorContainer
                            )
                        )
                    }
                }
            }

            // 📊 Floating Stats Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .offset(y = (-40).dp),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        ModernStatItem(
                            icon = Icons.Outlined.WorkOutline,
                            value = "${doctor.experience}+",
                            label = "Years"
                        )

                        ModernStatItem(
                            icon = Icons.Outlined.PeopleAlt,
                            value = "${doctor.reviewCount}",
                            label = "Reviews"
                        )

                        ModernStatItem(
                            icon = Icons.Filled.Star,
                            value = doctor.rating.toString(),
                            label = "Rating",
                            iconTint = MaterialTheme.colorScheme.tertiary
                        )

                        ModernStatItem(
                            icon = Icons.Outlined.CurrencyRupee,
                            value = "₹${doctor.fee}",
                            label = "Fee"
                        )
                    }
                }
            }

            // 🧠 About Section
            item {
                ModernSectionCard(title = "About") {
                    Text(
                        doctor.about,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 🏥 Location + Languages
            item {
                ModernSectionCard(title = "Information") {
                    InfoRow(Icons.Outlined.LocationOn,
                        "${doctor.hospital}, ${doctor.location}")
                    Spacer(Modifier.height(8.dp))
                    InfoRow(Icons.Outlined.Translate,
                        doctor.languages.joinToString(", "))
                }
            }

            // 🩺 Services
            item {
                ModernSectionCard(title = "Services") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(doctor.services) { service ->
                            ElevatedAssistChip(
                                onClick = {},
                                label = { Text(service) }
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@Composable
private fun ModernStatItem(
    icon: ImageVector,
    value: String,
    label: String,
    iconTint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )

        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
@Composable
private fun ModernSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}