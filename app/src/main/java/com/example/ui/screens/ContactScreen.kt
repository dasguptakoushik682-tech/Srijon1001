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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.data.DemoCatalog
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.OutlinedButtonColors
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcademyUiState

@Composable
fun ContactScreen(
    state: AcademyUiState,
    onBack: () -> Unit,
    onSubmitContact: (String, String, String, String, () -> Unit) -> Unit,
    onShowNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var name by remember { mutableStateOf(if (state.isSignedIn) state.userDisplayName else "") }
    var email by remember { mutableStateOf(state.userEmail ?: "") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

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
                    eyebrow = "Support & Booking",
                    title = "Contact Academy"
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentNeon,
                    unfocusedBorderColor = StudioOutline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
                Text("Send a Message", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (state.isSignedIn) "Submissions save directly to Firestore under your account."
                    else "Sign in with Google to save inquiries to Firestore, or validate locally in Demo Mode.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, minLines = 3, maxLines = 5, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                GradientActionButton(
                    text = "SEND MESSAGE",
                    onClick = {
                        onSubmitContact(name, email, subject, message) {
                            subject = ""
                            message = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = AccentGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Direct Contact Channels (Unconfigured)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "No musician phone number, WhatsApp ID, or email address has been invented. Add verified studio details in Website Settings before publishing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onShowNotice("WhatsApp contact number is not configured yet in Admin Settings.") },
                    colors = OutlinedButtonColors,
                    border = BorderStroke(1.dp, StatusSuccess),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("WhatsApp (Add Number in Settings)", style = MaterialTheme.typography.labelLarge, color = StatusSuccess)
                }
            }
        }

        item {
            Text("QUICK FAQS", style = MaterialTheme.typography.labelSmall, color = AccentNeon)
            Spacer(Modifier.height(6.dp))
            DemoCatalog.faqs.take(3).forEach { faq ->
                Surface(
                    color = StudioBg,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    GlassCard(contentPadding = PaddingValues(12.dp)) {
                        Text(faq.question, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(faq.answer, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Email provider delivery is unavailable until configured on your backend.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}
