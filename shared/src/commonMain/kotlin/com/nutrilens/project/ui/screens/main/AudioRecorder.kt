package com.nutrilens.project.ui.screens.main

import androidx.compose.runtime.Composable

class AudioRecorderController(
    val start: () -> Unit,
    val stop: () -> ByteArray,
    val isRecording: () -> Boolean
)

@Composable
expect fun rememberAudioRecorder(
    onAudioRecorded: (ByteArray) -> Unit,
    onError: (String) -> Unit
): AudioRecorderController
