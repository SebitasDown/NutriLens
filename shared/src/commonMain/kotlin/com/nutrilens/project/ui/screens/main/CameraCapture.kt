package com.nutrilens.project.ui.screens.main

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

class CameraController(
    val view: @Composable (Modifier) -> Unit,
    val capture: () -> Unit
)

@Composable
expect fun rememberCameraController(
    onPhotoCaptured: (ByteArray) -> Unit,
    onError: (String) -> Unit
): CameraController
