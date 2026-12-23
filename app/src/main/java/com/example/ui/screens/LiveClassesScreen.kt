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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.LiveClassItem
import com.example.data.MembershipTier
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.OutlinedButtonColors
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcademyUiState
import java.util.TimeZone

@Composable
fun LiveClassesScreen(
    state: AcademyUiState,
    onBack: () -> Unit,
    onToggleReserve: (LiveClassItem) -> Unit,
    onOpenPlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val localTz = TimeZone.getDefault().id
    val weeklyAllowance = state.previewTier.liveClassesPerWeek

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                SectionHeader(
                    eyebrow = "Interactive Coaching",
                    title = "Live Guitar Classes",
                    subtitle = "Displayed in local timezone: $localTz"
                )
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.linearGradient(
                    if (weeklyAllowance > 0) listOf(StatusSuccess, AccentNeon) else listOf(StatusError.copy(alpha = 0.7f), StudioOutline)
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (weeklyAllowance > 0) Icons.Filled.LiveTv else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (weeklyAllowance > 0) StatusSuccess else StatusError,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (weeklyAllowance > 0) {
                                "Previewing ${state.previewTier.displayName}: $weeklyAllowance Live Classes / Week"
                            } else {
                                "Live Classes Locked on ${state.previewTier.displayName}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (state.previewTier == MembershipTier.SUPREME) {
                                state.supremeLiveDuration
                            } else if (weeklyAllowance > 0) {
                                "Active while your NOBEL subscription remains active."
                            } else {
                                "Only NOBEL (2/week) and SUPREME (3/week) can reserve seats."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Security: Private meeting URLs are never exposed to unauthorized users. Meeting provider is not configured in Demo Mode.",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusWarning
                )
            }
        }

        items(state.allLiveClasses, key = { it.id }) { item ->
            val reserved = item.id in state.reservedClassIds
            val full = item.bookedSeats >= item.maxSeats && !reserved
            val eligible = state.previewTier.canAccess(item.eligibleTier) && weeklyAllowance > 0
            val seatFill = (item.bookedSeats.toFloat() / item.maxSeats.coerceAtLeast(1)).coerceIn(0f, 1f)

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.linearGradient(
                    if (item.eligibleTier == MembershipTier.SUPREME) listOf(AccentGold, AccentPrimary)
                    else listOf(StudioOutline, AccentPrimary.copy(alpha = 0.55f))
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TierBadge(item.eligibleTier)
                    Surface(
                        color = if (item.status == "CANCELLED") Color(0xFF331419) else Color(0xFF1A1633),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = item.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.status == "CANCELLED") StatusError else AccentNeon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(item.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(item.scheduledLabel, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${item.durationMinutes} min · ${item.instructor}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Groups, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${item.bookedSeats + if (reserved && !item.isCustomAdmin) 1 else 0} / ${item.maxSeats} seats",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (full) StatusError else TextSecondary
                        )
                    }
                    if (reserved) {
                        Text("SEAT RESERVED (DEMO)", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                    } else if (full) {
                        Text("CLASS FULL", style = MaterialTheme.typography.labelSmall, color = StatusError)
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { seatFill },
                    modifier = Modifier.fillMaxWidth().height(5.dp),
                    color = if (full) StatusError else AccentNeon,
                    trackColor = StudioOutline
                )
                Spacer(Modifier.height(12.dp))
                when {
                    !eligible -> {
                        OutlinedButton(
                            onClick = onOpenPlans,
                            colors = OutlinedButtonColors,
                            border = BorderStroke(1.dp, AccentGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = AccentGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("REQUIRES ${item.eligibleTier.displayName}", style = MaterialTheme.typography.labelLarge, color = AccentGold)
                        }
                    }
                    reserved -> {
                        OutlinedButton(
                            onClick = { onToggleReserve(item) },
                            colors = OutlinedButtonColors,
                            border = BorderStroke(1.dp, StatusError),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("CANCEL DEMO RESERVATION", style = MaterialTheme.typography.labelLarge, color = StatusError)
                        }
                    }
                    full -> {
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("WAITLIST / FULL", style = MaterialTheme.typography.labelLarge, color = TextMuted)
                        }
                    }
                    else -> {
                        GradientActionButton(
                            text = "RESERVE SEAT (DEMO)",
                            onClick = { onToggleReserve(item) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
