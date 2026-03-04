package com.example.shedula.ui.screens.payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shedula.data.model.ConsultingType
import com.example.shedula.data.model.PaymentMethod
import com.example.shedula.data.model.PaymentStatus
import com.example.shedula.ui.screens.appointments.AppointmentStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    appointmentId: String,
    onBack: () -> Unit,
    onPaymentSuccess: (String) -> Unit
) {
    val appointments by AppointmentStore.appointments.collectAsState()
    val appointment = appointments.find { it.id == appointmentId } ?: return

    val isOnline = appointment.consultingType == ConsultingType.ONLINE

    var selectedMethod by remember { mutableStateOf<PaymentMethod?>(null) }
    var upiId by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }

    // UPI apps for quick selection
    val upiApps = listOf(
        UpiApp("GPay", Icons.Outlined.AccountBalance, Color(0xFF4285F4)),
        UpiApp("PhonePe", Icons.Outlined.PhoneAndroid, Color(0xFF5A2D82)),
        UpiApp("Paytm", Icons.Outlined.CreditScore, Color(0xFF00BAF2)),
        UpiApp("BHIM", Icons.Outlined.Payments, Color(0xFF0066CC))
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Secure Payment", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Button(
                        onClick = {
                            isError = (selectedMethod == PaymentMethod.UPI && upiId.isBlank())
                            if (!isError) {
                                isProcessing = true
                                // Update appointment with UPI payment details
                                val updated = appointment.copy(
                                    paymentMethod = PaymentMethod.UPI,
                                    paymentStatus = PaymentStatus.PAID
                                )
                                AppointmentStore.update(updated)
                                onPaymentSuccess(appointmentId)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        enabled = selectedMethod != null && !isProcessing
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Outlined.Lock, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pay ₹${appointment.fee} Securely", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Show "Pay at Clinic" only for in-clinic consultations
                    if (!isOnline) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                        onClick = {
                            // Update appointment with CLINIC payment details
                            val updated = appointment.copy(
                                paymentMethod = PaymentMethod.CLINIC,
                                paymentStatus = PaymentStatus.PENDING
                            )
                            AppointmentStore.update(updated)
                            onPaymentSuccess(appointmentId)
                        },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.LocalHospital, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pay at Clinic", fontWeight = FontWeight.Medium)
                        }
                    }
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

            // ── Amount Card ──────────────────────────────────────
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Amount to Pay", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                    Text("₹${appointment.fee}", style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimary)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isOnline) Icons.Outlined.VideoCall else Icons.Outlined.LocalHospital,
                                null, tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                if (isOnline) "Video Consultation" else "In-Clinic Visit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${appointment.doctorName} • ${appointment.date} at ${appointment.time}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f))
                }
            }

            // ── UPI Section ───────────────────────────────────────
            Text("Pay via UPI", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            // Quick UPI app chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                upiApps.forEach { app ->
                    val isSelected = selectedMethod == PaymentMethod.UPI
                    UpiAppChip(
                        app = app,
                        isSelected = isSelected,
                        onClick = { selectedMethod = PaymentMethod.UPI },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // UPI ID field
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    if (selectedMethod == PaymentMethod.UPI) 2.dp else 1.dp,
                    if (selectedMethod == PaymentMethod.UPI) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.QrCode2, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text("Enter UPI ID", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = {
                            upiId = it
                            selectedMethod = PaymentMethod.UPI
                            isError = false
                        },
                        placeholder = { Text("yourname@upi", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        isError = isError,
                        supportingText = if (isError) { { Text("Please enter a valid UPI ID") } } else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        trailingIcon = {
                            if (upiId.isNotEmpty()) {
                                IconButton(onClick = { upiId = "" }) {
                                    Icon(Icons.Filled.Clear, null)
                                }
                            }
                        }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // ── Security badges ──────────────────────────────────
            Text("Payment is 100% secure", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecurityBadge(icon = Icons.Outlined.Lock, label = "256-bit SSL")
                Spacer(Modifier.width(16.dp))
                SecurityBadge(icon = Icons.Outlined.Shield, label = "PCI DSS")
                Spacer(Modifier.width(16.dp))
                SecurityBadge(icon = Icons.Outlined.VerifiedUser, label = "Secure")
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ── Supporting types ──────────────────────────────────────────────────────────

data class UpiApp(val name: String, val icon: ImageVector, val color: Color)

@Composable
private fun UpiAppChip(app: UpiApp, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                             else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(app.icon, null, tint = if (isSelected) MaterialTheme.colorScheme.primary else app.color,
                modifier = Modifier.size(22.dp))
            Text(app.name, style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontSize = 10.sp)
        }
    }
}

@Composable
private fun SecurityBadge(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
