package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Course
import com.example.data.CourseCategory
import com.example.data.DemoCatalog
import com.example.data.MembershipTier
import com.example.data.SkillLevel
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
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
fun AdminConsoleScreen(
    state: AcademyUiState,
    onBack: () -> Unit,
    onToggleDemoAdmin: (Boolean) -> Unit,
    onAddCourse: (String, String, CourseCategory, SkillLevel, MembershipTier, String) -> Unit,
    onDeleteCourse: (Course) -> Unit,
    onAddLiveClass: (String, String, Int, MembershipTier, Int) -> Unit,
    onUpdateSettings: (String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Courses", "Live Classes", "Coupons", "Settings")
    var showAddCourseDialog by remember { mutableStateOf(false) }
    var showAddClassDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            SectionHeader(
                eyebrow = "Management Portal",
                title = "Admin Console",
                modifier = Modifier.weight(1f)
            )
        }

        // Security gate banner
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            borderBrush = Brush.linearGradient(
                if (state.isVerifiedAdmin) listOf(StatusSuccess, AccentNeon) else listOf(AccentGold, StudioOutline)
            ),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = if (state.isVerifiedAdmin) StatusSuccess else AccentGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (state.isVerifiedAdmin) "Verified Admin Role (Firestore)" else "Demo Admin Preview (Local Only)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.isVerifiedAdmin) StatusSuccess else AccentGold
                        )
                        Text(
                            text = if (state.isVerifiedAdmin) "Course & class writes sync directly to Firestore." else "Server writes are blocked by Firestore rules for non-admins.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                if (!state.isVerifiedAdmin) {
                    Switch(
                        checked = state.isDemoAdminPreview,
                        onCheckedChange = onToggleDemoAdmin,
                        colors = SwitchDefaults.colors(checkedTrackColor = AccentPrimary)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        ScrollableTabRow(
            selectedTabIndex = activeTab,
            containerColor = StudioBg,
            contentColor = AccentNeon,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = AccentNeon
                )
            }
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == idx) AccentNeon else TextSecondary
                        )
                    }
                )
            }
        }

        when (activeTab) {
            0 -> AdminOverviewTab(state)
            1 -> AdminCoursesTab(state, onOpenAdd = { showAddCourseDialog = true }, onDelete = onDeleteCourse)
            2 -> AdminLiveClassesTab(state, onOpenAdd = { showAddClassDialog = true })
            3 -> AdminCouponsTab()
            4 -> AdminSettingsTab(state, onUpdateSettings)
        }
    }

    if (showAddCourseDialog) {
        AddCourseDialog(
            onDismiss = { showAddCourseDialog = false },
            onCreate = { title, desc, cat, diff, tier, dur ->
                onAddCourse(title, desc, cat, diff, tier, dur)
                showAddCourseDialog = false
            }
        )
    }

    if (showAddClassDialog) {
        AddLiveClassDialog(
            onDismiss = { showAddClassDialog = false },
            onCreate = { title, sched, dur, tier, maxSeats ->
                onAddLiveClass(title, sched, dur, tier, maxSeats)
                showAddClassDialog = false
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(state: AcademyUiState) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard("Total Courses", "${state.allCourses.size}", AccentNeon, Modifier.weight(1f))
                AdminStatCard("Live Classes", "${state.allLiveClasses.size}", StatusSuccess, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard("Verified Revenue", "₹0 (Demo)", AccentGold, Modifier.weight(1f))
                AdminStatCard("Students", "Pending Live", AccentPrimary, Modifier.weight(1f))
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Production Setup Checklist", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                val items = listOf(
                    "Firebase Auth (Google Sign-In) & Firestore Rules: Configured",
                    "Razorpay Server Orders & Webhooks: Requires backend keys",
                    "Secure Video Hosting (Signed HLS URLs): Not configured",
                    "Meeting Provider (Zoom/LiveKit/Meet links): Not configured",
                    "Email Notifications (Resend/SendGrid): Not configured"
                )
                items.forEach {
                    Text("• $it", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun AdminCoursesTab(
    state: AcademyUiState,
    onOpenAdd: () -> Unit,
    onDelete: (Course) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GradientActionButton(
                text = "+ CREATE COURSE",
                onClick = onOpenAdd,
                modifier = Modifier.fillMaxWidth()
            )
            if (!state.effectiveAdminView) {
                Spacer(Modifier.height(6.dp))
                Text("Tip: Enable Demo Admin Preview above to test local creation, or sign in with the verified admin account for Firestore writes.", style = MaterialTheme.typography.labelSmall, color = StatusWarning)
            }
        }
        items(state.allCourses, key = { it.id }) { c ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TierBadge(c.requiredTier)
                            Spacer(Modifier.width(8.dp))
                            Text("${c.category.label} · ${c.durationLabel}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                    if (c.isCustomAdmin) {
                        IconButton(onClick = { onDelete(c) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete course", tint = StatusError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLiveClassesTab(state: AcademyUiState, onOpenAdd: () -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GradientActionButton(
                text = "+ SCHEDULE LIVE CLASS",
                onClick = onOpenAdd,
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(state.allLiveClasses, key = { it.id }) { item ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("${item.scheduledLabel} · ${item.durationMinutes} min · ${item.maxSeats} seats", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    TierBadge(item.eligibleTier)
                }
            }
        }
    }
}

@Composable
private fun AdminCouponsTab() {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Sample promotional codes for Razorpay checkout once backend billing is enabled.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        items(DemoCatalog.sampleCoupons, key = { it.code }) { cp ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(cp.code, style = MaterialTheme.typography.titleLarge, color = AccentGold)
                        Text("${cp.discountLabel} · ${cp.applicableTier}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Surface(
                        color = StudioBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, StudioOutline)
                    ) {
                        Text(cp.status, style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsTab(
    state: AcademyUiState,
    onUpdateSettings: (String, String, String, String, String) -> Unit
) {
    var heroHeading by remember(state.heroHeading) { mutableStateOf(state.heroHeading) }
    var heroSubtitle by remember(state.heroSubtitle) { mutableStateOf(state.heroSubtitle) }
    var instructorName by remember(state.instructorName) { mutableStateOf(state.instructorName) }
    var instructorBio by remember(state.instructorBio) { mutableStateOf(state.instructorBio) }
    var supremeDuration by remember(state.supremeLiveDuration) { mutableStateOf(state.supremeLiveDuration) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AccentNeon,
        unfocusedBorderColor = StudioOutline,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Editable Academy Settings", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = heroHeading, onValueChange = { heroHeading = it }, label = { Text("Homepage Heading") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = heroSubtitle, onValueChange = { heroSubtitle = it }, label = { Text("Homepage Subtitle") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = instructorName, onValueChange = { instructorName = it }, label = { Text("Instructor Name") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = instructorBio, onValueChange = { instructorBio = it }, label = { Text("Instructor Bio") }, minLines = 3, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = supremeDuration,
                    onValueChange = { supremeDuration = it },
                    label = { Text("SUPREME Live-Class Access Duration") },
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                GradientActionButton(
                    text = "SAVE SETTINGS PREVIEW",
                    onClick = { onUpdateSettings(heroHeading, heroSubtitle, instructorName, instructorBio, supremeDuration) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AddCourseDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, CourseCategory, SkillLevel, MembershipTier, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("3h 00m") }
    var tier by remember { mutableStateOf(MembershipTier.BASIC) }
    var category by remember { mutableStateOf(CourseCategory.ELECTRIC) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioCard,
        title = { Text("Create Course", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 3)
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration (e.g. 4h 20m)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MembershipTier.entries.forEach { t ->
                        FilterChip(
                            selected = tier == t,
                            onClick = { tier = t },
                            label = { Text(t.displayName, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentPrimary, selectedLabelColor = TextPrimary)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(CourseCategory.ACOUSTIC, CourseCategory.ELECTRIC, CourseCategory.LEAD).forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentPrimary, selectedLabelColor = TextPrimary)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(title, description, category, SkillLevel.INTERMEDIATE, tier, duration) }) {
                Text("Create", color = AccentNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun AddLiveClassDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, Int, MembershipTier, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("Fri · 7:00 PM") }
    var seats by remember { mutableStateOf("20") }
    var tier by remember { mutableStateOf(MembershipTier.NOBEL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioCard,
        title = { Text("Schedule Live Class", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Class Title") }, singleLine = true)
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Date / Time Label") }, singleLine = true)
                OutlinedTextField(value = seats, onValueChange = { seats = it.filter(Char::isDigit) }, label = { Text("Max Seats") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(MembershipTier.NOBEL, MembershipTier.SUPREME).forEach { t ->
                        FilterChip(
                            selected = tier == t,
                            onClick = { tier = t },
                            label = { Text(t.displayName) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentPrimary, selectedLabelColor = TextPrimary)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(title, schedule, 60, tier, seats.toIntOrNull() ?: 20) }) {
                Text("Schedule", color = AccentNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
