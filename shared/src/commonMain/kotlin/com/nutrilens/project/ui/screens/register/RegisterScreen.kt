package com.nutrilens.project.ui.screens.register

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutrilens.project.platform.BackPressHandler
import com.nutrilens.project.ui.theme.DarkGreen
import com.nutrilens.project.ui.theme.Gray
import com.nutrilens.project.ui.theme.LimeGreen

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: (String) -> Unit,
    registerViewModel: RegisterViewModel = viewModel { RegisterViewModel() }
) {
    val uiState by registerViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        registerViewModel.events.collect { event ->
            when (event) {
                is RegisterEvent.Success -> onRegisterSuccess(event.token)
            }
        }
    }

    BackPressHandler(enabled = true) {
        if (uiState.currentStep == 0) {
            onNavigateToLogin()
        } else {
            registerViewModel.previousStep()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize().systemBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (uiState.currentStep == 0) {
            StepCreateAccount(
                uiState = uiState,
                viewModel = registerViewModel,
                onNavigateToLogin = onNavigateToLogin
            )
        } else {
            OnboardingStep(
                uiState = uiState,
                viewModel = registerViewModel
            )
        }
    }
}

@Composable
private fun StepCreateAccount(
    uiState: RegisterUiState,
    viewModel: RegisterViewModel,
    onNavigateToLogin: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "\u00a1Crea tu cuenta!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Comienza tu viaje hacia una vida m\u00e1s saludable",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(36.dp))

        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChanged,
                placeholder = { Text("Nombre completo") },
                leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = fieldColors()
            )

            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChanged,
                placeholder = { Text("Correo electr\u00f3nico") },
                leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = fieldColors()
            )

            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChanged,
                placeholder = { Text("Contrase\u00f1a") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = fieldColors()
            )

            OutlinedTextField(
                value = uiState.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChanged,
                placeholder = { Text("Confirmar contrase\u00f1a") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                trailingIcon = {
                    IconButton(onClick = { confirmVisible = !confirmVisible }) {
                        Icon(
                            if (confirmVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { viewModel.nextStep() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = fieldColors()
            )
        }

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.error!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.nextStep() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LimeGreen,
                contentColor = DarkGreen
            )
        ) {
            Text(
                "Siguiente",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "\u00bfYa tienes una cuenta? ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Inicia sesi\u00f3n",
                modifier = Modifier.clickable { onNavigateToLogin() },
                color = DarkGreen,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun OnboardingStep(
    uiState: RegisterUiState,
    viewModel: RegisterViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            progress = { (uiState.currentStep).toFloat() / (viewModel.totalSteps - 1) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = LimeGreen,
            trackColor = Color(0xFFEEEEEE)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = viewModel.getStepTitle(uiState.currentStep),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = uiState.currentStep,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInVertically(
                        animationSpec = tween(300),
                        initialOffsetY = { fullHeight -> direction * fullHeight }
                    ) + fadeIn(animationSpec = tween(300)))
                        .togetherWith(
                            slideOutVertically(
                                animationSpec = tween(300),
                                targetOffsetY = { fullHeight -> -direction * fullHeight }
                            ) + fadeOut(animationSpec = tween(300))
                        )
                },
                label = "stepTransition"
            ) { step ->
                when (step) {
                    1 -> StepPhysicalData(uiState, viewModel)
                    2 -> StepGoal(uiState, viewModel)
                    3 -> StepActivityLevel(uiState, viewModel)
                    4 -> StepFoodPreference(uiState, viewModel)
                }
            }
        }

        if (uiState.error != null) {
            Text(
                text = uiState.error!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (uiState.currentStep > 1 && uiState.currentStep < viewModel.totalSteps - 1) {
                Button(
                    onClick = { viewModel.previousStep() },
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = DarkGreen
                    )
                ) {
                    Icon(
                        Icons.Default.Remove,
                        contentDescription = "Atr\u00e1s",
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(56.dp))
            }

            if (uiState.currentStep < viewModel.totalSteps - 1) {
                Button(
                    onClick = { viewModel.nextStep() },
                    modifier = Modifier
                        .height(56.dp)
                        .width(160.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeGreen,
                        contentColor = DarkGreen
                    )
                ) {
                    Text(
                        "Siguiente",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                Button(
                    onClick = { viewModel.register() },
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .height(56.dp)
                        .width(180.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeGreen,
                        contentColor = DarkGreen
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = DarkGreen,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Crear cuenta",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepPhysicalData(
    uiState: RegisterUiState,
    viewModel: RegisterViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PhysicalStepper(
            label = "Edad",
            value = uiState.age,
            unit = "a\u00f1os",
            onIncrement = viewModel::incrementAge,
            onDecrement = viewModel::decrementAge
        )

        Spacer(modifier = Modifier.height(40.dp))

        PhysicalStepper(
            label = "Peso",
            value = uiState.weight,
            unit = "kg",
            onIncrement = viewModel::incrementWeight,
            onDecrement = viewModel::decrementWeight
        )

        Spacer(modifier = Modifier.height(40.dp))

        PhysicalStepper(
            label = "Estatura",
            value = uiState.height,
            unit = "cm",
            onIncrement = viewModel::incrementHeight,
            onDecrement = viewModel::decrementHeight
        )
    }
}

@Composable
private fun PhysicalStepper(
    label: String,
    value: String,
    unit: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0F0F0))
            ) {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = "Disminuir",
                    tint = DarkGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(32.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = value,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.width(32.dp))

            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0F0F0))
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Aumentar",
                    tint = DarkGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun StepGoal(
    uiState: RegisterUiState,
    viewModel: RegisterViewModel
) {
    val options = listOf(
        SelectionOption("Bajar de peso", Icons.Outlined.Whatshot, "Bajar de peso"),
        SelectionOption("Mantener mi peso", Icons.Outlined.MonitorWeight, "Mantener mi peso"),
        SelectionOption("Ganar masa muscular", Icons.Outlined.FitnessCenter, "Ganar masa muscular")
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        options.forEach { option ->
            SelectionCard(
                icon = option.icon,
                title = option.title,
                description = null,
                selected = uiState.goal == option.value,
                onClick = { viewModel.onGoalChanged(option.value) }
            )
        }
    }
}

@Composable
private fun StepActivityLevel(
    uiState: RegisterUiState,
    viewModel: RegisterViewModel
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SelectionCard(
            icon = null,
            title = "Bajo",
            description = "Camino poco o paso mucho tiempo sentado",
            selected = uiState.activityLevel == "Bajo",
            onClick = { viewModel.onActivityLevelChanged("Bajo") },
            customIcon = { BedIcon() }
        )
        SelectionCard(
            icon = Icons.Default.PlayArrow,
            title = "Medio",
            description = "Me muevo seguido durante el d\u00eda",
            selected = uiState.activityLevel == "Medio",
            onClick = { viewModel.onActivityLevelChanged("Medio") }
        )
        SelectionCard(
            icon = Icons.Default.Favorite,
            title = "Alto",
            description = "Entreno varias veces por semana",
            selected = uiState.activityLevel == "Alto",
            onClick = { viewModel.onActivityLevelChanged("Alto") }
        )
    }
}

@Composable
private fun StepFoodPreference(
    uiState: RegisterUiState,
    viewModel: RegisterViewModel
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SelectionCard(
            icon = Icons.Default.Star,
            title = "Normal",
            description = null,
            selected = uiState.preference == "Normal",
            onClick = { viewModel.onPreferenceChanged("Normal") }
        )
        SelectionCard(
            icon = null,
            title = "Vegetariana",
            description = null,
            selected = uiState.preference == "Vegetariana",
            onClick = { viewModel.onPreferenceChanged("Vegetariana") },
            customIcon = { LeafIconSmall() }
        )
    }
}

private data class SelectionOption(
    val title: String,
    val icon: ImageVector,
    val value: String
)

@Composable
private fun SelectionCard(
    icon: ImageVector?,
    title: String,
    description: String?,
    selected: Boolean,
    onClick: () -> Unit,
    customIcon: (@Composable () -> Unit)? = null
) {
    val borderColor = if (selected) LimeGreen else Color(0xFFE8E8E8)
    val bgColor = if (selected) LimeGreen.copy(alpha = 0.08f) else Color.White
    val iconTint = if (selected) LimeGreen else Gray

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (customIcon != null) {
            customIcon()
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = DarkGreen
            )
            if (description != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Gray
                )
            }
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(LimeGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = DarkGreen,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun BedIcon() {
    Canvas(modifier = Modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val strokeW = 2.dp.toPx()

        drawRoundRect(
            color = Gray,
            topLeft = Offset(w * 0.15f, h * 0.3f),
            size = Size(w * 0.7f, h * 0.5f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawLine(
            color = Gray,
            start = Offset(w * 0.25f, h * 0.55f),
            end = Offset(w * 0.45f, h * 0.55f),
            strokeWidth = strokeW
        )
        drawLine(
            color = Gray,
            start = Offset(w * 0.55f, h * 0.55f),
            end = Offset(w * 0.75f, h * 0.55f),
            strokeWidth = strokeW
        )
        drawCircle(
            color = Gray,
            radius = 4.dp.toPx(),
            center = Offset(w * 0.3f, h * 0.7f)
        )
        drawCircle(
            color = Gray,
            radius = 4.dp.toPx(),
            center = Offset(w * 0.7f, h * 0.7f)
        )
    }
}

@Composable
private fun LeafIconSmall() {
    Canvas(modifier = Modifier.size(28.dp)) {
        val cX = size.width / 2f
        val cY = size.height / 2f
        val lw = size.width * 0.4f
        val lh = size.height * 0.45f

        val path = Path().apply {
            moveTo(cX, cY - lh)
            cubicTo(cX + lw, cY - lh * 0.3f, cX + lw * 0.9f, cY + lh * 0.3f, cX, cY + lh)
            cubicTo(cX - lw * 0.9f, cY + lh * 0.3f, cX - lw, cY - lh * 0.3f, cX, cY - lh)
            close()
        }
        drawPath(path, color = Gray)

        drawLine(
            color = Gray,
            start = Offset(cX, cY - lh * 0.6f),
            end = Offset(cX, cY + lh * 0.6f),
            strokeWidth = 1.8f
        )
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LimeGreen,
    unfocusedBorderColor = DarkGreen.copy(alpha = 0.2f),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
