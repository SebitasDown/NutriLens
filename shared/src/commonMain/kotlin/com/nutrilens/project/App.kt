package com.nutrilens.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nutrilens.project.navigation.NavGraph
import com.nutrilens.project.ui.theme.NutriLensTheme

@Composable
fun App(overlay: @Composable () -> Unit = {}) {
    var selectedTheme by rememberSaveable { mutableStateOf(0) }

    NutriLensTheme(
        selectedTheme = selectedTheme,
        onThemeChange = { selectedTheme = it }
    ) {
        NavGraph()
        overlay()
    }
}
