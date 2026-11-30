package com.nutrilens.project.ui.screens.chat

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.markdownAnnotator
import com.mikepenz.markdown.model.markdownAnnotatorConfig
import com.nutrilens.project.ui.theme.DarkGreen
import com.nutrilens.project.ui.theme.Gray
import com.nutrilens.project.ui.theme.LimeGreen
import com.nutrilens.project.ui.theme.White

@Composable
fun ChatScreen(token: String?, viewModel: ChatViewModel) {
    val state = viewModel.uiState
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(token, state.conversationId) {
        if (token != null && state.conversationId.isNotEmpty()) {
            viewModel.loadHistory(token)
        }
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        // Header
        ChatHeader()

        // Messages
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (state.messages.isEmpty()) {
                EmptyChat()
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.messages, key = { it.id }) { message ->
                        MessageBubble(message = message)
                    }
                }
            }
        }

        // Input area
        ChatInput(
            text = inputText,
            onTextChange = { inputText = it },
            onSend = {
                if (inputText.isNotBlank() && token != null) {
                    viewModel.sendMessage(token, inputText.trim())
                    inputText = ""
                    keyboardController?.hide()
                }
            },
            enabled = token != null && !state.isLoading
        )
    }
}

@Composable
private fun ChatHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LimeGreen),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(24.dp)) {
                val leafPath = androidx.compose.ui.graphics.Path().apply {
                    moveTo(size.width * 0.5f, size.height * 0.1f)
                    cubicTo(
                        size.width * 0.8f, size.height * 0.3f,
                        size.width * 0.8f, size.height * 0.7f,
                        size.width * 0.5f, size.height * 0.9f
                    )
                    cubicTo(
                        size.width * 0.2f, size.height * 0.7f,
                        size.width * 0.2f, size.height * 0.3f,
                        size.width * 0.5f, size.height * 0.1f
                    )
                    close()
                }
                drawPath(leafPath, color = DarkGreen)
                drawLine(
                    color = DarkGreen,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.15f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.85f),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = "Chat IA",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )
            Text(
                text = "Asistente Nutricional",
                fontSize = 12.sp,
                color = Gray
            )
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val isUser = message.isUser
    val alignment = if (isUser) Arrangement.End else Arrangement.Start

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = alignment
    ) {
        if (message.isLoading) {
            LoadingBubble()
        } else {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp,
                            bottomStart = if (isUser) 24.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 24.dp
                        )
                    )
                    .background(if (isUser) LimeGreen else Color(0xFFF0F0F0))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (isUser) {
                    Text(
                        text = message.content,
                        color = DarkGreen,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                } else {
                    AssistantMarkdown(message.content)
                }
            }
        }
    }
}

@Composable
private fun AssistantMarkdown(content: String) {
    val body = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp)
    val heading = body.copy(fontWeight = FontWeight.Bold)
    val uriHandler = LocalUriHandler.current
    val webLinks = remember(uriHandler) {
        object : UriHandler {
            override fun openUri(uri: String) {
                if (uri.startsWith("https://", ignoreCase = true)) {
                    runCatching { uriHandler.openUri(uri) }
                }
            }
        }
    }

    CompositionLocalProvider(LocalUriHandler provides webLinks) {
        Markdown(
            content = content,
            modifier = Modifier,
            colors = markdownColor(text = DarkGreen, codeBackground = DarkGreen.copy(alpha = 0.08f)),
            typography = markdownTypography(
                h1 = heading.copy(fontSize = 19.sp, lineHeight = 25.sp),
                h2 = heading.copy(fontSize = 17.sp, lineHeight = 23.sp),
                h3 = heading,
                h4 = heading,
                h5 = heading,
                h6 = heading,
                text = body,
                paragraph = body,
                ordered = body,
                bullet = body,
                list = body
            ),
            annotator = markdownAnnotator(config = markdownAnnotatorConfig(eolAsNewLine = true)),
            error = { modifier -> Text(content, modifier = modifier, color = DarkGreen, style = body) }
        )
    }
}

@Composable
private fun LoadingBubble() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val dots = listOf(
        infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, delayMillis = 0),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot1"
        ),
        infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, delayMillis = 200),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot2"
        ),
        infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, delayMillis = 400),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot3"
        )
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFF0F0F0))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            dots.forEach { dot ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Gray.copy(alpha = dot.value))
                )
            }
        }
    }
}

@Composable
private fun EmptyChat() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(64.dp)) {
            val leafPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.1f)
                cubicTo(
                    size.width * 0.8f, size.height * 0.3f,
                    size.width * 0.8f, size.height * 0.7f,
                    size.width * 0.5f, size.height * 0.9f
                )
                cubicTo(
                    size.width * 0.2f, size.height * 0.7f,
                    size.width * 0.2f, size.height * 0.3f,
                    size.width * 0.5f, size.height * 0.1f
                )
                close()
            }
            drawPath(leafPath, color = LimeGreen)
            drawLine(
                color = LimeGreen,
                start = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.15f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.85f),
                strokeWidth = 2.dp.toPx()
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "\u00a1Hola! Soy tu asistente nutricional",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Preg\u00fantame sobre nutrici\u00f3n, calor\u00edas, recetas o consejos de alimentaci\u00f3n saludable.",
            fontSize = 14.sp,
            color = Gray,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun ChatInput(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    enabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            placeholder = {
                Text(
                    text = "Escribe un mensaje...",
                    fontSize = 14.sp,
                    color = Gray
                )
            },
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 14.sp,
                color = DarkGreen
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = LimeGreen
            ),
            shape = RoundedCornerShape(28.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (enabled && text.isNotBlank()) onSend() }),
            enabled = enabled
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onSend,
            enabled = enabled && text.isNotBlank(),
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(if (text.isNotBlank()) LimeGreen else LimeGreen.copy(alpha = 0.4f))
        ) {
            Icon(
                imageVector = Icons.Outlined.Send,
                contentDescription = "Enviar",
                tint = DarkGreen,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
