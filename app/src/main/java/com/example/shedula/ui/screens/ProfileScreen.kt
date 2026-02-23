package com.example.shedula.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shedula.ui.components.*
import com.example.shedula.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {

    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomNavBar(selectedRoute = "profile", onItemSelected = onNavigate)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // 🔷 Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Blue40, Teal40)
                        )
                    )
                    .padding(32.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarCircle("RT", size = 64, fontSize = 24)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            "Rahul Teja",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "+91 9876543210",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // 🔹 Account Section
                SectionHeader("Account")

                ProfileItem("Edit Profile", Icons.Outlined.Edit) {
                    onNavigate("personal_information")
                }

                ProfileItem("Saved Addresses", Icons.Outlined.LocationOn) {
                    onNavigate("saved_addresses")
                }

                ProfileItem("Family Members", Icons.Outlined.FamilyRestroom) {
                    onNavigate("family_management")
                }

                ProfileItem("Reminders", Icons.Outlined.Notifications) {
                    onNavigate("reminders")
                }

                Spacer(Modifier.height(16.dp))

                // 🔹 Support Section
                SectionHeader("Support")

                ProfileItem("Help Center", Icons.Outlined.Help) {
                    onNavigate("support")
                }

                ProfileItem("Rate App", Icons.Outlined.Star) {
                    onNavigate("rate_app")
                }

                Spacer(Modifier.height(16.dp))

                // 🔹 Legal Section
                SectionHeader("Legal")

                ProfileItem("Terms & Conditions", Icons.Outlined.Description) {
                    onNavigate("terms_conditions")
                }

                ProfileItem("Privacy Policy", Icons.Outlined.Lock) {
                    onNavigate("privacy_policy")
                }

                ProfileItem("About Us", Icons.Outlined.Info) {
                    onNavigate("about_us")
                }

                Spacer(Modifier.height(16.dp))

                // 🔹 Logout
                ProfileItem("Logout", Icons.Outlined.Logout) {
                    showLogoutDialog = true
                }
            }
        }
    }

    // 🔴 Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onNavigate("login")
                    }
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}