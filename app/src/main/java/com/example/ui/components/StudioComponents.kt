package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MembershipTier
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.AccentSecondary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioGradients
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderBrush: Brush = Brush.linearGradient(listOf(StudioOutline, AccentSecondary.copy(alpha = 0.45f))),
    backgroundBrush: Brush = StudioGradients.GlassCard,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val mod = modifier
        .clip(shape)
        .background(backgroundBrush, shape)
        .border(1.dp, borderBrush, shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = mod.padding(contentPadding),
        content = content
    )
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    brush: Brush = StudioGradients.PurpleButton,
    contentColor: Color = TextPrimary,
    testTag: String = ""
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(shape)
            .background(brush, shape)
            .clickable(onClick = onClick)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TierBadge(
    tier: MembershipTier,
    modifier: Modifier = Modifier
) {
    val (bg, fg, border) = when (tier) {
        MembershipTier.BASIC -> Triple(Color(0xFF1F2937), TextPrimary, Color(0xFF4B5563))
        MembershipTier.STANDARD -> Triple(Color(0xFF211A3D), AccentNeon, AccentPrimary)
        MembershipTier.NOBEL -> Triple(Color(0xFF2F174B), Color(0xFFE9B9FF), AccentNeon)
        MembershipTier.SUPREME -> Triple(Color(0xFF2D2212), AccentGold, AccentGold)
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = tier.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DemoModeBanner(
    previewTier: MembershipTier,
    isSignedIn: Boolean,
    modifier: Modifier = Modifier,
    onBannerClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onBannerClick),
        color = Color(0xFF1D1333),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AccentNeon.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(AccentGold, CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSignedIn) {
                        "DEMO MODE · Cloud Sync Active · Preview: ${previewTier.displayName}"
                    } else {
                        "DEMO MODE · Payments & Live Links Disabled · Preview: ${previewTier.displayName}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
            Text(
                text = "SWITCH",
                style = MaterialTheme.typography.labelSmall,
                color = AccentNeon,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FeedbackBanner(
    statusMessage: String?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val message = errorMessage ?: statusMessage ?: return
    val isError = errorMessage != null
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        color = if (isError) Color(0xFF2B1218) else Color(0xFF11261E),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isError) StatusError else StatusSuccess)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) Icons.Filled.WarningAmber else Icons.Filled.Info,
                contentDescription = null,
                tint = if (isError) StatusError else StatusSuccess,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss message",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = AccentNeon,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun VerifiedSyncChip(isSignedIn: Boolean) {
    Surface(
        color = if (isSignedIn) Color(0xFF102A20) else StudioCard,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (isSignedIn) StatusSuccess else StudioOutline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = if (isSignedIn) StatusSuccess else TextSecondary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (isSignedIn) "Firestore Synced" else "Local Demo",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSignedIn) StatusSuccess else TextSecondary
            )
        }
    }
}

val OutlinedButtonColors
    @Composable get() = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
