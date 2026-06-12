package com.nutrilens.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
actual fun rememberCameraController(
    onPhotoCaptured: (ByteArray) -> Unit,
    onError: (String) -> Unit
): CameraController {
    val view: @Composable (Modifier) -> Unit = remember {
        { modifier ->
            Box(
                modifier = modifier.fillMaxSize().background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Text("Cámara no disponible en iOS todavía", color = Color.White)
            }
        }
    }

    val capture: () -> Unit = {
        onError("Cámara no disponible en iOS todavía")
    }

    return CameraController(view, capture)
}
