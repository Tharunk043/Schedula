package com.example.shedula.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shedula.data.model.*
import com.example.shedula.ui.theme.*

// ─────────────────────────────────────────────────────────────────────────────
// Buttons
// ─────────────────────────────────────────────────────────────────────────────

    @Composable
    fun PrimaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        isLoading: Boolean = false,
        icon: ImageVector? = null
    ) {
        Button(
            onClick = onClick,
            modifier = modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = enabled && !isLoading,
            shape = RoundedCornerShape(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {

                    icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Text(text = text)
                }
            }
        }
    }
    
    @Composable
    fun SecondaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        icon: ImageVector? = null
    ) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Avatar
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun AvatarCircle(
        initials: String,
        size: Int = 52,
        fontSize: Int = 18,
        backgroundColor: Color = MaterialTheme.colorScheme.primaryContainer,
        textColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = textColor,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
    
    @Composable
    fun AvatarImage(
        imageResId: Int?,
        initials: String,
        size: Int = 52,
        fontSize: Int = 18,
        backgroundColor: Color = MaterialTheme.colorScheme.primaryContainer,
        textColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
        shape: androidx.compose.ui.graphics.Shape = CircleShape
    ) {
        if (imageResId != null) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size.dp)
                    .clip(shape)
            )
        } else {
            // Updated AvatarCircle to also take shape if we want consistency, 
            // but for now keeping it simple as CircleShape is likely fine for initials.
            AvatarCircle(initials, size, fontSize, backgroundColor, textColor)
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Doctor Card
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun DoctorCard(
        doctor: Doctor,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarImage(imageResId = doctor.imageResId, initials = doctor.imageInitials, size = 64, fontSize = 22)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = doctor.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (doctor.availableToday) {
                            Spacer(Modifier.width(8.dp))
                            StatusChip(text = "Today", color = Green40, bgColor = Green90)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = doctor.specialization,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${doctor.experience} yrs exp  •  ${doctor.hospital}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Star, contentDescription = null,
                            modifier = Modifier.size(16.dp), tint = Color(0xFFFFC107)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${doctor.rating}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " (${doctor.reviewCount})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "₹${doctor.fee}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Appointment Card
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun AppointmentCard(
        appointment: Appointment,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        val statusBg = when (appointment.status) {
            AppointmentStatus.UPCOMING -> MaterialTheme.colorScheme.primaryContainer
            AppointmentStatus.PAST -> MaterialTheme.colorScheme.surfaceVariant
            AppointmentStatus.CANCELLED -> Color(0xFFFFEBEE)
            AppointmentStatus.RESCHEDULED -> Color(0xFFFFF3E0)
            AppointmentStatus.DOCTOR_CANCELLED -> Color(0xFFF3E5F5)
        }

        val statusText = when (appointment.status) {
            AppointmentStatus.UPCOMING -> "Upcoming"
            AppointmentStatus.PAST -> "Consulted"
            AppointmentStatus.CANCELLED -> "Cancelled"
            AppointmentStatus.RESCHEDULED -> "Rescheduled"
            AppointmentStatus.DOCTOR_CANCELLED -> "Cancelled by Doctor"
        }

        val statusColor = when (appointment.status) {
            AppointmentStatus.UPCOMING -> MaterialTheme.colorScheme.primary
            AppointmentStatus.PAST -> MaterialTheme.colorScheme.onSurfaceVariant
            AppointmentStatus.CANCELLED -> Color(0xFFB71C1C)
            AppointmentStatus.RESCHEDULED -> Color(0xFFE65100)
            AppointmentStatus.DOCTOR_CANCELLED -> Color(0xFF6A1B9A)
        }
    
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val fallbackDoctor = com.example.shedula.data.repository.MockRepository.getDoctorById(appointment.doctorId)
                    AvatarImage(
                        imageResId = fallbackDoctor?.imageResId,
                        initials = appointment.doctorInitials, 
                        size = 48, 
                        fontSize = 16
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            appointment.doctorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            appointment.doctorSpecialization,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    StatusChip(
                        text = statusText,
                        color = statusColor,
                        bgColor = statusBg
                    )
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row {
                    InfoRow(icon = Icons.Outlined.CalendarToday, label = appointment.date)
                    Spacer(Modifier.weight(1f))
                    InfoRow(icon = Icons.Outlined.AccessTime, label = appointment.time)
                }
                Spacer(Modifier.height(6.dp))
                Row {
                    InfoRow(
                        icon = Icons.Outlined.ConfirmationNumber,
                        label = "Token #${appointment.tokenNumber}"
                    )
                    Spacer(Modifier.weight(1f))
                    InfoRow(
                        icon = if (appointment.consultingType == ConsultingType.ONLINE)
                            Icons.Outlined.VideoCameraFront else Icons.Outlined.LocalHospital,
                        label = appointment.consultingType.name.lowercase().replaceFirstChar { it.uppercase() }
                    )
                }
            }
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Family Member Card
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun FamilyMemberCard(
        member: com.example.shedula.data.model.FamilyMember,
        onSelect: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onSelect),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarCircle(
                    initials = member.initials,
                    size = 48,
                    fontSize = 16,
                    backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                    textColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(member.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${member.relation} • ${member.age} yrs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Status Chip
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun StatusChip(
        text: String,
        color: Color,
        bgColor: Color,
        modifier: Modifier = Modifier
    ) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(50.dp))
                .background(bgColor)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(text = text, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Rating Bar (Interactive Star Rating)
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun RatingBar(
        rating: Int,
        onRatingChange: (Int) -> Unit,
        modifier: Modifier = Modifier,
        maxRating: Int = 5,
        starSize: Int = 40
    ) {
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in 1..maxRating) {
                val tint by animateColorAsState(
                    targetValue = if (i <= rating) Color(0xFFFFC107) else MaterialTheme.colorScheme.surfaceVariant,
                    animationSpec = tween(200), label = "star_$i"
                )
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "$i stars",
                    modifier = Modifier.size(starSize.dp).clickable { onRatingChange(i) },
                    tint = tint
                )
            }
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Info Row (icon + label)
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun InfoRow(
        icon: ImageVector,
        label: String,
        modifier: Modifier = Modifier,
        iconTint: Color = MaterialTheme.colorScheme.primary,
        textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodySmall
    ) {
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = iconTint)
            Spacer(Modifier.width(4.dp))
            Text(label, style = textStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Section Header
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun SectionHeader(
        title: String,
        modifier: Modifier = Modifier,
        actionText: String? = null,
        onAction: (() -> Unit)? = null
    ) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (actionText != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(actionText, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Empty State View
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun EmptyStateView(
        icon: ImageVector,
        title: String,
        subtitle: String,
        modifier: Modifier = Modifier,
        actionText: String? = null,
        onAction: (() -> Unit)? = null
    ) {
        Column(
            modifier = modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon, contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(20.dp))
                PrimaryButton(text = actionText, onClick = onAction, modifier = Modifier.width(200.dp))
            }
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Bottom Navigation Bar
    // ─────────────────────────────────────────────────────────────────────────────

    data class BottomNavItem(
        val label: String,
        val selectedIcon: ImageVector,
        val unselectedIcon: ImageVector,
        val route: String
    )

    @Composable
    fun BottomNavBar(
        selectedRoute: String,
        onItemSelected: (String) -> Unit
    ) {
        val items = listOf(
            BottomNavItem("Search", Icons.Filled.Search, Icons.Outlined.Search, "search_doctor"),
            BottomNavItem("Records", Icons.Filled.Description, Icons.Outlined.Description, "records"),
            BottomNavItem("Appointments", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "my_appointments"),
            BottomNavItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, "profile")
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            items.forEach { item ->
                val selected = selectedRoute == item.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onItemSelected(item.route) },
                    icon = {
                        Icon(
                            if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label
                        )
                    },
                    label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Search Bar
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun SchedulaSearchBar(
        query: String,
        onQueryChange: (String) -> Unit,
        placeholder: String = "Search doctors, specializations…",
        modifier: Modifier = Modifier
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Time Slot Chip
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun TimeSlotChip(
        time: String,
        isSelected: Boolean,
        isAvailable: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        val bg = when {
            isSelected -> MaterialTheme.colorScheme.primary
            !isAvailable -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.surface
        }
        val textColor = when {
            isSelected -> MaterialTheme.colorScheme.onPrimary
            !isAvailable -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.onSurface
        }
        val borderColor = if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outline
    
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(bg)
                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                .clickable(enabled = isAvailable, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(time, style = MaterialTheme.typography.labelMedium, color = textColor, fontWeight = FontWeight.Medium)
        }
    }
    
    // ─────────────────────────────────────────────────────────────────────────────
    // Gradient Header Box
    // ─────────────────────────────────────────────────────────────────────────────
    
    @Composable
    fun GradientHeader(
        modifier: Modifier = Modifier,
        content: @Composable BoxScope.() -> Unit
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Blue40, Teal40)
                    )
                ),
            content = content
        )
    }
