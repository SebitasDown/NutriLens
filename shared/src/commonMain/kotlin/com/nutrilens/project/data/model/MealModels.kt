package com.nutrilens.project.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MealAnalyzeResponse(
    val id: String,
    val mediaUrl: String,
    val mediaType: String,
    val mealType: String,
    val nutritionProfile: NutritionProfile,
    val analyzedAt: String
)

@Serializable
data class MealSummaryResponse(
    val totalCalories: Int,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFats: Double,
    val calorieGoal: Int,
    val calorieProgressPercentage: Double
)

@Serializable
data class NutritionProfile(
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fats: Double
)

@Serializable
data class MealBreakdownResponse(
    val date: String,
    val breakfast: TypeNutrition? = null,
    val lunch: TypeNutrition? = null,
    val dinner: TypeNutrition? = null,
    val snack: TypeNutrition? = null
)

@Serializable
data class TypeNutrition(
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fats: Double,
    val count: Int
)

enum class MediaType(val value: String) {
    IMAGE("IMAGE"),
    AUDIO("AUDIO")
}

enum class MealType(val value: String, val displayName: String) {
    BREAKFAST("BREAKFAST", "Desayuno"),
    LUNCH("LUNCH", "Almuerzo"),
    DINNER("DINNER", "Cena"),
    SNACK("SNACK", "Snack")
}
