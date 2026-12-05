package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.TutorChatMessage
import com.example.security.AppPreferencesState
import com.example.ui.theme.MyanmarBodyFontFamily
import com.example.ui.viewmodel.TutorUiState

private val QUICK_PROMPTS = listOf(
    "Vertical Recon နဲ့ Horizontal Recon ကွာခြားချက်ကို မြန်မာလို ရှင်းပြပါ",
    "JavaScript ဖိုင်တွေထဲက Similar Suffixes ဘယ်လိုရှာရမလဲ?",
    "Burp Reflector နဲ့ Param Miner (SSRF) အသုံးပြုပုံ ရှင်းပြပါ",
    "API Endpoints တွေမှာ IDOR နဲ့ Info Disclosure ဘယ်လိုစစ်ဆေးမလဲ?",
    "Bug Bounty မှာ Burnout မဖြစ်အောင် တစ်နေ့ ၉ နာရီ ဘယ်လိုလေ့လာသင့်သလဲ?"
)

@Composable
fun TutorScreen(
    messages: List<TutorChatMessage>,
    tutorState: TutorUiState,
    preferences: AppPreferencesState,
    initialPrompt: String?,
    onConsumeInitialPrompt: () -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            onSendMessage(initialPrompt)
            onConsumeInitialPrompt()
        }
    }

    LaunchedEffect(messages.size, tutorState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
        }
    }

    val isBusy = tutorState is TutorUiState.Loading || tutorState is TutorUiState.Streaming

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Header
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "Burmese Bug Bounty AI Tutor",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${preferences.authMode.label} • ${preferences.selectedModelId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("tutor_open_settings")
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "AI Key & Model Settings")
                        }
                        IconButton(
                            onClick = onClearChat,
                            enabled = !isBusy,
                            modifier = Modifier.testTag("tutor_clear_chat")
                        ) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear Chat")
                        }
                    }
                }
            }

            // Suggested Prompts
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(QUICK_PROMPTS) { prompt ->
                    AssistChip(
                        onClick = { if (!isBusy) onSendMessage(prompt) },
                        label = {
                            Text(
                                text = prompt.take(34) + if (prompt.length > 34) "…" else "",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MyanmarBodyFontFamily)
                            )
                        }
                    )
                }
            }

            // Messages
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(
                        isUser = msg.isUser,
                        text = msg.text,
                        modelLabel = msg.modelUsed
                    )
                }

                when (tutorState) {
                    is TutorUiState.Streaming -> {
                        item(key = "streaming") {
                            ChatBubble(
                                isUser = false,
                                text = tutorState.partialReply,
                                modelLabel = "${tutorState.modelLabel} (typing...)"
                            )
                        }
                    }
                    TutorUiState.Loading -> {
                        item(key = "loading") {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text(
                                    text = "မြန်မာလို ရှင်းလင်းချက် ပြင်ဆင်နေပါသည်...",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    is TutorUiState.Error -> {
                        item(key = "error") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.WarningAmber,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            text = tutorState.message,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                    TextButton(onClick = onOpenSettings) {
                                        Text("Open Gemini API Key & Model Settings")
                                    }
                                }
                            }
                        }
                    }
                    TutorUiState.Idle -> Unit
                }
            }

            // Input Row
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "မေးခွန်းမေးပါ (ဥပမာ - IDOR, JS Recon)...",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily)
                            )
                        },
                        maxLines = 4,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tutor_input_field")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val toSend = inputText.trim()
                            if (toSend.isNotEmpty() && !isBusy) {
                                inputText = ""
                                onSendMessage(toSend)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tutor_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Question",
                            tint = if (inputText.isNotBlank() && !isBusy) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    isUser: Boolean,
    text: String,
    modelLabel: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 580.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ),
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isUser && modelLabel.isNotBlank()) {
                    Text(
                        text = modelLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MyanmarBodyFontFamily),
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}
