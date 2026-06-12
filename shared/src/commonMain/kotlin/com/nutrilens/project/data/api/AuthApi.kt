package com.nutrilens.project.data.api

import com.nutrilens.project.data.model.AuthResponse
import com.nutrilens.project.data.model.LoginRequest
import com.nutrilens.project.data.model.RegisterRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

object AuthApi {
    private const val BASE_URL = "https://nutrilens-0x37.onrender.com"

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    private suspend fun extractError(response: io.ktor.client.statement.HttpResponse): String {
        return try {
            val body = response.bodyAsText()
            val obj = Json.parseToJsonElement(body) as JsonObject
            obj["error"]?.jsonPrimitive?.content ?: obj["message"]?.jsonPrimitive?.content ?: "Error desconocido"
        } catch (_: Exception) {
            "Error del servidor"
        }
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = client.post("$BASE_URL/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(email, password))
            }
            if (response.status.isSuccess()) {
                Result.success(response.body<AuthResponse>())
            } else {
                Result.failure(Exception(extractError(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        displayName: String,
        email: String,
        password: String,
        weight: Float,
        height: Float,
        age: Int,
        preference: String,
        meals: Int,
        goal: String,
        activityLevel: String
    ): Result<AuthResponse> {
        return try {
            val response = client.post("$BASE_URL/auth/register") {
                contentType(ContentType.Application.Json)
                setBody(
                    RegisterRequest(
                        displayName = displayName,
                        email = email,
                        password = password,
                        weight = weight,
                        height = height,
                        age = age,
                        preference = preference,
                        meals = meals,
                        goal = goal,
                        activityLevel = activityLevel
                    )
                )
            }
            if (response.status.isSuccess()) {
                Result.success(response.body<AuthResponse>())
            } else {
                Result.failure(Exception(extractError(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
