package com.nutrilens.project.data.api

import com.nutrilens.project.data.model.MealAnalyzeResponse
import com.nutrilens.project.data.model.MealBreakdownResponse
import com.nutrilens.project.data.model.MealSummaryResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.*
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object MealsApi {
    private const val BASE_URL = "https://nutrilens-0x37.onrender.com"

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    suspend fun getSummary(
        token: String,
        date: String? = null,
        timezoneOffset: String = "Z"
    ): Result<MealSummaryResponse> {
        return try {
            val response = client.get("$BASE_URL/api/meals/summary") {
                header(HttpHeaders.Authorization, "Bearer $token")
                parameter("timezoneOffset", timezoneOffset)
                date?.let { parameter("date", it) }
            }
            Result.success(response.body<MealSummaryResponse>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHistory(
        token: String
    ): Result<List<MealAnalyzeResponse>> {
        return try {
            val response = client.get("$BASE_URL/api/meals/history") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            Result.success(response.body<List<MealAnalyzeResponse>>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun analyze(
        token: String,
        imageBytes: ByteArray,
        mealType: String,
        fileName: String = "photo.jpg"
    ): Result<MealAnalyzeResponse> {
        return try {
            val response = client.submitFormWithBinaryData(
                url = "$BASE_URL/api/meals/analyze",
                formData = formData {
                    append("file", imageBytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    })
                }
            ) {
                header(HttpHeaders.Authorization, "Bearer $token")
                parameter("type", "IMAGE")
                parameter("mealType", mealType)
            }
            Result.success(response.body<MealAnalyzeResponse>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun analyzeAudio(
        token: String,
        audioBytes: ByteArray,
        mealType: String
    ): Result<MealAnalyzeResponse> {
        println("[DEBUG MealsApi] analyzeAudio: URL=$BASE_URL/api/meals/analyze, type=AUDIO, mealType=$mealType, bytes=${audioBytes.size}")
        return try {
            val response = client.submitFormWithBinaryData(
                url = "$BASE_URL/api/meals/analyze",
                formData = formData {
                    append("file", audioBytes, Headers.build {
                        append(HttpHeaders.ContentType, "audio/wav")
                        append(HttpHeaders.ContentDisposition, "filename=\"recording.wav\"")
                    })
                }
            ) {
                header(HttpHeaders.Authorization, "Bearer $token")
                parameter("type", "AUDIO")
                parameter("mealType", mealType)
            }
            println("[DEBUG MealsApi] analyzeAudio: respuesta recibida")
            Result.success(response.body<MealAnalyzeResponse>())
        } catch (e: Exception) {
            println("[DEBUG MealsApi] analyzeAudio: error=${e.message}")
            Result.failure(e)
        }
    }

    suspend fun confirmMeal(
        token: String,
        analysisId: String
    ): Result<Unit> {
        return try {
            client.post("$BASE_URL/api/meals/confirm/$analysisId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMeal(
        token: String,
        analysisId: String
    ): Result<Unit> {
        return try {
            client.delete("$BASE_URL/api/meals/$analysisId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMealBreakdown(
        token: String,
        date: String? = null,
        timezoneOffset: String = "Z"
    ): Result<MealBreakdownResponse> {
        return try {
            val response = client.get("$BASE_URL/api/meals/breakdown") {
                header(HttpHeaders.Authorization, "Bearer $token")
                parameter("timezoneOffset", timezoneOffset)
                date?.let { parameter("date", it) }
            }
            Result.success(response.body<MealBreakdownResponse>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
