package com.nutrilens.project.ui.screens.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.nutrilens.project.data.model.UserUpdateRequest
import com.nutrilens.project.ui.theme.*

sealed class ProfileRoute {
    data object Main : ProfileRoute()
    data object PersonalInfo : ProfileRoute()
    data object FoodPreference : ProfileRoute()
    data object ActivityLevel : ProfileRoute()
    data object Appearance : ProfileRoute()
}

@Composable
fun ProfileScreen(
    token: String? = null,
    onLogout: () -> Unit = {},
    onEditPhoto: () -> Unit = {}
) {
    var profileRoute by remember { mutableStateOf<ProfileRoute>(ProfileRoute.Main) }
    val profileViewModel: ProfileViewModel = viewModel { ProfileViewModel() }
    val uiState by profileViewModel.uiState.collectAsState()

    LaunchedEffect(token) {
        if (token != null && uiState.isLoading) {
            profileViewModel.loadProfile(token)
        }
    }

    AnimatedContent(
        targetState = profileRoute,
        transitionSpec = {
            (slideInHorizontally(animationSpec = tween(280)) + fadeIn(animationSpec = tween(280)))
                .togetherWith(slideOutHorizontally(animationSpec = tween(280)) + fadeOut(animationSpec = tween(280)))
        },
        label = "profileTransition"
    ) { route ->
        when (route) {
            is ProfileRoute.Main -> ProfileMainContent(
                uiState = uiState,
                onNavigate = { profileRoute = it },
                onLogout = onLogout,
                onEditPhoto = onEditPhoto
            )
            is ProfileRoute.PersonalInfo -> PersonalInfoScreen(
                token = token,
                uiState = uiState,
                viewModel = profileViewModel,
                onBack = { profileRoute = ProfileRoute.Main }
            )
            is ProfileRoute.FoodPreference -> FoodPreferenceScreen(
                currentValue = uiState.preference,
                onSave = { newValue ->
                    token?.let {
                        val request = buildUpdateRequest(uiState, preference = newValue)
                        profileViewModel.updateProfile(it, request) {
                            profileRoute = ProfileRoute.Main
                        }
                    }
                },
                isSaving = uiState.isSaving,
                onBack = { profileRoute = ProfileRoute.Main }
            )
            is ProfileRoute.ActivityLevel -> ActivityLevelScreen(
                currentValue = uiState.activityLevel,
                onSave = { newValue ->
                    token?.let {
                        val request = buildUpdateRequest(uiState, activityLevel = newValue)
                        profileViewModel.updateProfile(it, request) {
                            profileRoute = ProfileRoute.Main
                        }
                    }
                },
                isSaving = uiState.isSaving,
                onBack = { profileRoute = ProfileRoute.Main }
            )
            is ProfileRoute.Appearance -> AppearanceScreen(
                onBack = { profileRoute = ProfileRoute.Main }
            )
        }
    }
}

private fun isApiFormat(value: String): Boolean =
    value.isNotBlank() && value.all { it.isUpperCase() || it == '_' }

private fun mapGoal(value: String): String = when {
    value.isBlank() -> "MAINTAIN_WEIGHT"
    isApiFormat(value) -> value
    else -> when (value) {
        "Bajar de peso" -> "LOSE_WEIGHT"
        "Mantener mi peso" -> "MAINTAIN_WEIGHT"
        "Ganar masa muscular" -> "GAIN_MUSCLE"
        else -> "MAINTAIN_WEIGHT"
    }
}

private fun mapActivity(value: String): String = when {
    value.isBlank() -> "MEDIUM"
    isApiFormat(value) -> value
    else -> when (value) {
        "Bajo" -> "LOW"
        "Medio" -> "MEDIUM"
        "Alto" -> "HIGH"
        else -> "MEDIUM"
    }
}

private fun mapPreference(value: String): String = when {
    value.isBlank() -> "NORMAL"
    isApiFormat(value) -> value
    else -> when (value) {
        "Vegetariana" -> "VEGETARIANO"
        "Vegana" -> "VEGANO"
        else -> "NORMAL"
    }
}

private fun buildUpdateRequest(
    uiState: ProfileUiState,
    displayName: String? = null,
    weight: Float? = null,
    height: Float? = null,
    age: Int? = null,
    preference: String? = null,
    meals: Int? = null,
    goal: String? = null,
    activityLevel: String? = null
): UserUpdateRequest {
    val goalMapped = mapGoal(goal ?: uiState.goal ?: "")
    val activityMapped = mapActivity(activityLevel ?: uiState.activityLevel ?: "")
    val preferenceMapped = mapPreference(preference ?: uiState.preference ?: "")
    return UserUpdateRequest(
        displayName = displayName ?: uiState.displayName ?: "",
        avatarUrl = uiState.avatarUrl,
        weight = weight ?: uiState.weight ?: 0f,
        height = height ?: uiState.height ?: 0f,
        age = age ?: uiState.age ?: 0,
        preference = preferenceMapped,
        meals = meals ?: uiState.meals ?: 3,
        goal = goalMapped,
        activityLevel = activityMapped
    )
}

@Composable
private fun ProfileMainContent(
    uiState: ProfileUiState,
    onNavigate: (ProfileRoute) -> Unit,
    onLogout: () -> Unit,
    onEditPhoto: () -> Unit = {}
) {
    val colors = LocalThemeColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        ProfileHeader(
            displayName = uiState.displayName ?: "Usuario",
            goal = uiState.goal,
            avatarUrl = uiState.avatarUrl,
            isLoading = uiState.isLoading,
            onLogout = onLogout,
            onEditProfile = { onNavigate(ProfileRoute.PersonalInfo) },
            onEditPhoto = onEditPhoto
        )
        CalorieGoalCard(calorieGoal = uiState.calorieGoal)
        OptionsList(onNavigate = onNavigate)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileHeader(
    displayName: String,
    goal: String?,
    avatarUrl: String?,
    isLoading: Boolean,
    onLogout: () -> Unit,
    onEditProfile: () -> Unit,
    onEditPhoto: () -> Unit = {}
) {
    val colors = LocalThemeColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = colors.limeGreen,
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            )
            .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            IconButton(
                onClick = onEditProfile,
                modifier = Modifier
                    .size(36.dp)
                    .background(colors.white.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Editar",
                    tint = colors.darkGreen,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = onLogout,
                modifier = Modifier
                    .size(36.dp)
                    .background(colors.white.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Logout,
                    contentDescription = "Cerrar sesi\u00f3n",
                    tint = colors.darkGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(colors.white, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl != null) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Foto de perfil",
                        modifier = Modifier.size(80.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Foto de perfil",
                        tint = colors.gray,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Text(
                    text = "Cargando...",
                    fontSize = 16.sp,
                    color = colors.darkGreen.copy(alpha = 0.7f)
                )
            } else {
                Text(
                    text = displayName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.darkGreen
                )

                if (goal != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val goalLabel = when (goal) {
                        "LOSE_WEIGHT" -> "Bajar de peso"
                        "MAINTAIN_WEIGHT" -> "Mantener mi peso"
                        "GAIN_MUSCLE" -> "Ganar masa muscular"
                        else -> goal
                    }
                    Text(
                        text = goalLabel,
                        fontSize = 13.sp,
                        color = colors.darkGreen.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.widthIn(min = 160.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.darkGreen,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = "Editar perfil",
                        modifier = Modifier
                            .clickable { onEditProfile() }
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.white,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CalorieGoalCard(calorieGoal: Int?) {
    val colors = LocalThemeColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        shape = RoundedCornerShape(24.dp),
        color = colors.cardBackground,
        shadowElevation = 6.dp,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colors.lightGray, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    tint = colors.darkGreen,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Objetivo cal\u00f3rico diario",
                    fontSize = 14.sp,
                    color = colors.gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${calorieGoal ?: 0} kcal",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.darkGreen
                )
            }
        }
    }
}

@Composable
private fun OptionsList(
    onNavigate: (ProfileRoute) -> Unit
) {
    val colors = LocalThemeColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        color = colors.cardBackground,
        shadowElevation = 6.dp,
        tonalElevation = 2.dp
    ) {
        Column {
            OptionRow(
                icon = Icons.Outlined.Person,
                title = "Informaci\u00f3n personal",
                onClick = { onNavigate(ProfileRoute.PersonalInfo) }
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.lightGray,
                thickness = 1.dp
            )
            OptionRow(
                icon = Icons.Outlined.Restaurant,
                title = "Preferencia alimentaria",
                onClick = { onNavigate(ProfileRoute.FoodPreference) }
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.lightGray,
                thickness = 1.dp
            )
            OptionRow(
                icon = Icons.Outlined.DirectionsRun,
                title = "Nivel de actividad",
                onClick = { onNavigate(ProfileRoute.ActivityLevel) }
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.lightGray,
                thickness = 1.dp
            )
            OptionRow(
                icon = Icons.Outlined.Palette,
                title = "Apariencia",
                onClick = { onNavigate(ProfileRoute.Appearance) }
            )
        }
    }
}

@Composable
private fun OptionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    val colors = LocalThemeColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(colors.lightGray, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.darkGreen,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = colors.darkGreen
        )

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = colors.gray,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun PersonalInfoScreen(
    token: String?,
    uiState: ProfileUiState,
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    val colors = LocalThemeColors.current

    var displayName by remember { mutableStateOf(uiState.displayName ?: "") }
    var weight by remember { mutableStateOf((uiState.weight ?: 0f).toString()) }
    var height by remember { mutableStateOf((uiState.height ?: 0f).toString()) }
    var age by remember { mutableStateOf((uiState.age ?: 0).toString()) }
    var meals by remember { mutableStateOf((uiState.meals ?: 3).toString()) }
    var selectedGoal by remember { mutableStateOf(uiState.goal ?: "MAINTAIN_WEIGHT") }
    var currentAvatarUrl by remember { mutableStateOf(uiState.avatarUrl) }

    LaunchedEffect(uiState) {
        displayName = uiState.displayName ?: ""
        weight = (uiState.weight ?: 0f).toString()
        height = (uiState.height ?: 0f).toString()
        age = (uiState.age ?: 0).toString()
        meals = (uiState.meals ?: 3).toString()
        selectedGoal = uiState.goal ?: "MAINTAIN_WEIGHT"
        currentAvatarUrl = uiState.avatarUrl
    }

    val goals = listOf(
        Triple("Bajar de peso", Icons.Outlined.Whatshot, "LOSE_WEIGHT"),
        Triple("Mantener mi peso", Icons.Outlined.MonitorWeight, "MAINTAIN_WEIGHT"),
        Triple("Ganar masa muscular", Icons.Outlined.FitnessCenter, "GAIN_MUSCLE")
    )

    val pickImage = com.nutrilens.project.ui.components.rememberGalleryImagePicker(
        onImagePicked = { bytes ->
            token?.let {
                viewModel.uploadPhoto(it, bytes) { url ->
                    currentAvatarUrl = url
                }
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.lightGray)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Volver",
                    tint = colors.darkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Informaci\u00f3n personal",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.darkGreen
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(colors.lightGray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (currentAvatarUrl != null) {
                        coil3.compose.AsyncImage(
                            model = currentAvatarUrl,
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.size(96.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else if (uiState.avatarUrl != null) {
                        coil3.compose.AsyncImage(
                            model = uiState.avatarUrl,
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.size(96.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Foto de perfil",
                            tint = colors.gray,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(32.dp)
                            .offset(x = 4.dp, y = 4.dp)
                            .clip(CircleShape)
                            .background(colors.limeGreen)
                            .clickable { pickImage() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = "Cambiar foto",
                            tint = colors.darkGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.limeGreen,
                    unfocusedBorderColor = colors.strokeGray,
                    cursorColor = colors.limeGreen
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { v -> if (v.all { c -> c.isDigit() || c == '.' }) weight = v },
                    label = { Text("Peso (kg)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.limeGreen,
                        unfocusedBorderColor = colors.strokeGray,
                        cursorColor = colors.limeGreen
                    )
                )
                OutlinedTextField(
                    value = height,
                    onValueChange = { v -> if (v.all { c -> c.isDigit() || c == '.' }) height = v },
                    label = { Text("Altura (cm)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.limeGreen,
                        unfocusedBorderColor = colors.strokeGray,
                        cursorColor = colors.limeGreen
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = age,
                    onValueChange = { v -> if (v.all { it.isDigit() }) age = v },
                    label = { Text("Edad") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.limeGreen,
                        unfocusedBorderColor = colors.strokeGray,
                        cursorColor = colors.limeGreen
                    )
                )
                OutlinedTextField(
                    value = meals,
                    onValueChange = { v -> if (v.all { it.isDigit() }) meals = v },
                    label = { Text("Comidas/d\u00eda") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.limeGreen,
                        unfocusedBorderColor = colors.strokeGray,
                        cursorColor = colors.limeGreen
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Objetivo",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.darkGreen
            )

            Spacer(modifier = Modifier.height(10.dp))

            goals.forEach { (label, icon, value) ->
                val isSelected = selectedGoal == value
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) colors.limeGreen else colors.strokeGray,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .background(if (isSelected) colors.limeGreen.copy(alpha = 0.08f) else colors.cardBackground)
                        .clickable { selectedGoal = value }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(colors.lightGray, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) colors.limeGreen else colors.gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = colors.darkGreen
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = colors.limeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    token?.let {
                        val request = buildUpdateRequest(
                            uiState,
                            displayName = displayName,
                            weight = weight.toFloatOrNull(),
                            height = height.toFloatOrNull(),
                            age = age.toIntOrNull(),
                            meals = meals.toIntOrNull(),
                            goal = selectedGoal
                        )
                        viewModel.updateProfile(it, request) { onBack() }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.limeGreen,
                    contentColor = colors.darkGreen
                ),
                enabled = !uiState.isSaving
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = colors.darkGreen,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Guardar cambios",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FoodPreferenceScreen(
    currentValue: String?,
    onSave: (String) -> Unit,
    isSaving: Boolean,
    onBack: () -> Unit
) {
    val colors = LocalThemeColors.current
    val apiToDisplay = mapOf("NORMAL" to "Normal", "VEGETARIANO" to "Vegetariana")
    val initialDisplay = currentValue?.let { apiToDisplay[it] } ?: "Normal"
    var selected by remember { mutableStateOf(initialDisplay) }

    LaunchedEffect(currentValue) {
        selected = currentValue?.let { apiToDisplay[it] } ?: "Normal"
    }

    val options = listOf(
        "Normal" to Icons.Outlined.Star,
        "Vegetariana" to null
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.lightGray)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Volver",
                    tint = colors.darkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Preferencia alimentaria",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.darkGreen
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            options.forEach { (label, icon) ->
                val isSelected = selected == label
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) colors.limeGreen else colors.strokeGray,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .background(if (isSelected) colors.limeGreen.copy(alpha = 0.08f) else colors.cardBackground)
                        .clickable { selected = label }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(colors.lightGray, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) colors.limeGreen else colors.gray,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = "\uD83C\uDF31",
                                fontSize = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = colors.darkGreen
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = colors.limeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { onSave(selected) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.limeGreen,
                    contentColor = colors.darkGreen
                ),
                enabled = !isSaving && selected != (currentValue ?: "Normal")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = colors.darkGreen,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Guardar preferencia",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ActivityLevelScreen(
    currentValue: String?,
    onSave: (String) -> Unit,
    isSaving: Boolean,
    onBack: () -> Unit
) {
    val colors = LocalThemeColors.current
    val apiToDisplay = mapOf("LOW" to "Bajo", "MEDIUM" to "Medio", "HIGH" to "Alto")
    val initialDisplay = currentValue?.let { apiToDisplay[it] } ?: "Medio"
    var selected by remember { mutableStateOf(initialDisplay) }

    LaunchedEffect(currentValue) {
        selected = currentValue?.let { apiToDisplay[it] } ?: "Medio"
    }

    val options = listOf(
        Triple("Bajo", Icons.Outlined.Bedtime, "Camino poco o paso mucho tiempo sentado"),
        Triple("Medio", Icons.Outlined.PlayArrow, "Me muevo seguido durante el d\u00eda"),
        Triple("Alto", Icons.Outlined.Favorite, "Entreno varias veces por semana")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.lightGray)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Volver",
                    tint = colors.darkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Nivel de actividad",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.darkGreen
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            options.forEach { (label, icon, desc) ->
                val isSelected = selected == label
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) colors.limeGreen else colors.strokeGray,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .background(if (isSelected) colors.limeGreen.copy(alpha = 0.08f) else colors.cardBackground)
                        .clickable { selected = label }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(colors.lightGray, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) colors.limeGreen else colors.gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = colors.darkGreen
                        )
                        Text(
                            text = desc,
                            fontSize = 12.sp,
                            color = colors.gray
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = colors.limeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { onSave(selected) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.limeGreen,
                    contentColor = colors.darkGreen
                ),
                enabled = !isSaving && selected != (currentValue ?: "Medio")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = colors.darkGreen,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Guardar nivel de actividad",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AppearanceScreen(
    onBack: () -> Unit
) {
    val colors = LocalThemeColors.current
    val currentThemeIndex = LocalThemeIndex.current
    val onThemeChange = LocalOnThemeChange.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.lightGray)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Volver",
                    tint = colors.darkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Apariencia",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.darkGreen
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.cardBackground,
                shadowElevation = 6.dp,
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    AppTheme.entries.forEachIndexed { index, theme ->
                        val themeColors = themeColorMap[theme] ?: ClassicColors
                        val isSelected = index == currentThemeIndex

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onThemeChange?.invoke(index) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(themeColors.limeGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = themeColors.darkGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Text(
                                text = theme.label,
                                modifier = Modifier.weight(1f),
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) colors.darkGreen else colors.gray
                            )

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.limeGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (index < AppTheme.entries.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                color = colors.lightGray,
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Vista previa",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.darkGreen
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.cardBackground,
                shadowElevation = 4.dp,
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.limeGreen, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.white),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = colors.gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Vista previa",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.darkGreen
                            )
                            Text(
                                text = "As\u00ed se ver\u00e1 la interfaz",
                                fontSize = 12.sp,
                                color = colors.darkGreen.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(colors.lightGray, RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .height(14.dp)
                                    .background(colors.lightGray, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.4f)
                                    .height(24.dp)
                                    .background(colors.lightGray, RoundedCornerShape(4.dp))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(colors.lightGray, RoundedCornerShape(14.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
