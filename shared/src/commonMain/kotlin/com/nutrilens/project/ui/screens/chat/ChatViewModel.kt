package com.nutrilens.project.ui.screens.chat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrilens.project.data.api.ChatApi
import kotlinx.coroutines.launch
import kotlin.random.Random

data class ChatMessage(
    val id: String = Random.nextLong().toString(),
    val content: String,
    val isUser: Boolean,
    val isLoading: Boolean = false
)

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val conversationId: String = ""
)

class ChatViewModel : ViewModel() {
    var uiState by mutableStateOf(ChatUiState())
        private set

    fun initializeSession(token: String, onConversationReady: (String) -> Unit) {
        if (uiState.conversationId.isNotEmpty()) {
            onConversationReady(uiState.conversationId)
            return
        }
        viewModelScope.launch {
            val result = ChatApi.createSession(token)
            result.fold(
                onSuccess = { session ->
                    setConversationId(session.conversationId)
                    onConversationReady(session.conversationId)
                },
                onFailure = {
                    // Respaldo por si falla la red en desarrollo
                    val fallbackId = "chat-principal-usuario"
                    setConversationId(fallbackId)
                    onConversationReady(fallbackId)
                }
            )
        }
    }
    fun setConversationId(id: String) {
        if (uiState.conversationId.isEmpty()) {
            uiState = uiState.copy(conversationId = id)
        }
    }

    fun loadHistory(token: String) {
        if (uiState.messages.isNotEmpty()) return
        if (uiState.conversationId.isEmpty()) return
        viewModelScope.launch {
            val result = ChatApi.getHistory(token, uiState.conversationId)
            result.fold(
                onSuccess = { history ->
                    val messages = history
                        .filter { it.role != "SYSTEM" }
                        .map { msg ->
                            ChatMessage(
                                id = msg.id ?: "",
                                content = msg.content,
                                isUser = msg.role == "USER"
                            )
                        }
                    uiState = uiState.copy(messages = messages)
                },
                onFailure = { /* no history yet, that's fine */ }
            )
        }
    }

    fun sendMessage(token: String, text: String) {
        if (text.isBlank() || uiState.isLoading) return

        val userMessage = ChatMessage(
            content = text,
            isUser = true
        )
        val loadingMessage = ChatMessage(
            content = "",
            isUser = false,
            isLoading = true
        )
        uiState = uiState.copy(
            messages = uiState.messages + userMessage + loadingMessage,
            isLoading = true,
            errorMessage = null
        )

        viewModelScope.launch {
            val result = ChatApi.sendMessage(
                token = token,
                conversationId = uiState.conversationId,
                message = text
            )
            result.fold(
                onSuccess = { response ->
                    val assistantMessage = ChatMessage(
                        content = response.reply,
                        isUser = false
                    )
                    val currentMessages = uiState.messages.dropLast(1)
                    uiState = uiState.copy(
                        messages = currentMessages + assistantMessage,
                        isLoading = false
                    )
                },
                onFailure = { e ->
                    val currentMessages = uiState.messages.dropLast(1)
                    val errorMessage = ChatMessage(
                        content = "Lo siento, hubo un error al procesar tu mensaje. Intenta de nuevo.",
                        isUser = false
                    )
                    uiState = uiState.copy(
                        messages = currentMessages + errorMessage,
                        isLoading = false,
                        errorMessage = e.message
                    )
                }
            )
        }
    }
}
