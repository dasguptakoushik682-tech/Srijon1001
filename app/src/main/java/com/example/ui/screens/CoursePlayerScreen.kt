package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Course
import com.example.data.LessonItem
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.OutlinedButtonColors
import com.example.ui.components.TierBadge
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcademyUiState
import kotlinx.coroutines.delay

@Composable
fun CoursePlayerScreen(
    course: Course,
    state: AcademyUiState,
    onBack: () -> Unit,
    onToggleLessonComplete: (String, String) -> Unit,
    onOpenPlans: () -> Unit,
    onShowResourceNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val allLessons = course.allLessons
    var selectedLesson by remember(course.id) { mutableStateOf(allLessons.firstOrNull()) }
    var isPlaying by remember { mutableStateOf(false) }
    var progressValue by remember(selectedLesson?.id) { mutableFloatStateOf(0.12f) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var showFullscreenDialog by remember { mutableStateOf(false) }

    val hasTierAccess = state.previewTier.canAccess(course.requiredTier)
    val completedCount = allLessons.count { it.id in state.completedLessonIds }
    val courseProgress = if (allLessons.isNotEmpty()) completedCount.toFloat() / allLessons.size else 0f

    LaunchedEffect(isPlaying, speed, selectedLesson?.id) {
        while (isPlaying && progressValue < 1f) {
            delay(250L)
            progressValue = (progressValue + 0.012f * speed).coerceAtMost(1f)
            if (progressValue >= 1f) isPlaying = false
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Top header bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to courses",
                        tint = TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${course.category.label} · ${course.difficulty.label} · $completedCount/${allLessons.size} done",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                TierBadge(course.requiredTier, modifier = Modifier.padding(end = 12.dp))
            }
        }

        // Video Player Frame (clearly labeled Demo Player)
        item {
            val active = selectedLesson
            val unlocked = hasTierAccess || (active?.isPreview == true)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, AccentPrimary.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(
                        id = if (course.isAcousticArt) R.drawable.img_course_acoustic else R.drawable.img_course_electric
                    ),
                    contentDescription = "Demo lesson player preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x99080810), Color(0x66080810), Color(0xEE080810))
                            )
                        )
                )

                // Demo Player badge
                Surface(
                    color = Color(0xCC1B1230),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "DEMO LESSON PLAYER (No DRM Host Configured)",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (unlocked && active != null) {
                    // Center Play/Pause
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(AccentPrimary.copy(alpha = 0.9f))
                            .border(2.dp, AccentNeon, CircleShape)
                            .clickable { isPlaying = !isPlaying }
                            .testTag("player_play_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause lesson" else "Play lesson",
                            tint = TextPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    // Bottom timeline + controls
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Slider(
                            value = progressValue,
                            onValueChange = { progressValue = it },
                            colors = SliderDefaults.colors(
                                thumbColor = AccentNeon,
                                activeTrackColor = AccentNeon,
                                inactiveTrackColor = Color(0x55FFFFFF)
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${(progressValue * 100).toInt()}% · ${active.duration}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${speed}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentNeon,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { showFullscreenDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Filled.Fullscreen,
                                        contentDescription = "Fullscreen preview",
                                        tint = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Requires ${course.requiredTier.displayName} Membership",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        GradientActionButton(
                            text = "VIEW MEMBERSHIP PLANS",
                            onClick = onOpenPlans
                        )
                    }
                }
            }
        }

        // Playback speed + active lesson details + Mark Complete
        item {
            val active = selectedLesson
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                LinearProgressIndicator(
                    progress = { courseProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = StatusSuccess,
                    trackColor = StudioOutline
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Course Progress: ${(courseProgress * 100).toInt()}% completed",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusSuccess
                )

                if (active != null) {
                    Spacer(Modifier.height(12.dp))
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(active.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(active.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(10.dp))

                        // Speed selector chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { s ->
                                FilterChip(
                                    selected = speed == s,
                                    onClick = { speed = s },
                                    label = { Text("${s}x", style = MaterialTheme.typography.labelSmall) },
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
                        val isDone = active.id in state.completedLessonIds
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GradientActionButton(
                                text = if (isDone) "COMPLETED ✓" else "MARK COMPLETE",
                                onClick = { onToggleLessonComplete(active.id, course.id) },
                                modifier = Modifier.weight(1.2f),
                                testTag = "player_mark_complete"
                            )
                            val nextIdx = allLessons.indexOfFirst { it.id == active.id } + 1
                            if (nextIdx in allLessons.indices) {
                                OutlinedButton(
                                    onClick = {
                                        selectedLesson = allLessons[nextIdx]
                                        isPlaying = false
                                    },
                                    colors = OutlinedButtonColors,
                                    border = BorderStroke(1.dp, AccentNeon),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .height(50.dp)
                                ) {
                                    Text("NEXT", style = MaterialTheme.typography.labelLarge)
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = Color(0x33080810),
                            shape = RoundedCornerShape(12.dp),
                            onClick = { onShowResourceNotice("Demo resource: ${active.resourceLabel}. Connect signed storage URLs in production.") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(active.resourceLabel, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Modules & Lessons List
        if (course.modules.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                    Text("Custom Admin Course Outline", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Lessons can be uploaded once a secure video host (e.g., Mux / Cloudflare Stream / Bunny Stream) is attached.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            course.modules.forEach { module ->
                item {
                    Text(
                        text = module.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentNeon,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
                items(module.lessons, key = { it.id }) { lesson ->
                    LessonRowCard(
                        lesson = lesson,
                        selected = selectedLesson?.id == lesson.id,
                        completed = lesson.id in state.completedLessonIds,
                        unlocked = hasTierAccess || lesson.isPreview,
                        onSelect = {
                            selectedLesson = lesson
                            isPlaying = false
                        },
                        onToggleComplete = { onToggleLessonComplete(lesson.id, course.id) }
                    )
                }
            }
        }
    }

    if (showFullscreenDialog) {
        AlertDialog(
            onDismissRequest = { showFullscreenDialog = false },
            containerColor = StudioCard,
            title = { Text("Fullscreen Video Mode (Demo)", color = TextPrimary) },
            text = {
                Text(
                    "Connect a secure signed video SDK (Media3/ExoPlayer with HLS signed tokens) to enable landscape fullscreen playback for paid students.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showFullscreenDialog = false }) {
                    Text("Close", color = AccentNeon)
                }
            }
        )
    }
}

@Composable
private fun LessonRowCard(
    lesson: LessonItem,
    selected: Boolean,
    completed: Boolean,
    unlocked: Boolean,
    onSelect: () -> Unit,
    onToggleComplete: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        borderBrush = Brush.linearGradient(
            if (selected) listOf(AccentNeon, AccentPrimary) else listOf(StudioOutline, StudioOutline)
        ),
        contentPadding = PaddingValues(12.dp),
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleComplete) {
                Icon(
                    imageVector = if (completed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (completed) "Completed" else "Mark complete",
                    tint = if (completed) StatusSuccess else TextMuted
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) AccentNeon else TextPrimary
                )
                Text(
                    text = buildString {
                        append(lesson.duration)
                        if (lesson.isPreview) append(" · Free Preview")
                        if (!unlocked) append(" · Locked")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = if (unlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                contentDescription = null,
                tint = if (unlocked) AccentNeon else StatusWarning,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
