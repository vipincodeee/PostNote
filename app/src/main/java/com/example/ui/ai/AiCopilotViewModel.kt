package com.example.ui.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Campaign
import com.example.data.Client
import com.example.data.Idea
import com.example.data.Post
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "AiCopilotViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class CopilotMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface CopilotUiState {
    data object Idle : CopilotUiState
    data object Loading : CopilotUiState
    data class Streaming(val partialText: String) : CopilotUiState
    data object Ready : CopilotUiState
    data class Error(val message: String) : CopilotUiState
}

class AiCopilotViewModel : ViewModel() {

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        systemSummary: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content {
            text(
                "You are PostNote Studio Copilot, an editorial social strategist and copywriter. " +
                    "Write crisp, ready-to-publish captions, campaign ideas, and queue audits tailored to the user's real studio workspace below.\n\n" +
                    systemSummary
            )
        }
    )

    // Lazy default models (system instruction updated dynamically per request with live studio snapshot)
    private val defaultPrimaryModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, "Workspace context ready.")
    }
    private val defaultFallbackModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, "Workspace context ready.")
    }

    private val _messages = MutableStateFlow<List<CopilotMessage>>(emptyList())
    val messages: StateFlow<List<CopilotMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<CopilotUiState>(CopilotUiState.Idle)
    val uiState: StateFlow<CopilotUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun sendPrompt(
        prompt: String,
        clients: List<Client>,
        posts: List<Post>,
        campaigns: List<Campaign>,
        ideas: List<Idea>
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank()) return
        if (_uiState.value is CopilotUiState.Loading || _uiState.value is CopilotUiState.Streaming) return

        val contextSnapshot = buildStudioSnapshot(clients, posts, campaigns, ideas)
        val priorHistory: List<Content> = _messages.value
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .takeLast(12)
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val userMsg = CopilotMessage(isUser = true, text = cleanPrompt)
        val assistantMsgId = UUID.randomUUID().toString()
        _messages.value = _messages.value + userMsg + CopilotMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _uiState.value = CopilotUiState.Loading

        val primary = if (clients.isEmpty() && posts.isEmpty()) defaultPrimaryModel
        else buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, contextSnapshot)
        val fallback = if (clients.isEmpty() && posts.isEmpty()) defaultFallbackModel
        else buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, contextSnapshot)

        viewModelScope.launch {
            try {
                val fullReply = runWithFallback(primary, fallback) { model ->
                    val chat = model.startChat(history = priorHistory)
                    val acc = StringBuilder()
                    chat.sendMessageStream(cleanPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            acc.append(delta)
                            val updated = acc.toString()
                            _uiState.value = CopilotUiState.Streaming(updated)
                            updateAssistantMessage(assistantMsgId, updated, streaming = true)
                        }
                    }
                    acc.toString()
                }
                if (fullReply.isNotBlank()) {
                    updateAssistantMessage(assistantMsgId, fullReply, streaming = false)
                    _uiState.value = CopilotUiState.Ready
                } else {
                    removeMessage(assistantMsgId)
                    _uiState.value = CopilotUiState.Error("Gemini returned an empty response. Try rephrasing.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Copilot timed out after fallback", e)
                removeMessage(assistantMsgId)
                _uiState.value = CopilotUiState.Error("Request timed out across primary and fallback models. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Copilot request failed", e)
                removeMessage(assistantMsgId)
                _uiState.value = CopilotUiState.Error(e.localizedMessage ?: "Unable to reach PostNote AI Copilot.")
            }
        }
    }

    fun clearConversation() {
        _messages.value = emptyList()
        _uiState.value = CopilotUiState.Idle
    }

    private fun updateAssistantMessage(id: String, text: String, streaming: Boolean) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == id) msg.copy(text = text, isStreaming = streaming) else msg
        }
    }

    private fun removeMessage(id: String) {
        _messages.value = _messages.value.filterNot { it.id == id }
    }

    private fun buildStudioSnapshot(
        clients: List<Client>,
        posts: List<Post>,
        campaigns: List<Campaign>,
        ideas: List<Idea>
    ): String {
        val clientSummary = clients.take(15).joinToString("; ") { "${it.name} (${it.handle})" }
        val postSummary = posts.take(20).joinToString("\n") {
            "- [${it.date}] ${it.clientName} | ${it.platform} | ${it.status} | ${it.title}"
        }
        val campaignSummary = campaigns.take(10).joinToString("; ") { "${it.name} (${it.clientName ?: "All"})" }
        val ideaSummary = ideas.take(10).joinToString("; ") { "${it.title} (${it.clientName})" }
        return """
            Clients: $clientSummary
            Campaigns: $campaignSummary
            Recent/Upcoming Posts:
            $postSummary
            Saved Ideas: $ideaSummary
        """.trimIndent()
    }
}
