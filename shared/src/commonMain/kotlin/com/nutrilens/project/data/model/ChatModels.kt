package com.nutrilens.project.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SendChatRequest(
    val conversationId: String,
    val message: String
)

@Serializable
data class SendChatResponse(
    val conversationId: String,
    val reply: String
)

@Serializable
data class SessionResponse(
    val conversationId: String
)

@Serializable
data class ChatMessageResponse(
    val id: String? = null,
    val conversationId: String? = null,
    val role: String,
    val content: String,
    val createdAt: String? = null
)
