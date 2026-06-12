package com.nutrilens.project.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrilens.project.data.api.MealsApi
import com.nutrilens.project.data.model.MealAnalyzeResponse
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CameraUiState(
    val isLoading: Boolean = false,
    val result: MealAnalyzeResponse? = null,
    val error: String? = null
)

class CameraViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var pendingImageBytes: ByteArray? = null
    private var pendingAudioBytes: ByteArray? = null
    private var analyzeJob: Job? = null

    fun onPhotoCaptured(imageBytes: ByteArray) {
        println("[DEBUG] onPhotoCaptured: ${imageBytes.size} bytes")
        pendingImageBytes = imageBytes
    }

    fun onAudioCaptured(audioBytes: ByteArray) {
        println("[DEBUG] onAudioCaptured: ${audioBytes.size} bytes")
        pendingAudioBytes = audioBytes
    }

    fun analyzePhoto(token: String, mealType: String) {
        val bytes = pendingImageBytes
        println("[DEBUG] analyzePhoto: bytes=${bytes?.size}, mealType=$mealType")
        if (bytes == null) {
            println("[DEBUG] analyzePhoto: no hay bytes, cancelando")
            return
        }
        pendingImageBytes = null
        _uiState.value = _uiState.value.copy(isLoading = true)

        analyzeJob?.cancel()
        analyzeJob = viewModelScope.launch {
            println("[DEBUG] analyzePhoto: llamando API...")
            val result = MealsApi.analyze(token, bytes, mealType)
            println("[DEBUG] analyzePhoto: resultado=$result")
            _uiState.value = result.fold(
                onSuccess = { response ->
                    println("[DEBUG] analyzePhoto: exito, id=${response.id}")
                    CameraUiState(result = response)
                },
                onFailure = { e ->
                    println("[DEBUG] analyzePhoto: error=${e.message}")
                    CameraUiState(error = e.message ?: "Error al analizar la comida")
                }
            )
        }
    }

    fun analyzeAudio(token: String, mealType: String) {
        val bytes = pendingAudioBytes
        pendingAudioBytes = null
        println("[DEBUG] analyzeAudio: bytes=${bytes?.size}, mealType=$mealType")

        if (bytes == null || bytes.isEmpty()) {
            println("[DEBUG] analyzeAudio: bytes vacios, mostrando error")
            _uiState.value = CameraUiState(error = "No se capturó audio. Intenta de nuevo.")
            return
        }

        println("[DEBUG] analyzeAudio: llamando API...")
        _uiState.value = _uiState.value.copy(isLoading = true)

        analyzeJob?.cancel()
        analyzeJob = viewModelScope.launch {
            val result = MealsApi.analyzeAudio(token, bytes, mealType)
            println("[DEBUG] analyzeAudio: resultado=$result")
            _uiState.value = result.fold(
                onSuccess = { response ->
                    println("[DEBUG] analyzeAudio: exito, id=${response.id}")
                    CameraUiState(result = response)
                },
                onFailure = { e ->
                    println("[DEBUG] analyzeAudio: error=${e.message}")
                    CameraUiState(error = e.message ?: "Error al analizar el audio")
                }
            )
        }
    }

    fun confirmMeal(token: String) {
        val id = _uiState.value.result?.id ?: run { dismissResult(); return }
        if (id.isEmpty()) { dismissResult(); return }
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            MealsApi.confirmMeal(token, id)
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                    return@launch
                }
            dismissResult()
        }
    }

    fun discardMeal(token: String) {
        val id = _uiState.value.result?.id ?: run { dismissResult(); return }
        if (id.isEmpty()) { dismissResult(); return }
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            MealsApi.deleteMeal(token, id)
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                    return@launch
                }
            dismissResult()
        }
    }

    fun dismissResult() {
        analyzeJob?.cancel()
        _uiState.value = CameraUiState()
        pendingImageBytes = null
        pendingAudioBytes = null
    }
}
