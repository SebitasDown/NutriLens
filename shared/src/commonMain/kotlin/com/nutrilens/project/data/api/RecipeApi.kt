package com.nutrilens.project.data.api

import com.nutrilens.project.data.model.RecipeResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object RecipeApi {
    private const val BASE_URL = "https://nutrilens-0x37.onrender.com"

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    private val allMealTypes = listOf("BREAKFAST", "LUNCH", "DINNER", "SNACK")

    suspend fun getAllRecipes(token: String): Result<List<RecipeResponseDto>> {
        val allRecipes = mutableListOf<RecipeResponseDto>()
        for (typeFood in allMealTypes) {
            val result = getRecipesByType(token, typeFood)
            if (result.isFailure) {
                return Result.failure(result.exceptionOrNull()!!)
            }
            allRecipes.addAll(result.getOrThrow())
        }
        return Result.success(allRecipes)
    }

    private suspend fun getRecipesByType(token: String, typeFood: String): Result<List<RecipeResponseDto>> {
        return try {
            val response = client.get("$BASE_URL/api/recipes") {
                header("Authorization", "Bearer $token")
                parameter("typeFood", typeFood)
            }
            Result.success(response.body<List<RecipeResponseDto>>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
