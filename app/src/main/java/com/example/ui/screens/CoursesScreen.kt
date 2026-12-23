package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Course
import com.example.data.CourseCategory
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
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

@Composable
fun CoursesScreen(
    state: AcademyUiState,
    initialCategory: CourseCategory,
    onOpenCourse: (Course) -> Unit,
    onOpenPlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(state.allCourses, selectedCategory, searchQuery) {
        state.allCourses.filter { course ->
            val matchesCat = selectedCategory == CourseCategory.ALL || course.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                course.title.lowercase().contains(q) ||
                course.description.lowercase().contains(q) ||
                course.requiredTier.displayName.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DemoModeBanner(
                previewTier = state.previewTier,
                isSignedIn = state.isSignedIn,
                onBannerClick = onOpenPlans
            )
            Spacer(Modifier.height(14.dp))
            SectionHeader(
                eyebrow = "Recorded Library",
                title = "Guitar Courses",
                subtitle = "Higher membership tiers automatically include all lower-tier recorded courses."
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search acoustic, electric, blues, sweep…", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AccentNeon) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentNeon,
                    unfocusedBorderColor = StudioOutline,
                    focusedContainerColor = StudioCard,
                    unfocusedContainerColor = StudioCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("courses_search_input")
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CourseCategory.entries) { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPrimary,
                            selectedLabelColor = TextPrimary,
                            containerColor = StudioCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = StudioOutline,
                            selectedBorderColor = AccentNeon
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No courses match your search.", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Try selecting 'All' categories or clearing the search query.", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            items(filtered, key = { it.id }) { course ->
                val unlocked = state.previewTier.canAccess(course.requiredTier)
                val completedCount = course.allLessons.count { it.id in state.completedLessonIds }
                val progress = if (course.totalLessons > 0) completedCount.toFloat() / course.totalLessons else 0f

                CourseCatalogCard(
                    course = course,
                    unlocked = unlocked,
                    completedCount = completedCount,
                    progress = progress,
                    onClick = { onOpenCourse(course) }
                )
            }
        }
    }
}

@Composable
private fun CourseCatalogCard(
    course: Course,
    unlocked: Boolean,
    completedCount: Int,
    progress: Float,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("course_card_${course.id}"),
        contentPadding = PaddingValues(0.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            Image(
                painter = painterResource(
                    id = if (course.isAcousticArt) R.drawable.img_course_acoustic else R.drawable.img_course_electric
                ),
                contentDescription = course.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0x33080810), Color(0xCC080810))))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TierBadge(course.requiredTier)
                Surface(
                    color = if (unlocked) Color(0xCC102A20) else Color(0xCC2B1D10),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (unlocked) StatusSuccess else StatusWarning)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (unlocked) StatusSuccess else StatusWarning,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (unlocked) "PREVIEW UNLOCKED" else "REQUIRES ${course.requiredTier.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) StatusSuccess else StatusWarning
                        )
                    }
                }
            }
            if (course.isCustomAdmin) {
                Surface(
                    color = AccentPrimary.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "ADMIN ADDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(14.dp)) {
            Text(course.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(course.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${course.category.label} · ${course.difficulty.label} · ${course.durationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Text(
                    text = if (course.totalLessons > 0) "$completedCount/${course.totalLessons} lessons" else "Outline",
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentNeon
                )
            }
            if (course.totalLessons > 0) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),
                    color = AccentNeon,
                    trackColor = StudioOutline
                )
            }
        }
    }
}
