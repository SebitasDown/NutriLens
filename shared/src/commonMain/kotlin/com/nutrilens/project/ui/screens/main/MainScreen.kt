package com.nutrilens.project.ui.screens.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutrilens.project.platform.BackPressHandler
import com.nutrilens.project.ui.screens.chat.ChatScreen
import com.nutrilens.project.ui.screens.chat.ChatViewModel
import com.nutrilens.project.ui.screens.dashboard.DashboardScreen
import com.nutrilens.project.ui.screens.profile.ProfileScreen
import com.nutrilens.project.ui.screens.recipes.RecipesScreen
import com.nutrilens.project.ui.screens.recipes.RecipeViewModel
import com.nutrilens.project.ui.theme.DarkGreen
import com.nutrilens.project.ui.theme.Gray
import com.nutrilens.project.ui.theme.LimeGreen
import com.nutrilens.project.ui.theme.LocalThemeColors
import com.nutrilens.project.ui.theme.White


sealed class CameraRoute {
    data object Options : CameraRoute()
    data object Capture : CameraRoute()
    data object Mic : CameraRoute()
    data class MealType(val fromAudio: Boolean = false) : CameraRoute()
    data class Preview(val imageBytes: ByteArray? = null) : CameraRoute()
    data object History : CameraRoute()
}

@Composable
fun MainScreen(
    token: String?,
    recipeViewModel: RecipeViewModel,
    chatViewModel: ChatViewModel,
    onRecipeClick: (String) -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }
    var tabHistory by remember { mutableStateOf(listOf<Int>()) }
    var cameraRoute by remember { mutableStateOf<CameraRoute>(CameraRoute.Options) }
    var capturedImageBytes by remember { mutableStateOf<ByteArray?>(null) }
    val cameraViewModel: CameraViewModel = androidx.lifecycle.viewmodel.compose.viewModel { CameraViewModel() }
    val cameraState by cameraViewModel.uiState.collectAsState()

    LaunchedEffect(selectedTab) {
        if (selectedTab != 2) {
            cameraRoute = CameraRoute.Options
        }
    }

    LaunchedEffect(cameraState.result) {
        if (cameraState.result != null && selectedTab == 2 && cameraRoute !is CameraRoute.Preview) {
            cameraRoute = CameraRoute.Preview(capturedImageBytes)
        }
    }

    LaunchedEffect(cameraState.error) {
        if (cameraState.error != null) {
            kotlinx.coroutines.delay(4000)
            cameraViewModel.dismissResult()
            if (selectedTab == 2) cameraRoute = CameraRoute.Options
        }
    }

    val isFullScreen = selectedTab == 2 && (cameraRoute is CameraRoute.Capture || cameraRoute is CameraRoute.Mic || cameraRoute is CameraRoute.Preview || cameraRoute is CameraRoute.MealType)
    val showBottomBar = !isFullScreen

    fun onTabSelected(newTab: Int) {
        if (newTab != selectedTab && newTab != 2) {
            tabHistory = tabHistory + selectedTab
        }
        selectedTab = newTab
    }

    BackPressHandler(enabled = showBottomBar && tabHistory.isNotEmpty()) {
        selectedTab = tabHistory.last()
        tabHistory = tabHistory.dropLast(1)
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                MainBottomBar(selectedTab = selectedTab, onTabSelected = { onTabSelected(it) })
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding())
                .background(White)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(token = token)
                1 -> RecipesScreen(
                    token = token,
                    onRecipeClick = onRecipeClick,
                    recipeViewModel = recipeViewModel
                )
                2 -> {
                    AnimatedContent(
                        targetState = cameraRoute,
                        transitionSpec = {
                            (slideInHorizontally(animationSpec = tween(280)) + fadeIn(animationSpec = tween(280)))
                                .togetherWith(slideOutHorizontally(animationSpec = tween(280)) + fadeOut(animationSpec = tween(280)))
                        },
                        label = "cameraTransition"
                    ) { route ->
                        when (route) {
                            is CameraRoute.Options -> CameraOptionsScreen(
                                token = token,
                                cameraViewModel = cameraViewModel,
                                onOpenCamera = { cameraRoute = CameraRoute.Capture },
                                onOpenMic = { cameraRoute = CameraRoute.Mic },
                                onOpenHistory = { cameraRoute = CameraRoute.History }
                            )
                            is CameraRoute.Capture -> CameraCaptureScreen(
                                onBack = { cameraRoute = CameraRoute.Options },
                                onPhotoCaptured = { bytes ->
                                    capturedImageBytes = bytes
                                    cameraViewModel.onPhotoCaptured(bytes)
                                    cameraRoute = CameraRoute.MealType(fromAudio = false)
                                },
                                onError = { println("Camera error: $it") },
                                onOpenMic = { cameraRoute = CameraRoute.Mic },
                                onOpenGallery = { }
                            )
                            is CameraRoute.MealType -> MealTypeScreen(
                                onBack = { cameraViewModel.dismissResult(); cameraRoute = CameraRoute.Options },
                                onSelectMealType = { mealType ->
                                    if (token != null) {
                                        if (route.fromAudio) {
                                            cameraViewModel.analyzeAudio(token, mealType)
                                        } else {
                                            cameraViewModel.analyzePhoto(token, mealType)
                                        }
                                    } else {
                                        cameraViewModel.dismissResult()
                                        cameraRoute = CameraRoute.Options
                                    }
                                }
                            )
                            is CameraRoute.Mic -> MicScreen(
                                onBack = { cameraRoute = CameraRoute.Options },
                                onAudioRecorded = { bytes ->
                                    capturedImageBytes = bytes
                                    cameraViewModel.onAudioCaptured(bytes)
                                    cameraRoute = CameraRoute.MealType(fromAudio = true)
                                },
                                onOpenCamera = { cameraRoute = CameraRoute.Capture }
                            )
                            is CameraRoute.Preview -> PreviewResultScreen(
                                imageBytes = route.imageBytes,
                                result = cameraState.result,
                                onBack = { cameraViewModel.dismissResult(); cameraRoute = CameraRoute.Options },
                                onDiscard = {
                                    if (token != null) cameraViewModel.discardMeal(token)
                                    cameraRoute = CameraRoute.Options
                                },
                                onConfirm = {
                                    if (token != null) cameraViewModel.confirmMeal(token)
                                    cameraRoute = CameraRoute.Options
                                }
                            )
                            is CameraRoute.History -> HistoryScreen(
                                token = token ?: "",
                                onBack = { cameraRoute = CameraRoute.Options }
                            )
                        }
                    }
                }
                3 -> ChatScreen(token = token, viewModel = chatViewModel)
                4 -> ProfileScreen(
                    token = token,
                    onLogout = onLogout,
                    onEditPhoto = { selectedTab = 2 }
                )
            }
        }
    }

    if (cameraState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
                .clickable(enabled = false, onClick = {}),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.material3.CircularProgressIndicator(color = LimeGreen)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Analizando comida...", color = White, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun CameraOptionsScreen(
    token: String?,
    cameraViewModel: CameraViewModel,
    onOpenCamera: () -> Unit,
    onOpenMic: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val cameraState by cameraViewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Text(
                text = "\u00bfC\u00f3mo quieres registrar?",
                style = MaterialTheme.typography.headlineMedium,
                color = DarkGreen,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Elige la opci\u00f3n que te sea m\u00e1s f\u00e1cil",
                style = MaterialTheme.typography.bodyLarge,
                color = Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            OptionButton(
                title = "Tomar foto",
                subtitle = "Del plato de comida",
                icon = Icons.Outlined.CameraAlt,
                backgroundColor = LimeGreen,
                textColor = DarkGreen,
                onClick = onOpenCamera
            )

            Spacer(modifier = Modifier.height(16.dp))

            OptionButton(
                title = "Registrar por audio",
                subtitle = "Describe lo que comiste",
                icon = Icons.Outlined.Mic,
                backgroundColor = LimeGreen,
                textColor = DarkGreen,
                onClick = onOpenMic
            )

            Spacer(modifier = Modifier.height(16.dp))

            OptionButton(
                title = "Ver mi historial de comidas",
                subtitle = "",
                icon = Icons.Outlined.History,
                backgroundColor = Color(0xFFF4F7F6),
                textColor = DarkGreen,
                onClick = onOpenHistory
            )
        }
    }
}

@Composable
private fun OptionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(42.dp)
            ),
        shape = RoundedCornerShape(42.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, Color(0xFFE8ECEB))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(White, shape = RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor
                )
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = textColor.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MainBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val colors = LocalThemeColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 8.dp)
            .offset(y = (-18).dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(34.dp),
            color = Color.Transparent,
            shadowElevation = 12.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val cornerPx = 34.dp.toPx()
                        drawRoundRect(
                            color = colors.cardBackground.copy(alpha = 0.92f),
                            cornerRadius = CornerRadius(cornerPx)
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    colors.limeGreen.copy(alpha = 0.08f),
                                    colors.limeGreen.copy(alpha = 0.03f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = size.height
                            ),
                            cornerRadius = CornerRadius(cornerPx)
                        )
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    NavItem(
                        index = 0,
                        selectedTab = selectedTab,
                        label = "Inicio",
                        icon = Icons.Outlined.Home,
                        onClick = { onTabSelected(0) }
                    )
                    NavItem(
                        index = 1,
                        selectedTab = selectedTab,
                        label = "Recetas",
                        icon = Icons.Outlined.Restaurant,
                        onClick = { onTabSelected(1) }
                    )
                    Spacer(modifier = Modifier.width(56.dp))
                    NavItem(
                        index = 3,
                        selectedTab = selectedTab,
                        label = "Chat",
                        icon = Icons.Outlined.ChatBubbleOutline,
                        onClick = { onTabSelected(3) }
                    )
                    NavItem(
                        index = 4,
                        selectedTab = selectedTab,
                        label = "Perfil",
                        icon = Icons.Outlined.AccountCircle,
                        onClick = { onTabSelected(4) }
                    )
                }
            }
        }
        CameraNavItem(
            index = 2,
            selectedTab = selectedTab,
            onClick = { onTabSelected(2) },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun CameraNavItem(
    index: Int,
    selectedTab: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalThemeColors.current
    val isSelected = selectedTab == index

    Box(
        modifier = modifier
            .offset(y = (-16).dp)
            .size(60.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = colors.limeGreen.copy(alpha = 0.30f),
                spotColor = colors.limeGreen.copy(alpha = 0.25f)
            )
            .clip(CircleShape)
            .background(
                colors.limeGreen.copy(alpha = if (isSelected) 0.95f else 0.30f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.CameraAlt,
            contentDescription = "Cámara",
            tint = colors.darkGreen,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun NavItem(
    index: Int,
    selectedTab: Int,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = LocalThemeColors.current
    val isSelected = selectedTab == index

    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.15f else 1f,
        animationSpec = tween(250)
    )
    val textSize by animateDpAsState(
        targetValue = if (isSelected) 12.sp.value.dp else 11.sp.value.dp,
        animationSpec = tween(250)
    )

    Column(
        modifier = Modifier
            .width(56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.height(24.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) colors.limeGreen else colors.gray,
                modifier = Modifier
                    .size(if (isSelected) 24.dp else 22.dp)
            )
        }
        if (isSelected) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .size(width = 14.dp, height = 3.dp)
                    .clip(CircleShape)
                    .background(colors.limeGreen)
            )
            Spacer(modifier = Modifier.height(3.dp))
        } else {
            Spacer(modifier = Modifier.height(4.dp))
        }
        Text(
            text = label,
            fontSize = if (isSelected) 12.sp else 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) colors.limeGreen else colors.gray,
            textAlign = TextAlign.Center
        )
    }
}
