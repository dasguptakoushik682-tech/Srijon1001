package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Course
import com.example.data.CourseCategory
import com.example.data.DemoCatalog
import com.example.data.MembershipTier
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.OutlinedButtonColors
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.AccentSecondary
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioGradients
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcademyUiState

@Composable
fun HomeScreen(
    state: AcademyUiState,
    onExploreCourses: () -> Unit,
    onWatchPerformance: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenLiveClasses: () -> Unit,
    onOpenPracticeStudio: () -> Unit,
    onOpenContact: () -> Unit,
    onSelectCategory: (CourseCategory) -> Unit,
    onOpenCourse: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedFaqIndex by remember { mutableStateOf<Int?>(0) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Cinematic Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_concert),
                    contentDescription = "Guitarist performing electric guitar solo under purple stage lights",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StudioGradients.HeroOverlay)
                )
                // Top-aligned Demo Mode banner inside hero
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    DemoModeBanner(
                        previewTier = state.previewTier,
                        isSignedIn = state.isSignedIn,
                        onBannerClick = onOpenPlans
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = AccentSecondary.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, AccentNeon.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = AccentNeon,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "GUITARVERSE ACADEMY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = state.heroHeading,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 31.sp,
                                lineHeight = 36.sp
                            ),
                            color = TextPrimary
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = state.heroSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )

                        Spacer(Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GradientActionButton(
                                text = "EXPLORE COURSES",
                                onClick = onExploreCourses,
                                modifier = Modifier.weight(1.1f),
                                testTag = "hero_explore_courses"
                            )
                            OutlinedButton(
                                onClick = onWatchPerformance,
                                colors = OutlinedButtonColors,
                                border = BorderStroke(1.dp, AccentNeon),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("hero_watch_performance")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = AccentNeon,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "WATCH",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Acoustic & Electric Learning Tracks
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                SectionHeader(
                    eyebrow = "Choose Your Sound",
                    title = "Acoustic & Electric Tracks",
                    subtitle = "Structured step-by-step paths from open chords to stage-ready solos."
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TrackCard(
                        title = "Acoustic Track",
                        subtitle = "Chords, strumming, fingerstyle & tone",
                        imageRes = R.drawable.img_course_acoustic,
                        accent = AccentPrimary,
                        onClick = { onSelectCategory(CourseCategory.ACOUSTIC) },
                        modifier = Modifier.weight(1f)
                    )
                    TrackCard(
                        title = "Electric Track",
                        subtitle = "Riffs, bending, shred & studio tone",
                        imageRes = R.drawable.img_course_electric,
                        accent = AccentNeon,
                        onClick = { onSelectCategory(CourseCategory.ELECTRIC) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Musician Intro Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                onClick = onWatchPerformance
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_artist_portrait),
                        contentDescription = "Instructor studio portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, AccentNeon.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MEET THE MUSICIAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentNeon
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = state.instructorName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.instructorBio,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 3
                        )
                    }
                }
            }
        }

        // Featured Courses Horizontal Carousel
        item {
            Column(modifier = Modifier.padding(top = 24.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    SectionHeader(
                        eyebrow = "Recorded Curriculum",
                        title = "Featured Courses",
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = Color.Transparent,
                        modifier = Modifier.clickable(onClick = onExploreCourses)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            Text("All", style = MaterialTheme.typography.labelLarge, color = AccentNeon)
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "View all courses",
                                tint = AccentNeon,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.allCourses.take(4), key = { it.id }) { course ->
                        FeaturedCourseTile(
                            course = course,
                            unlocked = state.previewTier.canAccess(course.requiredTier),
                            onClick = { onOpenCourse(course) }
                        )
                    }
                }
            }
        }

        // Four Memberships Preview Strip
        item {
            Column(modifier = Modifier.padding(top = 26.dp)) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(
                        eyebrow = "Flexible Academy Access",
                        title = "Four Membership Plans",
                        subtitle = "Exact academy tiers: BASIC, STANDARD, NOBEL & SUPREME."
                    )
                }
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(DemoCatalog.membershipPlans, key = { it.tier.name }) { plan ->
                        val isSupreme = plan.tier == MembershipTier.SUPREME
                        GlassCard(
                            modifier = Modifier.width(215.dp),
                            borderBrush = if (isSupreme) {
                                StudioGradients.SupremeBorder
                            } else {
                                Brush.linearGradient(listOf(StudioOutline, AccentPrimary.copy(alpha = 0.5f)))
                            },
                            backgroundBrush = if (isSupreme) StudioGradients.SupremeSurface else StudioGradients.GlassCard,
                            onClick = onOpenPlans
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TierBadge(plan.tier)
                                if (isSupreme) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = "Supreme tier",
                                        tint = AccentGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = plan.tier.priceLabel,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isSupreme) AccentGold else TextPrimary
                            )
                            Text(
                                text = plan.tier.billingLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = plan.tier.levelLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (plan.tier.liveClassesPerWeek > 0) {
                                    "${plan.tier.liveClassesPerWeek} live classes / week"
                                } else {
                                    "Recorded courses only"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (plan.tier.liveClassesPerWeek > 0) StatusSuccess else TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Student Learning Benefits Grid + Practice Studio CTA
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                SectionHeader(
                    eyebrow = "Built For Progress",
                    title = "Studio Learning Benefits"
                )
                Spacer(Modifier.height(12.dp))
                val benefits = listOf(
                    Triple(Icons.Filled.School, "Tiered Mastery Path", "Every higher membership automatically unlocks lower-tier recorded courses."),
                    Triple(Icons.Filled.LiveTv, "Interactive Live Classes", "NOBEL gets 2/week and SUPREME gets 3/week during configured period."),
                    Triple(Icons.Filled.GraphicEq, "Built-in Practice Studio", "Interactive chord diagrams, real audio metronome, and session timer."),
                    Triple(Icons.Filled.Bolt, "Progress Sync", "Sign in with Google to save lesson completions & practice logs in Firestore.")
                )
                benefits.forEach { (icon, title, desc) ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(AccentSecondary.copy(alpha = 0.35f), CircleShape)
                                    .border(1.dp, AccentPrimary.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GradientActionButton(
                        text = "LIVE CLASSES",
                        onClick = onOpenLiveClasses,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onOpenPracticeStudio,
                        colors = OutlinedButtonColors,
                        border = BorderStroke(1.dp, AccentPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("STUDIO", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Honest Transparency Card (no invented reviews/awards)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                borderBrush = Brush.linearGradient(listOf(AccentGold.copy(alpha = 0.5f), StudioOutline))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = AccentGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Student Reviews (Pending Real Data)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "No fabricated testimonials, student counts, or awards are displayed. Publish verified student feedback from the Admin Console once your first cohort completes courses.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // FAQ Accordion
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionHeader(
                    eyebrow = "Got Questions?",
                    title = "Frequently Asked Questions"
                )
                Spacer(Modifier.height(10.dp))
                DemoCatalog.faqs.forEachIndexed { index, faq ->
                    val expanded = expandedFaqIndex == index
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentPadding = PaddingValues(14.dp),
                        onClick = { expandedFaqIndex = if (expanded) null else index }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = faq.question,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = AccentNeon
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                text = faq.answer,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = AccentNeon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "GUITARVERSE ACADEMY",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Demo Mode Build · Razorpay, video DRM, live meeting links & email delivery require external production credentials.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenContact,
                    colors = OutlinedButtonColors,
                    border = BorderStroke(1.dp, StudioOutline),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Contact Academy", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun TrackCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(155.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC080810), Color(0xF5080810))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 2)
        }
    }
}

@Composable
private fun FeaturedCourseTile(
    course: Course,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.width(235.dp),
        contentPadding = PaddingValues(0.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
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
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9080810))))
            )
            TierBadge(
                tier = course.requiredTier,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            )
            if (unlocked) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Included in preview",
                    tint = StatusSuccess,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                color = TextPrimary,
                maxLines = 2
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${course.category.label} · ${course.difficulty.label} · ${course.durationLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
