package com.nutrilens.project.data.api

import com.nutrilens.project.data.model.AvatarUploadResponse
import com.nutrilens.project.data.model.UserResponseDto
import com.nutrilens.project.data.model.UserUpdateRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object UserApi {
    private const val BASE_URL = "https://nutrilens-0x37.onrender.com"

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    suspend fun getProfile(token: String): Result<UserResponseDto> {
        return try {
            val response = client.get("$BASE_URL/api/users/profile") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            Result.success(response.body<UserResponseDto>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(token: String, request: UserUpdateRequest): Result<UserResponseDto> {
        return try {
            val response = client.put("$BASE_URL/api/users/profile") {
                header(HttpHeaders.Authorization, "Bearer $token")
                header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                setBody(request)
            }
            Result.success(response.body<UserResponseDto>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadProfilePhoto(token: String, imageBytes: ByteArray, fileName: String = "profile.jpg"): Result<AvatarUploadResponse> {
        return try {
            val response = client.submitFormWithBinaryData(
                url = "$BASE_URL/api/users/profile/photo",
                formData = formData {
                    append("file", imageBytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    })
                }
            ) {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            Result.success(response.body<AvatarUploadResponse>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
