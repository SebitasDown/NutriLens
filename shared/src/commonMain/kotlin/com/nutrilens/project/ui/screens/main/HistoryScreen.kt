package com.nutrilens.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutrilens.project.data.api.MealsApi
import com.nutrilens.project.data.model.MealAnalyzeResponse
import com.nutrilens.project.getTodayIsoDate
import com.nutrilens.project.ui.theme.*
import kotlinx.coroutines.launch

private data class DayEntry(
    val label: String,
    val date: String,
    val meals: List<MealAnalyzeResponse>,
    val totalKcal: Int
)

@Composable
fun HistoryScreen(
    token: String,
    onBack: () -> Unit
) {
    var history by remember { mutableStateOf<List<MealAnalyzeResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedDayOffset by remember { mutableIntStateOf(0) }
    var deleteTarget by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadHistory() {
        scope.launch {
            isLoading = true
            MealsApi.getHistory(token)
                .onSuccess { history = it }
            isLoading = false
        }
    }

    LaunchedEffect(token) {
        loadHistory()
    }

    val todayIso = getTodayIsoDate()
    val recentDays = remember(history) {
        val days = mutableListOf<DayEntry>()
        val grouped = history.groupBy { it.analyzedAt.substringBefore("T") }
        val sortedDays = grouped.keys.sortedDescending().take(30)

        for (dayIso in sortedDays) {
            val meals = grouped[dayIso]!!
            val totalKcal = meals.sumOf { it.nutritionProfile.calories }
            val label = when (dayIso) {
                todayIso -> "Hoy"
                else -> {
                    val parts = dayIso.split("-")
                    if (parts.size == 3) {
                        val months = listOf(
                            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
                        )
                        "${parts[2].toIntOrNull() ?: ""} de ${months.getOrNull(parts[1].toIntOrNull()?.minus(1) ?: 0) ?: ""}"
                    } else dayIso
                }
            }
            days.add(DayEntry(label, dayIso, meals, totalKcal))
        }
        days
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, top = 8.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Atrás", tint = DarkGreen)
            }
            Text(
                text = "Historial",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.FilterList,
                contentDescription = "Filtrar",
                tint = Gray,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        HorizontalDaySelector(
            days = recentDays.take(7).map { it.label },
            selectedIndex = selectedDayOffset,
            onSelected = { selectedDayOffset = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LimeGreen)
            }
        } else if (recentDays.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Restaurant,
                        contentDescription = null,
                        tint = Gray.copy(alpha = 0.4f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Aún no hay registros", fontSize = 18.sp, color = Gray, fontWeight = FontWeight.Medium)
                    Text("Tus comidas aparecerán aquí", fontSize = 14.sp, color = Gray.copy(alpha = 0.7f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val selectedDay = recentDays.getOrNull(selectedDayOffset)
                val daysToShow = if (selectedDay != null) listOf(selectedDay) else recentDays.take(1)

                for (day in daysToShow) {
                    item {
                        DaySectionHeader(label = day.label, date = day.date, totalKcal = day.totalKcal)
                    }
                    items(day.meals.sortedByDescending { it.analyzedAt }) { meal ->
                        MealHistoryCard(
                            meal = meal,
                            onDelete = { deleteTarget = meal.id }
                        )
                    }
                }

                if (selectedDay == null && recentDays.size > 1) {
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                    for (day in recentDays.drop(1).take(10)) {
                        item {
                            DaySectionHeader(label = day.label, date = day.date, totalKcal = day.totalKcal)
                        }
                        items(day.meals.sortedByDescending { it.analyzedAt }) { meal ->
                            MealHistoryCard(
                                meal = meal,
                                onDelete = { deleteTarget = meal.id }
                            )
                        }
                    }
                }
            }
        }
    }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Eliminar registro", fontWeight = FontWeight.Bold) },
            text = { Text("¿Estás seguro de eliminar este registro de comida?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            deleteTarget?.let { id ->
                                MealsApi.deleteMeal(token, id)
                            }
                            deleteTarget = null
                            loadHistory()
                        }
                    }
                ) {
                    Text("Eliminar", color = Color(0xFFE53935))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun HorizontalDaySelector(
    days: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        days.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) LimeGreen else Color(0xFFF0F0F0))
                    .clickable { onSelected(index) }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) DarkGreen else Gray
                )
            }
        }
    }
}

@Composable
private fun DaySectionHeader(label: String, date: String, totalKcal: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
            Text(date, fontSize = 13.sp, color = Gray)
        }
        Text(
            text = "$totalKcal kcal",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkGreen
        )
    }
}

@Composable
private fun MealHistoryCard(
    meal: MealAnalyzeResponse,
    onDelete: () -> Unit
) {
    val icon = when (meal.mediaType) {
        "AUDIO" -> Icons.Outlined.Mic
        else -> Icons.Outlined.CameraAlt
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF9F9F9))
            .padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(LimeGreen.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = DarkGreen, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = meal.mealType.lowercase().replaceFirstChar { it.uppercase() } + " - ${meal.nutritionProfile.calories} kcal",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkGreen
            )
            Text(
                text = formatMealTime(meal.analyzedAt),
                fontSize = 13.sp,
                color = Gray
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${meal.nutritionProfile.calories} kcal",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )
            Text(
                text = "P:${formatOneDecimal(meal.nutritionProfile.protein)} C:${formatOneDecimal(meal.nutritionProfile.carbs)} G:${formatOneDecimal(meal.nutritionProfile.fats)}",
                fontSize = 11.sp,
                color = Gray
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "Eliminar",
                tint = Gray.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun formatMealTime(iso: String): String {
    val timePart = iso.substringAfter("T").substringBefore(".").take(5)
    return timePart
}

private fun formatOneDecimal(value: Double): String {
    return ((value * 10).toInt() / 10.0).toString()
}
