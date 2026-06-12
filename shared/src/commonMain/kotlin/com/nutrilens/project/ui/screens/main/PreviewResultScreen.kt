package com.nutrilens.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutrilens.project.data.model.MealAnalyzeResponse
import com.nutrilens.project.ui.theme.*

@Composable
fun PreviewResultScreen(
    imageBytes: ByteArray?,
    result: MealAnalyzeResponse?,
    onBack: () -> Unit,
    onDiscard: () -> Unit,
    onConfirm: () -> Unit
) {
    val nutrition = result?.nutritionProfile

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Atrás",
                    tint = DarkGreen
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = if (result != null) "¡Alimento detectado!" else "Procesando...",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (imageBytes != null && imageBytes.isNotEmpty()) {
                val isAudio = result?.mediaType == "AUDIO"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF0F0F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (isAudio) Icons.Outlined.Mic else Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = Gray.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isAudio) "Audio procesado" else "Foto capturada",
                            fontSize = 14.sp,
                            color = Gray
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            if (result != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF1F8E9))
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${nutrition?.calories ?: 0} kcal",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen
                        )
                        Text(
                            text = "Calorías totales",
                            fontSize = 14.sp,
                            color = Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MacroCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.FitnessCenter,
                        label = "Proteínas",
                        value = "${nutrition?.protein ?: 0.0}g"
                    )
                    MacroCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Bolt,
                        label = "Carbohidratos",
                        value = "${nutrition?.carbs ?: 0.0}g"
                    )
                    MacroCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.WaterDrop,
                        label = "Grasas",
                        value = "${nutrition?.fats ?: 0.0}g"
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Alimentos detectados",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )
                Spacer(modifier = Modifier.height(12.dp))

                DetectedFoodItem(
                    icon = Icons.Outlined.Restaurant,
                    name = "Comida registrada",
                    detail = "${nutrition?.calories ?: 0} kcal · ${nutrition?.protein ?: 0.0}g proteína"
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDiscard,
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkGreen),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, StrokeGray)
            ) {
                Text("Descartar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onConfirm,
                modifier = Modifier.weight(1.5f).height(54.dp),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = DarkGreen)
            ) {
                Text(
                    "Confirmar y agregar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MacroCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF5F5F5))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = DarkGreen.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
        Text(label, fontSize = 11.sp, color = Gray)
    }
}

@Composable
private fun DetectedFoodItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    name: String,
    detail: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF9F9F9))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LimeGreen.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = DarkGreen, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = DarkGreen)
            Text(detail, fontSize = 13.sp, color = Gray)
        }
    }
}
