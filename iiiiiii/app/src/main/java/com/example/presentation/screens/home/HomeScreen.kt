package com.example.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CaseStatus
import com.example.presentation.components.CaseCard
import com.example.presentation.components.StatCard
import com.example.presentation.viewmodel.AuthViewModel
import com.example.presentation.viewmodel.MatchViewModel
import com.example.presentation.viewmodel.MissingPersonViewModel
import com.example.presentation.viewmodel.SightingViewModel
import com.example.ui.theme.OnPrimaryPurpleContainer
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.PrimaryPurpleContainer
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.StatusInvestigation
import com.example.ui.theme.StatusPotentialMatch
import com.example.ui.theme.StatusReported
import com.example.ui.theme.StatusResolved

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    missingPersonViewModel: MissingPersonViewModel,
    sightingViewModel: SightingViewModel,
    matchViewModel: MatchViewModel,
    onNavigateToReportPerson: () -> Unit,
    onNavigateToReportSighting: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToMatches: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAgeProgression: () -> Unit,
    onCaseClick: (String) -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val cases by missingPersonViewModel.cases.collectAsState()
    val sightings by sightingViewModel.sightings.collectAsState()
    val matches by matchViewModel.matches.collectAsState()

    val activeCasesCount = cases.count { it.status != CaseStatus.RESOLVED }
    val resolvedCasesCount = cases.count { it.status == CaseStatus.RESOLVED }
    val potentialMatchesCount = matches.size

    val userName = currentUser?.name?.takeIf { it.isNotBlank() } ?: "User"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Section (Professional Polish)
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ReConnect AI",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Community Trust Engine",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF49454F)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    com.example.presentation.components.ThemeToggleButton()

                    IconButton(
                        onClick = onNavigateToNotifications,
                        modifier = Modifier.testTag("home_notif_button")
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Indicator dot
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFB3261E))
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }

                    val userInitials = userName.split(" ")
                        .mapNotNull { it.firstOrNull()?.toString() }
                        .take(2)
                        .joinToString("")
                        .ifEmpty { "U" }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryPurpleContainer)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userInitials,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnPrimaryPurpleContainer
                        )
                    }
                }
            }
        }

        // Welcome Hero Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryPurpleContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Hello, $userName",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OnPrimaryPurpleContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Together, we can bring them home.",
                        fontSize = 14.sp,
                        color = Color(0xFF49454F)
                    )
                }
            }
        }

        // Geo-Alert Smart Banner ("Missing Person Near You")
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StatusReported.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(StatusReported.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = StatusReported,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Geo-Alert: Near You (3.5 km)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusReported
                            )
                        }
                        Text(
                            text = "Aarav Kumar (14 yrs) last seen in T. Nagar. Please keep a look out.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = { onCaseClick("case_aarav_001") },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusReported),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("View", fontSize = 11.sp)
                    }
                }
            }
        }

        // Statistics Grid (2x2)
        item {
            Text(
                text = "Live Dashboard Overview",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Active Cases",
                    count = activeCasesCount.toString(),
                    subtitle = "+2 today",
                    icon = Icons.Default.Warning,
                    iconBgColor = StatusReported.copy(alpha = 0.15f),
                    iconColor = StatusReported,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Matches",
                    count = potentialMatchesCount.toString().padStart(2, '0'),
                    subtitle = "92% high",
                    icon = Icons.Default.Face,
                    iconBgColor = SecondaryCyan.copy(alpha = 0.15f),
                    iconColor = SecondaryCyan,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "AI Matches",
                    count = potentialMatchesCount.toString(),
                    icon = Icons.Default.Face,
                    iconBgColor = StatusPotentialMatch.copy(alpha = 0.15f),
                    iconColor = StatusPotentialMatch,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Resolved",
                    count = resolvedCasesCount.toString(),
                    icon = Icons.Default.CheckCircle,
                    iconBgColor = StatusResolved.copy(alpha = 0.15f),
                    iconColor = StatusResolved,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Action Buttons
        item {
            Text(
                text = "Quick Actions",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    title = "Report Person",
                    icon = Icons.Default.Add,
                    color = PrimaryBlue,
                    onClick = onNavigateToReportPerson,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    title = "Report Sighting",
                    icon = Icons.Default.Visibility,
                    color = SecondaryCyan,
                    onClick = onNavigateToReportSighting,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    title = "Find Person",
                    icon = Icons.Default.Search,
                    color = StatusInvestigation,
                    onClick = onNavigateToSearch,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    title = "Age Demo",
                    icon = Icons.Default.AutoAwesome,
                    color = StatusPotentialMatch,
                    onClick = onNavigateToAgeProgression,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recent Missing Cases
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Missing Cases",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "View All (${cases.size})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryBlue,
                    modifier = Modifier.clickable { onNavigateToSearch() }
                )
            }
        }

        items(cases.take(4)) { person ->
            CaseCard(
                person = person,
                onClick = { onCaseClick(person.id) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
