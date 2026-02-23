package com.example.shedula.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.ShedulaTheme
import com.example.shedula.viewmodel.SearchViewModel
import com.example.shedula.viewmodel.specializations

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchDoctorScreen(
    onDoctorClick: (String) -> Unit,
    onNavigate: (String) -> Unit,
    currentRoute: String = "search_doctor",
    vm: SearchViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Good Morning 👋", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Find Your Doctor", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigate("reminders") }) {
                        BadgedBox(badge = { Badge { Text("2") } }) {
                            Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            BottomNavBar(selectedRoute = currentRoute, onItemSelected = onNavigate)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search bar
            item {
                SchedulaSearchBar(
                    query = uiState.query,
                    onQueryChange = vm::onQueryChange
                )
            }

            // Quick stats banner
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(icon = Icons.Filled.MedicalServices, value = "150+", label = "Doctors")
                        VerticalDivider(modifier = Modifier.height(40.dp))
                        StatItem(icon = Icons.Filled.LocalHospital, value = "30+", label = "Hospitals")
                        VerticalDivider(modifier = Modifier.height(40.dp))
                        StatItem(icon = Icons.Filled.Star, value = "4.8", label = "Avg Rating")
                    }
                }
            }

            // Specialization filters
            item {
                SectionHeader(title = "Specializations")
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(specializations) { spec ->
                        FilterChip(
                            selected = uiState.selectedFilter == spec,
                            onClick = { vm.onFilterSelect(spec) },
                            label = { Text(spec, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Doctor list header
            item {
                SectionHeader(
                    title = "${uiState.doctors.size} Doctors Found",
                    actionText = "Filter",
                    onAction = {}
                )
            }

            if (uiState.doctors.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Outlined.SearchOff,
                        title = "No Doctors Found",
                        subtitle = "Try a different search term or specialization",
                        modifier = Modifier.fillParentMaxHeight(0.5f)
                    )
                }
            } else {
                items(uiState.doctors) { doctor ->
                    DoctorCard(doctor = doctor, onClick = { onDoctorClick(doctor.id) })
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatItem(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SearchDoctorScreenPreview() {
    ShedulaTheme {
        SearchDoctorScreen(onDoctorClick = {}, onNavigate = {})
    }
}
