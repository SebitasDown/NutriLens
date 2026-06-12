package com.nutrilens.project.ui.screens.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberAudioRecorder(
    onAudioRecorded: (ByteArray) -> Unit,
    onError: (String) -> Unit
): AudioRecorderController {
    val start: () -> Unit = {
        onError("Audio recording not available on iOS yet")
    }

    val stop: () -> ByteArray = { ByteArray(0) }

    val isRecording: () -> Boolean = { false }

    return AudioRecorderController(start, stop, isRecording)
}
