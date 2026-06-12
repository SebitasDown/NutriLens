package com.nutrilens.project.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RecipeResponseDto(
    val id: String,
    val name: String,
    val typeFood: String,
    val time: Int,
    val description: String,
    val portion: Int,
    val calories: Int,
    val image: String? = null,
    val ingredients: List<IngredientDto> = emptyList(),
    val steps: List<String> = emptyList()
)

@Serializable
data class IngredientDto(
    val name: String,
    val quantity: String
)
