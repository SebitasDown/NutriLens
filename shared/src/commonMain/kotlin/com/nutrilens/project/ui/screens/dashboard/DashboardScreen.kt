package com.nutrilens.project.ui.screens.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.FreeBreakfast
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutrilens.project.data.model.MealSummaryResponse
import com.nutrilens.project.data.model.NutritionProfile
import com.nutrilens.project.getCurrentFormattedDate
import com.nutrilens.project.ui.theme.DarkGreen
import com.nutrilens.project.ui.theme.Gray
import com.nutrilens.project.ui.theme.LimeGreen
import com.nutrilens.project.ui.theme.White

private val CardGreenBg = Color(0xFFF1F8E9)
private val TrackGray = Color(0xFFE8E8E8)
private val MacroBg = Color(0xFFF5F5F5)
private val LightGrayText = Color(0xFFBDBDBD)

private val MealCircleColors = listOf(
    Color(0xFFFFF3E0),
    Color(0xFFE8F5E9),
    Color(0xFFE3F2FD),
    Color(0xFFFCE4EC)
)

private val MealIconColors = listOf(
    Color(0xFFE65100),
    Color(0xFF2E7D32),
    Color(0xFF1565C0),
    Color(0xFFC62828)
)

private data class MealInfo(
    val name: String,
    val icon: ImageVector,
    val mealType: String,
)

private val meals = listOf(
    MealInfo("Desayuno", Icons.Outlined.WbSunny, "BREAKFAST"),
    MealInfo("Almuerzo", Icons.Outlined.Restaurant, "LUNCH"),
    MealInfo("Cena", Icons.Outlined.DarkMode, "DINNER"),
    MealInfo("Snack", Icons.Outlined.FreeBreakfast, "SNACK")
)

@Composable
fun DashboardScreen(
    token: String?,
    dashboardViewModel: DashboardViewModel = viewModel { DashboardViewModel() }
) {
    val uiState by dashboardViewModel.uiState.collectAsState()

    LaunchedEffect(token) {
        if (token != null) {
            dashboardViewModel.loadProfile(token)
        } else {
            dashboardViewModel.setNotLoading()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = LimeGreen
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 100.dp)
            ) {
                if (uiState.error != null) {
                    Text(
                        text = uiState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                HeaderRow(uiState.displayName, uiState.goal)
                Spacer(modifier = Modifier.height(24.dp))
                ProgressCard(summary = uiState.summary)
                Spacer(modifier = Modifier.height(28.dp))
                MealsSection(mealsNutrition = uiState.mealsNutrition)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HeaderRow(name: String?, goal: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Hola,",
                fontSize = 16.sp,
                color = Gray
            )
            Text(
                text = name ?: "Usuario",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )
        }
        GoalBadge(goal = goal)
    }
}

@Composable
private fun GoalBadge(goal: String?) {
    val goalText = when (goal) {
        "LOSE_WEIGHT" -> "Bajar de peso"
        "MAINTAIN_WEIGHT" -> "Mantener mi peso"
        "GAIN_MUSCLE" -> "Ganar masa muscular"
        else -> "Objetivo"
    }
    val goalIcon = when (goal) {
        "GAIN_MUSCLE" -> Icons.Outlined.FitnessCenter
        "LOSE_WEIGHT" -> Icons.Outlined.Whatshot
        "MAINTAIN_WEIGHT" -> Icons.Outlined.MonitorWeight
        else -> Icons.Outlined.Star
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1A1A1A))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = goalIcon,
            contentDescription = null,
            tint = LimeGreen,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = goalText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProgressCard(summary: MealSummaryResponse?) {
    val progress = summary?.let {
        (it.calorieProgressPercentage / 100f).toFloat().coerceIn(0f, 1f)
    } ?: 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(CardGreenBg)
            .padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.DateRange,
                contentDescription = null,
                tint = DarkGreen.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = getCurrentFormattedDate(),
                fontSize = 13.sp,
                color = DarkGreen.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DonutChart(percentage = progress)
            Spacer(modifier = Modifier.width(24.dp))
            Column {
                Text(
                    text = "${summary?.totalCalories ?: 0}",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen,
                    lineHeight = 40.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(LimeGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "de ${summary?.calorieGoal ?: 0} kcal",
                        fontSize = 14.sp,
                        color = Gray
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        MacrosRow(summary = summary)
    }
}

@Composable
private fun DonutChart(percentage: Float) {
    Box(
        modifier = Modifier.size(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val halfStroke = strokeWidth / 2
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(halfStroke, halfStroke)
            drawArc(
                color = TrackGray,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (percentage > 0f) {
                drawArc(
                    color = LimeGreen,
                    startAngle = -90f,
                    sweepAngle = percentage * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = "${(percentage * 100).toInt()}%",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )
    }
}

@Composable
private fun MacrosRow(summary: MealSummaryResponse?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MacroBadge(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.FitnessCenter,
            label = "Prote\u00ednas",
            value = formatMacro(summary?.totalProtein)
        )
        MacroBadge(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.Bolt,
            label = "Carbos",
            value = formatMacro(summary?.totalCarbs)
        )
        MacroBadge(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.WaterDrop,
            label = "Grasas",
            value = formatMacro(summary?.totalFats)
        )
    }
}

private fun formatMacro(value: Double?): String {
    if (value == null) return "0.0g"
    val rounded = (value * 10).toInt() / 10.0
    return "${rounded}g"
}

@Composable
private fun MacroBadge(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MacroBg)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DarkGreen.copy(alpha = 0.6f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = label,
                fontSize = 10.sp,
                color = Gray,
                lineHeight = 12.sp
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkGreen,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun MealsSection(mealsNutrition: Map<String, NutritionProfile>) {
    Column {
        Text(
            text = "Comidas de hoy",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )
        Spacer(modifier = Modifier.height(14.dp))
        meals.forEachIndexed { index, meal ->
            val nutrition = mealsNutrition[meal.mealType]
            MealCard(
                meal = meal,
                circleColor = MealCircleColors[index],
                iconColor = MealIconColors[index],
                kcal = nutrition?.calories ?: 0,
                protein = nutrition?.protein ?: 0.0,
                carbs = nutrition?.carbs ?: 0.0,
                fat = nutrition?.fats ?: 0.0
            )
            if (index < meals.lastIndex) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun MealCard(
    meal: MealInfo,
    circleColor: Color,
    iconColor: Color,
    kcal: Int,
    protein: Double,
    carbs: Double,
    fat: Double
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = meal.icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = meal.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkGreen
            )
            Text(
                text = "$kcal kcal",
                fontSize = 14.sp,
                color = Gray
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            MacroColumn(label = "P", value = formatMacro(protein))
            Spacer(modifier = Modifier.width(16.dp))
            MacroColumn(label = "C", value = formatMacro(carbs))
            Spacer(modifier = Modifier.width(16.dp))
            MacroColumn(label = "G", value = formatMacro(fat))
        }
    }
}

@Composable
private fun MacroColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = LightGrayText,
            lineHeight = 14.sp
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = DarkGreen,
            lineHeight = 18.sp
        )
    }
}
