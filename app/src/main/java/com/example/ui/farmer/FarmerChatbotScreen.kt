package com.example.ui.farmer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CategoryKey
import com.example.data.ChatMessage
import com.example.data.LocalizedStrings
import com.example.ui.components.openOfficialUrl
import com.example.ui.components.paletteFor
import com.example.ui.components.rememberVoiceInputLauncher
import com.example.ui.theme.GlobalError
import com.example.viewmodel.ChatUiState

/** Screen 6 — Farmer AI Chatbot (Gemini Krishi Assistant — Green Zone) */
@Composable
fun FarmerChatbotScreen(
    language: AppLanguage,
    messages: List<ChatMessage>,
    chatUiState: ChatUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onSendMessage: (String) -> Unit
) {
    val palette = paletteFor(CategoryKey.FARMER)
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val launchVoice = rememberVoiceInputLauncher(language) { spoken -> draft = spoken }

    val farmerMessages = remember(messages) { messages.filter { it.category == CategoryKey.FARMER.key } }
    val suggestions = listOf(
        "How do I apply for drip irrigation subsidy?",
        "PM-KISAN documents needed?",
        "Crop insurance claim process?"
    )

    LaunchedEffect(farmerMessages.size, chatUiState.streamingText) {
        val total = farmerMessages.size + if (chatUiState.isStreaming) 1 else 0
        if (total > 0) listState.animateScrollToItem(total)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("farmer_chatbot_screen")
    ) {
        // Header with Language Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Gemini Krishi Assistant", style = MaterialTheme.typography.titleMedium, color = palette.onBg)
                Text("GEMINI AI • VERIFIED SCHEMES", style = MaterialTheme.typography.labelSmall, color = palette.accent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val active = lang == language
                    Surface(
                        onClick = { onLanguageChange(lang) },
                        shape = CircleShape,
                        color = if (active) palette.accent else palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = lang.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) palette.onAccent else palette.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Namaskara! Ask me in English, ಕನ್ನಡ, or हिन्दी about crop subsidies, drip irrigation, seeds, or crop insurance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onSurface
                        )
                    }
                }
            }

            items(farmerMessages, key = { it.docId.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                val isUser = msg.role == "user"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUser) palette.accent else palette.surfaceHigh,
                        border = if (isUser) null else BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) palette.onAccent else palette.onSurface
                            )
                            if (!isUser && msg.sourceDomain.isNotBlank()) {
                                Surface(
                                    onClick = { if (msg.sourceUrl.isNotBlank()) openOfficialUrl(context, msg.sourceUrl) },
                                    shape = CircleShape,
                                    color = palette.bg,
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "Source: ${msg.sourceDomain} →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (chatUiState.isStreaming) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceHigh,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (chatUiState.streamingText.isBlank()) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = palette.accent, strokeWidth = 2.dp)
                                Text("Checking verified farming schemes...", style = MaterialTheme.typography.bodyMedium, color = palette.muted)
                            } else {
                                Text(chatUiState.streamingText, style = MaterialTheme.typography.bodyMedium, color = palette.onSurface)
                            }
                        }
                    }
                }
            }

            chatUiState.error?.let { err ->
                item {
                    Surface(
                        color = GlobalError.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GlobalError.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(err, style = MaterialTheme.typography.bodyMedium, color = GlobalError, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }

        // Suggested Prompts
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(LocalizedStrings.suggestedQuestionsTitle(language), style = MaterialTheme.typography.labelSmall, color = palette.muted)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(suggestions) { prompt ->
                    Surface(
                        onClick = { onSendMessage(prompt) },
                        shape = CircleShape,
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.32f)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Input bar with Voice & Send
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = launchVoice, modifier = Modifier.testTag("farmer_chat_voice_btn")) {
                Icon(Icons.Rounded.Mic, contentDescription = "Voice input", tint = palette.accent)
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(LocalizedStrings.askPlaceholder(language)) },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.bg,
                    unfocusedContainerColor = palette.bg,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.accent.copy(alpha = 0.25f),
                    focusedTextColor = palette.onSurface,
                    unfocusedTextColor = palette.onSurface
                ),
                modifier = Modifier.weight(1f).testTag("farmer_chat_input")
            )
            Spacer(Modifier.width(2.dp))
            Surface(
                onClick = {
                    val q = draft.trim()
                    if (q.isNotEmpty()) {
                        draft = ""
                        onSendMessage(q)
                    }
                },
                shape = CircleShape,
                color = palette.accent,
                modifier = Modifier.size(48.dp).testTag("farmer_chat_send_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = palette.onAccent, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
