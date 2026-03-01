package com.example.shedula.ui.screens.support

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shedula.data.model.TicketStatus
import com.example.shedula.ui.components.*
import com.example.shedula.viewmodel.SupportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    onBack: () -> Unit,
    vm: SupportViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val filteredTickets = vm.getFilteredTickets()
    var showNewTicketDialog by remember { mutableStateOf(false) }
    var ticketTitle by remember { mutableStateOf("") }
    var ticketDescription by remember { mutableStateOf("") }

    if (showNewTicketDialog) {
        AlertDialog(
            onDismissRequest = { showNewTicketDialog = false },
            icon = { Icon(Icons.Filled.SupportAgent, null) },
            title = { Text("New Support Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = ticketTitle,
                        onValueChange = { ticketTitle = it },
                        label = { Text("Issue Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ticketDescription,
                        onValueChange = { ticketDescription = it },
                        label = { Text("Describe your issue") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showNewTicketDialog = false; ticketTitle = ""; ticketDescription = "" },
                    enabled = ticketTitle.isNotBlank()
                ) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showNewTicketDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Support", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewTicketDialog = true },
                icon = { Icon(Icons.Filled.Add, "New Ticket") },
                text = { Text("New Request") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PrimaryScrollableTabRow(
                selectedTabIndex = uiState.selectedTab,
                edgePadding = 16.dp
            ) {
                Tab(selected = uiState.selectedTab == 0, onClick = { vm.onTabSelect(0) }, text = { Text("Open") })
                Tab(selected = uiState.selectedTab == 1, onClick = { vm.onTabSelect(1) }, text = { Text("Resolved") })
            }

            if (filteredTickets.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyStateView(
                        icon = Icons.Outlined.SupportAgent,
                        title = "No Tickets",
                        subtitle = if (uiState.selectedTab == 0) "No open support tickets. Tap + to raise a new request." else "No resolved tickets yet.",
                        actionText = if (uiState.selectedTab == 0) "New Request" else null,
                        onAction = if (uiState.selectedTab == 0) {{ showNewTicketDialog = true }} else null
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTickets) { ticket ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(ticket.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(ticket.ticketNumber, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    StatusChip(
                                        text = if (ticket.status == TicketStatus.OPEN) "Open" else "Resolved",
                                        color = if (ticket.status == TicketStatus.OPEN) Color(0xFFF57F17) else Color(0xFF2E7D32),
                                        bgColor = if (ticket.status == TicketStatus.OPEN) Color(0xFFFFF8E1) else Color(0xFFE8F5E9)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                Spacer(Modifier.height(8.dp))
                                InfoRow(Icons.Outlined.CalendarToday, "Raised: ${ticket.createdDate}")
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}
