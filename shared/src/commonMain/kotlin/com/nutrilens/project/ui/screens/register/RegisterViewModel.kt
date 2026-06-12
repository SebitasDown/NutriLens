package com.nutrilens.project.ui.screens.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrilens.project.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val currentStep: Int = 0,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val age: String = "25",
    val weight: String = "70",
    val height: String = "170",
    val goal: String? = null,
    val activityLevel: String? = null,
    val preference: String? = null,
    val meals: Int = 3,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class RegisterEvent {
    data class Success(val token: String) : RegisterEvent()
}

class RegisterViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val totalSteps = 5

    fun getStepTitle(index: Int): String = when (index) {
        0 -> "\u00a1Crea tu cuenta!"
        1 -> "Cu\u00e9ntanos un poco sobre ti"
        2 -> "\u00bfCu\u00e1l es tu objetivo principal ahora mismo?"
        3 -> "\u00bfC\u00f3mo es tu nivel de actividad f\u00edsica actualmente?"
        4 -> "\u00bfSigues alg\u00fan tipo de alimentaci\u00f3n en especial?"
        else -> ""
    }

    fun getStepSubtitle(index: Int): String = when (index) {
        0 -> "Comienza tu viaje hacia una vida m\u00e1s saludable"
        1 -> "Ingresa tus datos f\u00edsicos"
        2 -> "Selecciona tu objetivo"
        3 -> "Elige tu nivel de actividad"
        4 -> "Selecciona tu tipo de alimentaci\u00f3n"
        else -> ""
    }

    fun onNameChanged(value: String) { _uiState.value = _uiState.value.copy(name = value, error = null) }
    fun onEmailChanged(value: String) { _uiState.value = _uiState.value.copy(email = value, error = null) }
    fun onPasswordChanged(value: String) { _uiState.value = _uiState.value.copy(password = value, error = null) }
    fun onConfirmPasswordChanged(value: String) { _uiState.value = _uiState.value.copy(confirmPassword = value, error = null) }
    fun onAgeChanged(value: String) { _uiState.value = _uiState.value.copy(age = value, error = null) }
    fun onWeightChanged(value: String) { _uiState.value = _uiState.value.copy(weight = value, error = null) }
    fun onHeightChanged(value: String) { _uiState.value = _uiState.value.copy(height = value, error = null) }
    fun onGoalChanged(value: String) { _uiState.value = _uiState.value.copy(goal = value, error = null) }
    fun onActivityLevelChanged(value: String) { _uiState.value = _uiState.value.copy(activityLevel = value, error = null) }
    fun onPreferenceChanged(value: String) { _uiState.value = _uiState.value.copy(preference = value, error = null) }
    fun onMealsChanged(value: Int) { _uiState.value = _uiState.value.copy(meals = value, error = null) }
    fun incrementAge() {
        val current = _uiState.value.age.toIntOrNull() ?: 25
        if (current < 120) _uiState.value = _uiState.value.copy(age = (current + 1).toString(), error = null)
    }

    fun decrementAge() {
        val current = _uiState.value.age.toIntOrNull() ?: 25
        if (current > 1) _uiState.value = _uiState.value.copy(age = (current - 1).toString(), error = null)
    }

    fun incrementWeight() {
        val current = _uiState.value.weight.toFloatOrNull() ?: 70f
        if (current < 300) _uiState.value = _uiState.value.copy(weight = (current + 1).toString(), error = null)
    }

    fun decrementWeight() {
        val current = _uiState.value.weight.toFloatOrNull() ?: 70f
        if (current > 20) _uiState.value = _uiState.value.copy(weight = (current - 1).toString(), error = null)
    }

    fun incrementHeight() {
        val current = _uiState.value.height.toFloatOrNull() ?: 170f
        if (current < 250) _uiState.value = _uiState.value.copy(height = (current + 1).toString(), error = null)
    }

    fun decrementHeight() {
        val current = _uiState.value.height.toFloatOrNull() ?: 170f
        if (current > 50) _uiState.value = _uiState.value.copy(height = (current - 1).toString(), error = null)
    }

    fun nextStep() {
        val state = _uiState.value
        when (state.currentStep) {
            0 -> {
                if (state.name.isBlank() || state.email.isBlank() || state.password.isBlank() || state.confirmPassword.isBlank()) {
                    _uiState.value = state.copy(error = "Completa todos los campos")
                    return
                }
                if (state.password != state.confirmPassword) {
                    _uiState.value = state.copy(error = "Las contrase\u00f1as no coinciden")
                    return
                }
                if (state.password.length < 6) {
                    _uiState.value = state.copy(error = "La contrase\u00f1a debe tener al menos 6 caracteres")
                    return
                }
            }
            1 -> {
                if (state.age.isBlank() || state.weight.isBlank() || state.height.isBlank()) {
                    _uiState.value = state.copy(error = "Completa todos los campos")
                    return
                }
            }
            2 -> {
                if (state.goal == null) {
                    _uiState.value = state.copy(error = "Selecciona tu objetivo")
                    return
                }
            }
            3 -> {
                if (state.activityLevel == null) {
                    _uiState.value = state.copy(error = "Selecciona tu nivel de actividad")
                    return
                }
            }
        }
        _uiState.value = state.copy(currentStep = state.currentStep + 1, error = null)
    }

    fun previousStep() {
        val current = _uiState.value.currentStep
        if (current > 0) {
            _uiState.value = _uiState.value.copy(currentStep = current - 1, error = null)
        }
    }

    fun register() {
        val state = _uiState.value
        if (state.preference == null) {
            _uiState.value = state.copy(error = "Selecciona tu preferencia alimenticia")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val goalMapped = when (state.goal) {
                "Bajar de peso" -> "LOSE_WEIGHT"
                "Mantener mi peso" -> "MAINTAIN_WEIGHT"
                "Ganar masa muscular" -> "GAIN_MUSCLE"
                else -> state.goal ?: "MAINTAIN_WEIGHT"
            }

            val activityMapped = when (state.activityLevel) {
                "Bajo" -> "LOW"
                "Medio" -> "MEDIUM"
                "Alto" -> "HIGH"
                else -> state.activityLevel ?: "MEDIUM"
            }

            val preferenceMapped = when (state.preference) {
                "Vegetariana" -> "VEGETARIANO"
                "Normal" -> "NORMAL"
                else -> state.preference ?: "NORMAL"
            }

            val result = authRepository.register(
                displayName = state.name,
                email = state.email,
                password = state.password,
                weight = state.weight.toFloatOrNull() ?: 0f,
                height = state.height.toFloatOrNull() ?: 0f,
                age = state.age.toIntOrNull() ?: 0,
                preference = preferenceMapped,
                meals = state.meals,
                goal = goalMapped,
                activityLevel = activityMapped
            )

            result.fold(
                onSuccess = { authResponse ->
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    _events.send(RegisterEvent.Success(authResponse.accessToken))
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Error al crear cuenta"
                    )
                }
            )
        }
    }
}
