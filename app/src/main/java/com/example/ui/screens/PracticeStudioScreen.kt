package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DemoCatalog
import com.example.ui.components.ChordDiagramCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.OutlinedButtonColors
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedSyncChip
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcademyUiState

@Composable
fun PracticeStudioScreen(
    state: AcademyUiState,
    onBpmChange: (Int) -> Unit,
    onBeatsChange: (Int) -> Unit,
    onToggleMetronome: () -> Unit,
    onFocusChange: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSaveSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Chords", "Metronome", "Timer & Logs")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    eyebrow = "Interactive Toolkit",
                    title = "Practice Studio",
                    modifier = Modifier.weight(1f)
                )
                VerifiedSyncChip(state.isSignedIn)
            }
        }

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = StudioBg,
            contentColor = AccentNeon,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = AccentNeon
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = activeTab == index,
                    onClick = { activeTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == index) AccentNeon else TextSecondary
                        )
                    }
                )
            }
        }

        when (activeTab) {
            0 -> ChordLibraryTab()
            1 -> MetronomeTab(state, onBpmChange, onBeatsChange, onToggleMetronome)
            2 -> TimerAndHistoryTab(state, onFocusChange, onToggleTimer, onResetTimer, onSaveSession)
        }
    }
}

@Composable
private fun ChordLibraryTab() {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Major", "Minor", "Barre", "Power", "7th")
    val chords = remember(selectedCategory) {
        if (selectedCategory == "All") DemoCatalog.chords
        else DemoCatalog.chords.filter { it.category == selectedCategory }
    }
    var selectedChord by remember(chords) { mutableStateOf(chords.firstOrNull()) }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPrimary,
                            selectedLabelColor = TextPrimary,
                            containerColor = StudioCard,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        item {
            selectedChord?.let { chord ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderBrush = Brush.linearGradient(listOf(AccentNeon, AccentPrimary))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(chord.name, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Surface(
                            color = AccentPrimary.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, AccentNeon)
                        ) {
                            Text(
                                text = chord.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentNeon,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    ChordDiagramCanvas(chord = chord)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Frets (E-A-D-G-B-e): ${chord.frets.joinToString(" · ") { if (it < 0) "X" else it.toString() }}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = AccentGold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(chord.instructions, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        item {
            Text("SELECT A CHORD", style = MaterialTheme.typography.labelSmall, color = AccentNeon)
            Spacer(Modifier.height(6.dp))
            chords.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { chord ->
                        val active = selectedChord?.name == chord.name
                        Surface(
                            color = if (active) AccentPrimary else StudioCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (active) AccentNeon else StudioOutline),
                            onClick = { selectedChord = chord },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = chord.name.replace(" Major", "").replace(" Minor", "m"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun MetronomeTab(
    state: AcademyUiState,
    onBpmChange: (Int) -> Unit,
    onBeatsChange: (Int) -> Unit,
    onToggleMetronome: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.linearGradient(
                    if (state.metronomePlaying) listOf(AccentNeon, AccentGold) else listOf(StudioOutline, AccentPrimary)
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("SYNTHESIZED AUDIO METRONOME", style = MaterialTheme.typography.labelSmall, color = AccentNeon)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "${state.bpm}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 62.sp
                        ),
                        color = if (state.metronomePlaying) AccentNeon else TextPrimary
                    )
                    Text("BPM", style = MaterialTheme.typography.labelLarge, color = TextSecondary)

                    Spacer(Modifier.height(20.dp))

                    // Animated Beat Indicator Dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(state.beatsPerMeasure) { idx ->
                            val active = state.metronomePlaying && state.currentBeat == idx
                            val isAccent = idx == 0
                            val bg by animateColorAsState(
                                targetValue = when {
                                    active && isAccent -> AccentGold
                                    active -> AccentNeon
                                    else -> Color(0xFF28243E)
                                },
                                label = "beat_dot"
                            )
                            Box(
                                modifier = Modifier
                                    .size(if (isAccent) 28.dp else 22.dp)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .border(1.5.dp, if (active) TextPrimary else StudioOutline, CircleShape)
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    // BPM +/- & Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { onBpmChange(state.bpm - 5) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease BPM", tint = TextPrimary)
                        }
                        Slider(
                            value = state.bpm.toFloat(),
                            onValueChange = { onBpmChange(it.toInt()) },
                            valueRange = 40f..220f,
                            colors = SliderDefaults.colors(
                                thumbColor = AccentNeon,
                                activeTrackColor = AccentPrimary,
                                inactiveTrackColor = StudioOutline
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onBpmChange(state.bpm + 5) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase BPM", tint = TextPrimary)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Time signature options
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(3 to "3/4", 4 to "4/4", 6 to "6/8").forEach { (beats, label) ->
                            FilterChip(
                                selected = state.beatsPerMeasure == beats,
                                onClick = { onBeatsChange(beats) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentPrimary,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = StudioCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    GradientActionButton(
                        text = if (state.metronomePlaying) "STOP METRONOME" else "START METRONOME",
                        onClick = onToggleMetronome,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "metronome_toggle_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun TimerAndHistoryTab(
    state: AcademyUiState,
    onFocusChange: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSaveSession: (String) -> Unit
) {
    var notes by remember { mutableStateOf("") }
    val focusAreas = listOf("Chords & Rhythm", "Pentatonic Speed", "Fingerpicking", "Bending & Vibrato", "Ear Training")
    val minutes = state.timerElapsedSeconds / 60
    val seconds = state.timerElapsedSeconds % 60
    val formatted = "%02d:%02d".format(minutes, seconds)
    val goalProgress = (state.totalPracticeMinutes.toFloat() / state.weeklyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("PRACTICE TIMER", style = MaterialTheme.typography.labelSmall, color = AccentNeon)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 54.sp
                        ),
                        color = if (state.timerRunning) AccentGold else TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(focusAreas) { f ->
                            FilterChip(
                                selected = state.timerFocusArea == f,
                                onClick = { onFocusChange(f) },
                                label = { Text(f, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentPrimary,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = StudioCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = { Text("Optional session notes…", color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentNeon,
                            unfocusedBorderColor = StudioOutline,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GradientActionButton(
                            text = if (state.timerRunning) "PAUSE" else "START",
                            onClick = onToggleTimer,
                            modifier = Modifier.weight(1f),
                            testTag = "timer_toggle_button"
                        )
                        OutlinedButton(
                            onClick = onResetTimer,
                            colors = OutlinedButtonColors,
                            border = BorderStroke(1.dp, StudioOutline),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reset timer")
                        }
                        OutlinedButton(
                            onClick = {
                                onSaveSession(notes)
                                notes = ""
                            },
                            colors = OutlinedButtonColors,
                            border = BorderStroke(1.dp, StatusSuccess),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = "Save session", tint = StatusSuccess)
                        }
                    }
                }
            }
        }

        // Weekly goal bar
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Weekly Goal Progress", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${state.totalPracticeMinutes} / ${state.weeklyGoalMinutes} min",
                        style = MaterialTheme.typography.labelLarge,
                        color = AccentNeon
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { goalProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = StatusSuccess,
                    trackColor = StudioOutline
                )
            }
        }

        item {
            Text("PRACTICE HISTORY", style = MaterialTheme.typography.labelSmall, color = AccentNeon)
        }

        items(state.allPracticeSessions, key = { it.id }) { session ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(session.focusArea, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        if (session.notes.isNotBlank()) {
                            Text(session.notes, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (session.syncedToCloud) {
                                Icon(Icons.Filled.CloudDone, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                "${session.bpm} BPM · ${session.timestampLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (session.syncedToCloud) StatusSuccess else TextMuted
                            )
                        }
                    }
                    Text(
                        text = "${(session.durationSeconds / 60).coerceAtLeast(1)} min",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AccentGold
                    )
                }
            }
        }
    }
}
