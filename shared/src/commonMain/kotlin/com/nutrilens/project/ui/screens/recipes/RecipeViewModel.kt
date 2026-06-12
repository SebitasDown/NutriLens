package com.nutrilens.project.ui.screens.recipes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrilens.project.data.api.RecipeApi
import com.nutrilens.project.data.model.RecipeResponseDto
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color

data class RecipesUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val recipes: List<RecipeCardData> = emptyList()
)

fun RecipeResponseDto.toCardData(): RecipeCardData {
    val displayCategory = when (typeFood) {
        "BREAKFAST" -> "Desayuno"
        "LUNCH" -> "Almuerzo"
        "DINNER" -> "Cena"
        "SNACK" -> "Snacks"
        else -> typeFood
    }
    val bgColor = when (typeFood) {
        "BREAKFAST" -> Color(0xFFFFF8E1)
        "LUNCH" -> Color(0xFFE8F5E9)
        "DINNER" -> Color(0xFFE3F2FD)
        "SNACK" -> Color(0xFFFFF3E0)
        else -> Color(0xFFF5F5F5)
    }
    return RecipeCardData(
        id = id,
        name = name,
        category = displayCategory,
        time = time,
        calories = calories,
        color = bgColor,
        imageUrl = image,
        description = description,
        portion = portion,
        ingredients = ingredients.map { it.name to it.quantity },
        steps = steps
    )
}

class RecipeViewModel : ViewModel() {
    var uiState by mutableStateOf(RecipesUiState())
        private set

    fun fetchAllRecipes(token: String?) {
        if (token == null) {
            uiState = RecipesUiState(error = "Token de autenticaci\u00f3n no disponible")
            return
        }
        uiState = uiState.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val result = RecipeApi.getAllRecipes(token)
            result.fold(
                onSuccess = { dtos ->
                    uiState = RecipesUiState(
                        isLoading = false,
                        recipes = dtos.map { it.toCardData() }
                    )
                },
                onFailure = { e ->
                    uiState = RecipesUiState(
                        isLoading = false,
                        error = "Error al cargar recetas: ${e.message}"
                    )
                }
            )
        }
    }

    fun getRecipeById(id: String): RecipeCardData? {
        return uiState.recipes.find { it.id == id }
    }
}
