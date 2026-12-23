package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Course
import com.example.data.SkillLevel
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.OutlinedButtonColors
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.components.VerifiedSyncChip
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcademyUiState

@Composable
fun HubDashboardScreen(
    state: AcademyUiState,
    authLoading: Boolean,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onUpdateProfile: (String, String, SkillLevel, Int) -> Unit,
    onOpenLiveClasses: () -> Unit,
    onOpenPortfolio: () -> Unit,
    onOpenContact: () -> Unit,
    onOpenAdminConsole: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenCourse: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    var showProfileDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    eyebrow = "Student Portal",
                    title = "Academy Hub",
                    modifier = Modifier.weight(1f)
                )
                VerifiedSyncChip(state.isSignedIn)
            }
        }

        // Profile + Auth Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.linearGradient(
                    if (state.isSignedIn) listOf(StatusSuccess.copy(alpha = 0.7f), AccentPrimary)
                    else listOf(AccentNeon, AccentPrimary)
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_artist_portrait),
                        contentDescription = "Student avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .border(2.dp, AccentNeon, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.userDisplayName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            text = state.userEmail ?: "Not signed in (Demo Mode local session)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TierBadge(state.previewTier)
                            if (state.isVerifiedAdmin) {
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    color = AccentGold.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, AccentGold)
                                ) {
                                    Text(
                                        "VERIFIED ADMIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AccentGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    IconButton(onClick = { showProfileDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = AccentNeon)
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (!state.isSignedIn) {
                    Text(
                        text = "Sign in with Google to save lesson progress, practice sessions, class reservations, and inquiries to Firestore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    if (authLoading) {
                        Box(modifier = Modifier.fillMaxWidth().height(50.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AccentNeon, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
                        }
                    } else {
                        GradientActionButton(
                            text = "SIGN IN WITH GOOGLE",
                            onClick = onGoogleSignIn,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "hub_google_sign_in_button"
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Google Auth Active", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            colors = OutlinedButtonColors,
                            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("hub_sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = StatusError, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Out", color = StatusError, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Student Progress KPIs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniCard("Lessons Done", "${state.completedLessonIds.size}", AccentNeon, Modifier.weight(1f))
                MetricMiniCard("Practice", "${state.totalPracticeMinutes}m", StatusSuccess, Modifier.weight(1f))
                MetricMiniCard("Live Booked", "${state.reservedClassIds.size}", AccentGold, Modifier.weight(1f))
            }
        }

        // Continue Learning
        item {
            val nextCourse = state.allCourses.firstOrNull { course ->
                course.allLessons.any { it.id !in state.completedLessonIds }
            } ?: state.allCourses.firstOrNull()

            if (nextCourse != null) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenCourse(nextCourse) }
                ) {
                    Text("CONTINUE LEARNING", style = MaterialTheme.typography.labelSmall, color = AccentNeon)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(nextCourse.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${nextCourse.category.label} · ${nextCourse.durationLabel}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Resume course", tint = AccentNeon)
                    }
                }
            }
        }

        // Quick Academy Navigation Section
        item {
            Text("ACADEMY SECTIONS", style = MaterialTheme.typography.labelSmall, color = AccentNeon)
            Spacer(Modifier.height(6.dp))
            HubNavTile(
                icon = Icons.Filled.LiveTv,
                title = "Live Guitar Classes",
                subtitle = "Schedule, seat limits & NOBEL/SUPREME eligibility",
                accent = StatusSuccess,
                onClick = onOpenLiveClasses,
                testTag = "hub_nav_live_classes"
            )
            Spacer(Modifier.height(8.dp))
            HubNavTile(
                icon = Icons.Filled.LibraryMusic,
                title = "Musician Portfolio",
                subtitle = "Artist profile, acoustic/electric showcase gallery",
                accent = AccentNeon,
                onClick = onOpenPortfolio,
                testTag = "hub_nav_portfolio"
            )
            Spacer(Modifier.height(8.dp))
            HubNavTile(
                icon = Icons.Filled.ContactMail,
                title = "Contact & FAQs",
                subtitle = "Validated inquiry form & academy questions",
                accent = AccentPrimary,
                onClick = onOpenContact,
                testTag = "hub_nav_contact"
            )
            Spacer(Modifier.height(8.dp))
            HubNavTile(
                icon = Icons.Filled.AdminPanelSettings,
                title = "Admin Console",
                subtitle = if (state.isVerifiedAdmin) "Verified Admin access enabled" else "Demo Preview (Server writes require Admin role)",
                accent = AccentGold,
                onClick = onOpenAdminConsole,
                testTag = "hub_nav_admin"
            )
        }

        // Membership & Payment History Honest Status
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenPlans) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Payment History & Billing", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "No verified Razorpay transactions recorded. Configure Razorpay server orders & webhook verification to enable live billing, renewal status, upgrades, and cancellations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // In-App Notifications
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Notifications, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("IN-APP NOTIFICATIONS (Email Not Configured)", style = MaterialTheme.typography.labelSmall, color = AccentNeon)
            }
            Spacer(Modifier.height(6.dp))
            state.notifications.take(4).forEach { note ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(note.title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Text(note.timeLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(note.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileEditDialog(
            initialName = state.userDisplayName,
            initialBio = state.profile?.bio ?: "",
            initialSkill = SkillLevel.fromRaw(state.profile?.skillLevel),
            initialGoal = state.weeklyGoalMinutes,
            onDismiss = { showProfileDialog = false },
            onSave = { name, bio, skill, goal ->
                onUpdateProfile(name, bio, skill, goal)
                showProfileDialog = false
            }
        )
    }
}

@Composable
private fun MetricMiniCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
    }
}

@Composable
private fun HubNavTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accent.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ProfileEditDialog(
    initialName: String,
    initialBio: String,
    initialSkill: SkillLevel,
    initialGoal: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, SkillLevel, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var bio by remember { mutableStateOf(initialBio) }
    var skill by remember { mutableStateOf(initialSkill) }
    var goal by remember { mutableStateOf(initialGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioCard,
        title = { Text("Edit Student Profile", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentNeon,
                        unfocusedBorderColor = StudioOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Learning Bio") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentNeon,
                        unfocusedBorderColor = StudioOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it.filter(Char::isDigit) },
                    label = { Text("Weekly Goal (minutes)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentNeon,
                        unfocusedBorderColor = StudioOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SkillLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = skill == lvl,
                            onClick = { skill = lvl },
                            label = { Text(lvl.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentPrimary,
                                selectedLabelColor = TextPrimary,
                                containerColor = StudioBg,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, bio, skill, goal.toIntOrNull() ?: 180) }) {
                Text("Save", color = AccentNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
