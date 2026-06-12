package com.nutrilens.project.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutrilens.project.platform.BackPressHandler
import com.nutrilens.project.storage.KeyValueStore
import com.nutrilens.project.ui.screens.chat.ChatViewModel
import com.nutrilens.project.ui.screens.landing.LandingScreen
import com.nutrilens.project.ui.screens.login.LoginScreen
import com.nutrilens.project.ui.screens.main.MainScreen
import com.nutrilens.project.ui.screens.recipes.RecipeDetailScreen
import com.nutrilens.project.ui.screens.recipes.RecipeViewModel
import com.nutrilens.project.ui.screens.register.RegisterScreen
import kotlinx.coroutines.delay

enum class Screen {
    Landing,
    Login,
    Register,
    Dashboard,
    RecipeDetail
}

@Composable
fun NavGraph(startScreen: Screen = Screen.Landing) {
    var currentScreen by rememberSaveable { mutableStateOf(startScreen) }
    var backStack by rememberSaveable { mutableStateOf(listOf<Screen>()) }
    var authToken by rememberSaveable { mutableStateOf("") }
    var selectedRecipeId by rememberSaveable { mutableStateOf("") }
    var conversationId by rememberSaveable { mutableStateOf("") }
    var backPressCount by remember { mutableStateOf(0) }
    var exitToast by remember { mutableStateOf(false) }

    LaunchedEffect(backPressCount) {
        if (backPressCount == 1) {
            exitToast = true
            delay(2000)
            backPressCount = 0
            exitToast = false
        }
    }

    val recipeViewModel: RecipeViewModel = viewModel { RecipeViewModel() }
    val chatViewModel: ChatViewModel = viewModel { ChatViewModel() }

    fun navigateTo(screen: Screen) {
        backStack = backStack + currentScreen
        currentScreen = screen
    }

    fun replaceAll(screen: Screen) {
        backStack = emptyList()
        currentScreen = screen
    }

    fun goBack(): Boolean {
        if (backStack.isNotEmpty()) {
            currentScreen = backStack.last()
            backStack = backStack.dropLast(1)
            return true
        }
        return false
    }

    LaunchedEffect(Unit) {
        val savedToken = KeyValueStore.get("auth_token") ?: ""
        if (savedToken.isNotEmpty()) {
            authToken = savedToken
            chatViewModel.initializeSession(savedToken) { serverConvoId ->
                chatViewModel.setConversationId(serverConvoId)
                replaceAll(Screen.Dashboard)
            }
        }
    }

    BackPressHandler(enabled = currentScreen != Screen.Dashboard && backStack.isNotEmpty()) {
        goBack()
    }
    BackPressHandler(enabled = currentScreen == Screen.Landing && backStack.isEmpty() && backPressCount == 0) {
        backPressCount = 1
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
            (slideInHorizontally(
                animationSpec = tween(300),
                initialOffsetX = { fullWidth -> direction * fullWidth }
            ) + fadeIn(animationSpec = tween(300)))
                .togetherWith(
                    slideOutHorizontally(
                        animationSpec = tween(300),
                        targetOffsetX = { fullWidth -> -direction * fullWidth }
                    ) + fadeOut(animationSpec = tween(300))
                )
        },
        label = "screenTransition"
    ) { screen ->
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
            when (screen) {
                Screen.Landing -> LandingScreen(
                    onNavigateToLogin = { navigateTo(Screen.Login) },
                    onNavigateToRegister = { navigateTo(Screen.Register) }
                )
                Screen.Login -> LoginScreen(
                    onNavigateToRegister = { navigateTo(Screen.Register) },
                    onNavigateToLanding = { goBack() },
                    onLoginSuccess = { token ->
                        authToken = token
                        KeyValueStore.save("auth_token", token)
                        chatViewModel.initializeSession(token) { serverConvoId ->
                            chatViewModel.setConversationId(serverConvoId)
                            replaceAll(Screen.Dashboard)
                        }
                    }
                )
                Screen.Register -> RegisterScreen(
                    onNavigateToLogin = { goBack() },
                    onRegisterSuccess = { token ->
                        authToken = token
                        KeyValueStore.save("auth_token", token)
                        chatViewModel.initializeSession(token) { serverConvoId ->
                            chatViewModel.setConversationId(serverConvoId)
                            replaceAll(Screen.Dashboard)
                        }
                    }
                )
                Screen.Dashboard -> {
                    LaunchedEffect(Unit) {
                        if (conversationId.isNotEmpty()) {
                            chatViewModel.setConversationId(conversationId)
                        }
                    }
                    MainScreen(
                        token = authToken.ifEmpty { null },
                        recipeViewModel = recipeViewModel,
                        chatViewModel = chatViewModel,
                        onRecipeClick = { recipeId ->
                            selectedRecipeId = recipeId
                            navigateTo(Screen.RecipeDetail)
                        },
                        onLogout = {
                            authToken = ""
                            chatViewModel.setConversationId("")
                            KeyValueStore.clear()
                            replaceAll(Screen.Landing)
                        }
                    )
                }
                Screen.RecipeDetail -> RecipeDetailScreen(
                    recipeId = selectedRecipeId.ifEmpty { null },
                    recipeViewModel = recipeViewModel,
                    onBack = { goBack() }
                )
            }

            if (exitToast) {
                Text(
                    text = "Presiona de nuevo para salir",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 48.dp)
                        .background(Color(0xCC000000), RoundedCornerShape(24.dp))
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
    }
}