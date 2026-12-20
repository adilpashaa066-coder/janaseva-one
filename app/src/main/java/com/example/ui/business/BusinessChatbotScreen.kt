package com.example.ui.business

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

/** Screen 14 — Business AI Chatbot (Gemini MSME Advisor — Electric Blue Theme) */
@Composable
fun BusinessChatbotScreen(
    language: AppLanguage,
    messages: List<ChatMessage>,
    chatUiState: ChatUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onSendMessage: (String) -> Unit
) {
    val palette = paletteFor(CategoryKey.BUSINESS)
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val launchVoice = rememberVoiceInputLauncher(language) { spoken -> draft = spoken }

    val businessMessages = remember(messages) { messages.filter { it.category == CategoryKey.BUSINESS.key } }
    val suggestions = listOf(
        "Is Udyam MSME registration free?",
        "PMEGP subsidy eligibility?",
        "Startup India Seed Fund steps?"
    )

    LaunchedEffect(businessMessages.size, chatUiState.streamingText) {
        val total = businessMessages.size + if (chatUiState.isStreaming) 1 else 0
        if (total > 0) listState.animateScrollToItem(total)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("business_chatbot_screen")
    ) {
        // HUD AI Header Bar
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Gemini MSME Advisor", style = MaterialTheme.typography.titleMedium, color = palette.onBg)
                    Text("LIVE SCHEME ANALYSIS • EN / KN / HI", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val active = lang == language
                        Surface(
                            onClick = { onLanguageChange(lang) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) palette.accent else palette.bg,
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f)),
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
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.36f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Welcome to Gemini MSME Advisor. Ask about Udyam registration, PM MUDRA, PMEGP subsidies, or DPIIT Startup India recognition in English, ಕನ್ನಡ, or हिन्दी.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onSurface
                        )
                    }
                }
            }

            items(businessMessages, key = { it.docId.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                val isUser = msg.role == "user"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUser) palette.accent else palette.surfaceHigh,
                        border = if (isUser) null else BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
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
                                    shape = RoundedCornerShape(6.dp),
                                    color = palette.bg,
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.42f))
                                ) {
                                    Text(
                                        text = "OFFICIAL: ${msg.sourceDomain} →",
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
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surfaceHigh,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (chatUiState.streamingText.isBlank()) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = palette.accent, strokeWidth = 2.dp)
                                Text("Checking verified MSME portals...", style = MaterialTheme.typography.bodyMedium, color = palette.muted)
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
                        shape = RoundedCornerShape(8.dp),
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
                        shape = RoundedCornerShape(6.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.36f)),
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

        // Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = launchVoice, modifier = Modifier.testTag("business_chat_voice_btn")) {
                Icon(Icons.Rounded.Mic, contentDescription = "Voice input", tint = palette.accent)
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(LocalizedStrings.askPlaceholder(language)) },
                maxLines = 3,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.bg,
                    unfocusedContainerColor = palette.bg,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.accent.copy(alpha = 0.25f),
                    focusedTextColor = palette.onSurface,
                    unfocusedTextColor = palette.onSurface
                ),
                modifier = Modifier.weight(1f).testTag("business_chat_input")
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
                shape = RoundedCornerShape(8.dp),
                color = palette.accent,
                modifier = Modifier.size(48.dp).testTag("business_chat_send_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = palette.onAccent, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
