package com.nutrilens.project.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrilens.project.data.api.MealsApi
import com.nutrilens.project.data.api.UserApi
import com.nutrilens.project.data.model.UserUpdateRequest
import com.nutrilens.project.getTimezoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val goal: String? = null,
    val avatarUrl: String? = null,
    val weight: Float? = null,
    val height: Float? = null,
    val age: Int? = null,
    val preference: String? = null,
    val meals: Int? = null,
    val activityLevel: String? = null,
    val calorieGoal: Int? = null
)

class ProfileViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile(token: String) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState(isLoading = true)

            val profileResult = UserApi.getProfile(token)
            val timezoneOffset = getTimezoneOffset()
            val summaryResult = MealsApi.getSummary(token, timezoneOffset = timezoneOffset)

            val profile = profileResult.getOrNull()
            val summary = summaryResult.getOrNull()

            _uiState.value = ProfileUiState(
                isLoading = false,
                error = if (profile == null) profileResult.exceptionOrNull()?.message else null,
                displayName = profile?.displayName,
                email = profile?.email,
                goal = profile?.goal,
                avatarUrl = profile?.avatarUrl,
                weight = profile?.weight,
                height = profile?.height,
                age = profile?.age,
                preference = profile?.preference,
                meals = profile?.meals,
                activityLevel = profile?.activityLevel,
                calorieGoal = summary?.calorieGoal
            )
        }
    }

    fun updateProfile(token: String, request: UserUpdateRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)

            val result = UserApi.updateProfile(token, request)
            result.fold(
                onSuccess = { profile ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        displayName = profile.displayName,
                        avatarUrl = profile.avatarUrl,
                        weight = profile.weight,
                        height = profile.height,
                        age = profile.age,
                        preference = profile.preference,
                        meals = profile.meals,
                        goal = profile.goal,
                        activityLevel = profile.activityLevel
                    )
                    onSuccess()
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = e.message ?: "Error al actualizar perfil"
                    )
                }
            )
        }
    }

    fun uploadPhoto(token: String, imageBytes: ByteArray, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)

            val result = UserApi.uploadProfilePhoto(token, imageBytes)
            result.fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        avatarUrl = response.avatarUrl
                    )
                    onSuccess(response.avatarUrl)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = e.message ?: "Error al subir foto"
                    )
                }
            )
        }
    }
}
