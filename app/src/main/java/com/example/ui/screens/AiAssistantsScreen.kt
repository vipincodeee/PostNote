package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Campaign
import com.example.data.Client
import com.example.data.Idea
import com.example.data.Post
import com.example.data.WorkspaceRole
import com.example.ui.ai.AiCopilotViewModel
import com.example.ui.ai.CopilotUiState
import com.example.ui.theme.LocalPostNoteColors

@Composable
fun AiAssistantsScreen(
    aiViewModel: AiCopilotViewModel,
    clients: List<Client>,
    posts: List<Post>,
    campaigns: List<Campaign>,
    ideas: List<Idea>,
    myRole: WorkspaceRole,
    onBack: () -> Unit,
    onCreatePostFromDraft: (title: String, caption: String) -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    val context = LocalContext.current
    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val uiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    var promptInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember(clients) {
        val firstClient = clients.firstOrNull()?.name ?: "our studio clients"
        listOf(
            "Audit my upcoming queue and highlight any gaps",
            "Write 3 high-converting Instagram captions for $firstClient",
            "Turn our saved Ideas Bank concepts into weekly hooks",
            "Suggest a 5-day campaign launch schedule"
        )
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val isBusy = uiState is CopilotUiState.Loading || uiState is CopilotUiState.Streaming

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        SubScreenTopBar(
            title = "PostNote AI Copilot",
            subtitle = "Gemini workspace strategist • Live context",
            onBack = onBack,
            trailing = {
                if (messages.isNotEmpty()) {
                    IconButton(onClick = { aiViewModel.clearConversation() }) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear chat")
                    }
                }
            }
        )

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ext.terracotta)
                                Text("Studio-Aware Gemini Copilot", style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                "Ask for captions, content calendars, campaign hooks, or a real-time audit of your ${clients.size} clients and ${posts.size} queued posts.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.mutedText
                            )
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickPrompts) { qp ->
                            AssistChip(
                                onClick = {
                                    aiViewModel.sendPrompt(qp, clients, posts, campaigns, ideas)
                                },
                                label = { Text(qp, maxLines = 1) }
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Surface(
                    color = if (msg.isUser) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                    border = if (msg.isUser) null else BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (msg.isUser) "You" else "PostNote Copilot",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (msg.isUser) MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f) else ext.terracotta
                        )
                        if (msg.text.isBlank() && msg.isStreaming) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text("Drafting with workspace context...", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                            }
                        } else {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (!msg.isUser && !msg.isStreaming && msg.text.isNotBlank()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("PostNote Draft", msg.text))
                                        onToast("Copied draft to clipboard")
                                    },
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Copy")
                                }
                                if (myRole.canEdit()) {
                                    OutlinedButton(
                                        onClick = {
                                            val firstLine = msg.text.lines().firstOrNull { it.isNotBlank() }
                                                ?.replace(Regex("^[#*\\-\\s]+"), "")
                                                ?.take(80)
                                                ?: "AI Studio Draft"
                                            onCreatePostFromDraft(firstLine, msg.text)
                                        },
                                        shape = CircleShape
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Use as Post")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (uiState is CopilotUiState.Error) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = (uiState as CopilotUiState.Error).message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = { Text("Ask Copilot to draft, audit, or plan...") },
                    maxLines = 3,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("ai_prompt_input")
                )
                Surface(
                    color = if (promptInput.isNotBlank() && !isBusy) ext.terracotta else ext.subtleSurface,
                    shape = CircleShape
                ) {
                    IconButton(
                        enabled = promptInput.isNotBlank() && !isBusy,
                        onClick = {
                            val toSend = promptInput
                            promptInput = ""
                            aiViewModel.sendPrompt(toSend, clients, posts, campaigns, ideas)
                        },
                        modifier = Modifier.size(48.dp).testTag("ai_send_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send prompt",
                                tint = if (promptInput.isNotBlank()) MaterialTheme.colorScheme.onPrimary else ext.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}
