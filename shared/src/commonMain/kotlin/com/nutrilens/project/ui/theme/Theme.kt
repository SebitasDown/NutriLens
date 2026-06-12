package com.nutrilens.project.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val _LimeGreen = Color(0xFFC2FF53)
private val _DarkGreen = Color(0xFF112415)
private val _Gray = Color(0xFF9E9E9E)
private val _White = Color(0xFFFFFFFF)
private val _LightGray = Color(0xFFF5F5F5)
private val _ErrorRed = Color(0xFFD32F2F)
private val _StrokeGray = Color(0xFFE0E0E0)

val LimeGreen: Color get() = _themeColors.value.limeGreen
val DarkGreen: Color get() = _themeColors.value.darkGreen
val Gray: Color get() = _themeColors.value.gray
val White: Color get() = _themeColors.value.white
val LightGray: Color get() = _themeColors.value.lightGray
val ErrorRed: Color get() = _themeColors.value.errorRed
val StrokeGray: Color get() = _themeColors.value.strokeGray

enum class AppTheme(val label: String) {
    CLASSIC("Cl\u00e1sico"),
    DARK("Oscuro"),
    BLUE("Azul"),
    PURPLE("Morado"),
    ORANGE("Naranja")
}

data class ThemeColors(
    val limeGreen: Color,
    val darkGreen: Color,
    val gray: Color,
    val white: Color,
    val lightGray: Color,
    val errorRed: Color,
    val strokeGray: Color,
    val surface: Color,
    val onSurface: Color,
    val background: Color,
    val onBackground: Color,
    val cardBackground: Color
)

val ClassicColors = ThemeColors(
    limeGreen = _LimeGreen,
    darkGreen = _DarkGreen,
    gray = _Gray,
    white = _White,
    lightGray = _LightGray,
    errorRed = _ErrorRed,
    strokeGray = _StrokeGray,
    surface = _White,
    onSurface = _DarkGreen,
    background = _White,
    onBackground = _DarkGreen,
    cardBackground = _White
)

private val _themeColors = mutableStateOf(ClassicColors)

val DarkColors = ThemeColors(
    limeGreen = Color(0xFF9ED94A),
    darkGreen = Color(0xFFE8F5E9),
    gray = Color(0xFFB0B0B0),
    white = Color(0xFF121212),
    lightGray = Color(0xFF1E1E1E),
    errorRed = Color(0xFFEF5350),
    strokeGray = Color(0xFF333333),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE8F5E9),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE8F5E9),
    cardBackground = Color(0xFF1E1E1E)
)

val BlueColors = ThemeColors(
    limeGreen = Color(0xFF64B5F6),
    darkGreen = Color(0xFF0D2137),
    gray = Color(0xFF9E9E9E),
    white = Color(0xFFFFFFFF),
    lightGray = Color(0xFFEBF5FB),
    errorRed = Color(0xFFD32F2F),
    strokeGray = Color(0xFFE0E0E0),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0D2137),
    background = Color(0xFFF5F9FF),
    onBackground = Color(0xFF0D2137),
    cardBackground = Color(0xFFFFFFFF)
)

val PurpleColors = ThemeColors(
    limeGreen = Color(0xFFCE93D8),
    darkGreen = Color(0xFF2A0D37),
    gray = Color(0xFF9E9E9E),
    white = Color(0xFFFFFFFF),
    lightGray = Color(0xFFF5EBF8),
    errorRed = Color(0xFFD32F2F),
    strokeGray = Color(0xFFE0E0E0),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2A0D37),
    background = Color(0xFFFCF5FF),
    onBackground = Color(0xFF2A0D37),
    cardBackground = Color(0xFFFFFFFF)
)

val OrangeColors = ThemeColors(
    limeGreen = Color(0xFFFFB74D),
    darkGreen = Color(0xFF3D1E00),
    gray = Color(0xFF9E9E9E),
    white = Color(0xFFFFFFFF),
    lightGray = Color(0xFFFFF3E0),
    errorRed = Color(0xFFD32F2F),
    strokeGray = Color(0xFFE0E0E0),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF3D1E00),
    background = Color(0xFFFFFAF0),
    onBackground = Color(0xFF3D1E00),
    cardBackground = Color(0xFFFFFFFF)
)

val themeColorMap: Map<AppTheme, ThemeColors> = mapOf(
    AppTheme.CLASSIC to ClassicColors,
    AppTheme.DARK to DarkColors,
    AppTheme.BLUE to BlueColors,
    AppTheme.PURPLE to PurpleColors,
    AppTheme.ORANGE to OrangeColors
)

val LocalThemeColors = staticCompositionLocalOf { ClassicColors }

val LocalThemeIndex = staticCompositionLocalOf { 0 }

val LocalOnThemeChange = staticCompositionLocalOf<((Int) -> Unit)?> { null }

private val AppShapes = Shapes(
    small = RoundedCornerShape(24.dp),
    medium = RoundedCornerShape(28.dp),
    large = RoundedCornerShape(32.dp)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 32.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = _Gray),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = _Gray)
)

@Composable
fun NutriLensTheme(
    selectedTheme: Int = 0,
    onThemeChange: ((Int) -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val themeEntry = AppTheme.entries.getOrElse(selectedTheme) { AppTheme.CLASSIC }
    val colors = themeColorMap[themeEntry] ?: ClassicColors
    _themeColors.value = colors

    val colorScheme = if (themeEntry == AppTheme.DARK) {
        darkColorScheme(
            primary = colors.limeGreen,
            onPrimary = colors.darkGreen,
            primaryContainer = colors.limeGreen.copy(alpha = 0.2f),
            onPrimaryContainer = colors.darkGreen,
            secondary = colors.darkGreen,
            onSecondary = colors.background,
            background = colors.background,
            onBackground = colors.darkGreen,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.lightGray,
            onSurfaceVariant = colors.gray,
            error = colors.errorRed,
            onError = colors.white,
            outline = colors.strokeGray,
            outlineVariant = colors.strokeGray.copy(alpha = 0.5f)
        )
    } else {
        lightColorScheme(
            primary = colors.limeGreen,
            onPrimary = colors.darkGreen,
            primaryContainer = colors.limeGreen.copy(alpha = 0.2f),
            onPrimaryContainer = colors.darkGreen,
            secondary = colors.darkGreen,
            onSecondary = colors.white,
            background = colors.background,
            onBackground = colors.darkGreen,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.lightGray,
            onSurfaceVariant = colors.gray,
            error = colors.errorRed,
            onError = colors.white,
            outline = colors.strokeGray,
            outlineVariant = colors.strokeGray.copy(alpha = 0.5f)
        )
    }

    CompositionLocalProvider(
        LocalThemeColors provides colors,
        LocalThemeIndex provides selectedTheme,
        LocalOnThemeChange provides onThemeChange
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
