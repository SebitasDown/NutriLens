package com.nutrilens.project.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrilens.project.data.api.MealsApi
import com.nutrilens.project.data.api.UserApi
import com.nutrilens.project.data.model.MealSummaryResponse
import com.nutrilens.project.data.model.NutritionProfile
import com.nutrilens.project.getTodayIsoDate
import com.nutrilens.project.getTimezoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val goal: String? = null,
    val activityLevel: String? = null,
    val preference: String? = null,
    val weight: Float? = null,
    val height: Float? = null,
    val age: Int? = null,
    val summary: MealSummaryResponse? = null,
    val mealsNutrition: Map<String, NutritionProfile> = emptyMap()
)

class DashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun setNotLoading() {
        _uiState.value = DashboardUiState(isLoading = false)
    }

    fun loadProfile(token: String) {
        viewModelScope.launch {
            _uiState.value = DashboardUiState(isLoading = true)
            val timezoneOffset = getTimezoneOffset()

            val profileResult = UserApi.getProfile(token)
            val summaryResult = MealsApi.getSummary(token, timezoneOffset = timezoneOffset)
            val historyResult = MealsApi.getHistory(token)

            val profile = profileResult.getOrNull()
            val summary = summaryResult.getOrNull()
            val history = historyResult.getOrNull().orEmpty()

            val todayIso = getTodayIsoDate()
            val offsetMinutes = parseOffsetToMinutes(timezoneOffset)
            val todayMeals = history.filter { isoUtcToLocalDate(it.analyzedAt, offsetMinutes) == todayIso }

            val mealsNutrition = mutableMapOf<String, NutritionProfile>()
            for (meal in todayMeals) {
                val existing = mealsNutrition[meal.mealType]
                mealsNutrition[meal.mealType] = if (existing != null) {
                    NutritionProfile(
                        calories = existing.calories + meal.nutritionProfile.calories,
                        protein = existing.protein + meal.nutritionProfile.protein,
                        carbs = existing.carbs + meal.nutritionProfile.carbs,
                        fats = existing.fats + meal.nutritionProfile.fats
                    )
                } else {
                    meal.nutritionProfile
                }
            }

            _uiState.value = DashboardUiState(
                isLoading = false,
                error = if (profile == null && summary == null && historyResult.isFailure)
                    profileResult.exceptionOrNull()?.message ?: "Error al cargar datos"
                else null,
                displayName = profile?.displayName,
                email = profile?.email,
                goal = profile?.goal,
                activityLevel = profile?.activityLevel,
                preference = profile?.preference,
                weight = profile?.weight,
                height = profile?.height,
                age = profile?.age,
                summary = summary,
                mealsNutrition = mealsNutrition
            )
        }
    }

    private fun parseOffsetToMinutes(offset: String): Int {
        if (offset == "Z") return 0
        val sign = if (offset.startsWith("-")) -1 else 1
        val clean = offset.removePrefix("+").removePrefix("-")
        val parts = clean.split(":")
        val hours = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val minutes = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return sign * (hours * 60 + minutes)
    }

    private fun isoUtcToLocalDate(utcIso: String, offsetMinutes: Int): String? {
        val dateStr = utcIso.substringBefore("T")
        val timeStr = utcIso.substringAfter("T").substringBefore(".").trimEnd('Z')

        val dateParts = dateStr.split("-").mapNotNull { it.toIntOrNull() }
        val timeParts = timeStr.split(":").mapNotNull { it.toIntOrNull() }
        if (dateParts.size != 3 || timeParts.size < 2) return null

        var year = dateParts[0]
        var month = dateParts[1]
        var day = dateParts[2]
        val utcMinutes = timeParts[0] * 60 + timeParts[1]

        var localMinutes = utcMinutes + offsetMinutes
        var dayShift = 0
        while (localMinutes < 0) { localMinutes += 1440; dayShift -= 1 }
        while (localMinutes >= 1440) { localMinutes -= 1440; dayShift += 1 }

        if (dayShift != 0) day += dayShift
        while (day < 1) {
            month -= 1
            if (month < 1) { month = 12; year -= 1 }
            day += daysInMonth(month, year)
        }
        while (day > daysInMonth(month, year)) {
            day -= daysInMonth(month, year)
            month += 1
            if (month > 12) { month = 1; year += 1 }
        }

        return "${year}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
    }

    private fun daysInMonth(month: Int, year: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        else -> 31
    }
}
