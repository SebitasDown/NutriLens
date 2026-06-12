package com.nutrilens.project.platform

import androidx.compose.runtime.Composable

@Composable
expect fun BackPressHandler(enabled: Boolean = true, onBack: () -> Unit)
