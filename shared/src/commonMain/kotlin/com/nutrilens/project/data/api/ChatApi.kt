package com.nutrilens.project.data.api

import com.nutrilens.project.data.model.ChatMessageResponse
import com.nutrilens.project.data.model.SendChatRequest
import com.nutrilens.project.data.model.SendChatResponse
import com.nutrilens.project.data.model.SessionResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object ChatApi {
    private const val BASE_URL = "https://nutrilens-0x37.onrender.com"

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    suspend fun createSession(token: String): Result<SessionResponse> {
        return try {
            val response = client.post("$BASE_URL/api/chat/sessions") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            Result.success(response.body<SessionResponse>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(token: String, conversationId: String, message: String): Result<SendChatResponse> {
        return try {
            val response = client.post("$BASE_URL/api/chat/send") {
                header(HttpHeaders.Authorization, "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(SendChatRequest(conversationId, message))
            }
            Result.success(response.body<SendChatResponse>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHistory(token: String, conversationId: String): Result<List<ChatMessageResponse>> {
        return try {
            val response = client.get("$BASE_URL/api/chat/history/$conversationId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            Result.success(response.body<List<ChatMessageResponse>>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
