package com.example.shedula.ui.screens.legal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsConditionsScreen(
    onBack: () -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Terms & Conditions") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                text = "Terms & Conditions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Text(
                "By using Shedula, you agree to the following terms and conditions."
            )

            Spacer(Modifier.height(20.dp))

            SectionTitle("1. Acceptance of Terms")
            Text(
                "By accessing or using our services, you confirm that you agree to be bound by these terms."
            )

            Spacer(Modifier.height(20.dp))

            SectionTitle("2. User Responsibilities")
            Text(
                "• Provide accurate information\n" +
                        "• Do not misuse the app\n" +
                        "• Respect other users\n" +
                        "• Follow applicable laws"
            )

            Spacer(Modifier.height(20.dp))

            SectionTitle("3. App Usage")
            Text(
                "Shedula is designed for managing appointments, reminders, and related activities. Any misuse may result in account suspension."
            )

            Spacer(Modifier.height(20.dp))

            SectionTitle("4. Privacy")
            Text(
                "Your use of the app is also governed by our Privacy Policy."
            )

            Spacer(Modifier.height(20.dp))

            SectionTitle("5. Limitation of Liability")
            Text(
                "We are not responsible for missed appointments, service interruptions, or data loss beyond reasonable control."
            )

            Spacer(Modifier.height(20.dp))

            SectionTitle("6. Changes to Terms")
            Text(
                "We reserve the right to update these terms at any time. Continued use means acceptance of changes."
            )

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.titleMedium
    )
}