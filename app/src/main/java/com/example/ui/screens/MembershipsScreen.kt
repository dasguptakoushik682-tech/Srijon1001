package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DemoCatalog
import com.example.data.MembershipPlan
import com.example.data.MembershipTier
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentGoldSoft
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.AccentSecondary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioGradients
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcademyUiState

@Composable
fun MembershipsScreen(
    state: AcademyUiState,
    onSelectDemoTier: (MembershipTier) -> Unit,
    modifier: Modifier = Modifier
) {
    var checkoutPlan by remember { mutableStateOf<MembershipPlan?>(null) }
    var expandedPlan by remember { mutableStateOf<MembershipTier?>(MembershipTier.BASIC) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Membership Architecture",
                title = "Choose Your Tier",
                subtitle = "Exact four academy plans: BASIC, STANDARD, NOBEL & SUPREME. Higher tiers unlock all lower recorded courses."
            )
            Spacer(Modifier.height(12.dp))

            // Demo Mode Tier Preview Switcher
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.linearGradient(listOf(AccentGold.copy(alpha = 0.65f), AccentPrimary.copy(alpha = 0.55f)))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AccentGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "DEMO MODE · PREVIEW TIER SWITCHER",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Razorpay signature verification is not configured in this build. Switching tiers below previews access rules locally without charging cards or bypassing server controls.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MembershipTier.entries.forEach { tier ->
                        val selected = state.previewTier == tier
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDemoTier(tier) },
                            label = { Text(tier.displayName, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (tier == MembershipTier.SUPREME) AccentGold else AccentPrimary,
                                selectedLabelColor = if (tier == MembershipTier.SUPREME) StudioBg else TextPrimary,
                                containerColor = StudioCard,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        items(DemoCatalog.membershipPlans, key = { it.tier.name }) { plan ->
            val isSupreme = plan.tier == MembershipTier.SUPREME
            val isExpanded = expandedPlan == plan.tier
            val liveText = if (isSupreme) {
                "EXCLUSIVE: 3 Live Classes / Week · ${state.supremeLiveDuration}"
            } else {
                plan.liveAccessNote
            }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_card_${plan.tier.name.lowercase()}"),
                borderBrush = if (isSupreme) {
                    StudioGradients.SupremeBorder
                } else {
                    Brush.linearGradient(
                        listOf(
                            if (state.previewTier == plan.tier) AccentNeon else StudioOutline,
                            AccentSecondary.copy(alpha = 0.55f)
                        )
                    )
                },
                backgroundBrush = if (isSupreme) StudioGradients.SupremeSurface else StudioGradients.GlassCard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TierBadge(plan.tier)
                        if (isSupreme) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = AccentGold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, AccentGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = AccentGold, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("LIFETIME RECORDED", style = MaterialTheme.typography.labelSmall, color = AccentGoldSoft)
                                }
                            }
                        }
                    }
                    if (state.previewTier == plan.tier) {
                        Text("PREVIEWING", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = plan.tier.priceLabel,
                        style = MaterialTheme.typography.displayLarge,
                        color = if (isSupreme) AccentGold else TextPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = plan.tier.billingLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Text(
                    text = "Level: ${plan.tier.levelLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentNeon
                )
                Spacer(Modifier.height(6.dp))
                Text(plan.tagline, style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                Spacer(Modifier.height(10.dp))

                // Live class banner
                Surface(
                    color = if (plan.tier.liveClassesPerWeek > 0) Color(0xFF102A20) else Color(0xFF28131A),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (plan.tier.liveClassesPerWeek > 0) StatusSuccess else StatusError.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (plan.tier.liveClassesPerWeek > 0) Icons.Filled.LiveTv else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (plan.tier.liveClassesPerWeek > 0) StatusSuccess else StatusError,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = liveText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (plan.tier.liveClassesPerWeek > 0) StatusSuccess else Color(0xFFFCA5A5)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Benefits
                plan.benefits.forEach { b ->
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = if (isSupreme) AccentGold else AccentNeon, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(b, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Expandable full curriculum checklist
                Surface(
                    color = Color(0x33080810),
                    shape = RoundedCornerShape(10.dp),
                    onClick = { expandedPlan = if (isExpanded) null else plan.tier },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Curriculum (${plan.curriculum.size} topics)",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentNeon
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = AccentNeon
                        )
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        if (plan.includesHeader != null) {
                            Text(
                                text = plan.includesHeader,
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentGoldSoft,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        plan.curriculum.forEachIndexed { idx, topic ->
                            Text(
                                text = "${idx + 1}. $topic",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                GradientActionButton(
                    text = plan.tier.ctaLabel,
                    onClick = { checkoutPlan = plan },
                    brush = if (isSupreme) {
                        Brush.horizontalGradient(listOf(AccentPrimary, AccentGold, AccentGoldSoft))
                    } else {
                        StudioGradients.PurpleButton
                    },
                    contentColor = if (isSupreme) StudioBg else TextPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "plan_cta_${plan.tier.name.lowercase()}"
                )
            }
        }

        // Security & Payment Architecture Disclaimer
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Payment Verification Policy", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Production billing uses Razorpay server-side order creation, signature verification, and idempotent webhook processing before updating memberships. Card details are never stored. SUPREME is a one-time payment and does not auto-renew monthly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Status: Razorpay credentials not configured (Demo Mode active).",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusWarning
                )
            }
        }
    }

    checkoutPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { checkoutPlan = null },
            containerColor = StudioCard,
            title = {
                Text(
                    text = "${plan.tier.displayName} — Demo Checkout",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Price: ${plan.tier.priceLabel} ${plan.tier.billingLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (plan.tier == MembershipTier.SUPREME) AccentGold else AccentNeon
                    )
                    Text(
                        text = "Razorpay backend signature verification and webhooks are NOT configured in this build.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusWarning
                    )
                    Text(
                        text = "No real payment will be charged and no paid server access will be granted. You may switch your local Demo Mode preview to explore ${plan.tier.displayName} screens.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (plan.tier == MembershipTier.SUPREME) {
                        Text(
                            text = "Note: ${state.supremeLiveDuration}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectDemoTier(plan.tier)
                        checkoutPlan = null
                    }
                ) {
                    Text("Preview ${plan.tier.displayName} (Demo)", color = AccentNeon, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { checkoutPlan = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
