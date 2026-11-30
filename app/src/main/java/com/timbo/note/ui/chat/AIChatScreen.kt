package com.timbo.note.ui.chat

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.timbo.note.R
import com.timbo.note.domain.model.ChatMessage
import com.timbo.note.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIChatScreen(
    viewModel: AIChatViewModel,
    timboTitle: String? = null,
    onNavigateBack: () -> Unit
) {
    val messages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val commandFeedbacks by viewModel.commandFeedbacks.collectAsState()

    var inputText by remember { mutableStateOf("") }
    var showMicPermissionDenied by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            showMicPermissionDenied = true
        }
    }

    val onMicClick: () -> Unit = {
        showMicPermissionDenied = false
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> {
                // TODO: start voice input (Prompt 2+)
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val previousCount = remember { mutableIntStateOf(0) }
    LaunchedEffect(messages.size) {
        if (messages.size > previousCount.intValue && messages.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
        previousCount.intValue = messages.size
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(InkAccentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_timbo_ai),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Timbo", style = TimboHeading.copy(fontSize = 20.sp))
                            val subtitle = if (timboTitle != null) "Assisting with $timboTitle" else "AI Assistant"
                            Text(subtitle, style = TimboBody.copy(fontSize = 12.sp, color = InkMuted))
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PaperBackground)
            )
        },
        containerColor = PaperBackground
    ) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(padding)) {

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (messages.isEmpty() && !isLoading) {
                    item(key = "ai_welcome") {
                        AiWelcome(onSuggestion = { viewModel.sendMessage(it) })
                    }
                }

                if (isLoading) {
                    item(key = "typing_indicator") {
                        TypingIndicator()
                    }
                }

                items(commandFeedbacks.reversed(), key = { it.id }) { feedback ->
                    CommandFeedbackCard(
                        text = feedback.text,
                        onDismiss = { viewModel.dismissCommandFeedback(feedback.id) }
                    )
                }

                error?.let { errMsg ->
                    item(key = "error_bubble") {
                        ErrorBubble(
                            message = errMsg,
                            onRetry = { viewModel.retry() },
                            onDismiss = { viewModel.dismissError() }
                        )
                    }
                }

                items(messages.reversed(), key = { it.id }) { msg ->
                    ChatMessageBubble(message = msg)
                }
            }

            ChatInputBar(
                inputText = inputText,
                onInputTextChanged = { inputText = it },
                onSend = {
                    viewModel.sendMessage(inputText)
                    inputText = ""
                },
                isLoading = isLoading,
                onMicClick = onMicClick,
                showMicPermissionDenied = showMicPermissionDenied
            )
        }
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessage) {
    val isUser = message.role == com.timbo.note.domain.model.MessageRole.USER
    val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.createdAt))

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(200)) +
                slideInVertically(
                    animationSpec = tween(200),
                    initialOffsetY = { if (isUser) -it else it }
                )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .sketchBorder(
                        color = if (isUser) InkPrimary else InkPrimary.copy(alpha = 0.2f),
                        strokeWidth = if (isUser) 0f else 1.5f
                    )
                    .background(
                        if (isUser) InkPrimary else PaperSurface,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = message.content,
                    style = TimboBody.copy(
                        color = if (isUser) PaperSurface else InkPrimary,
                        fontSize = 14.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = timeStr,
                style = TimboHeading.copy(fontSize = 12.sp, color = InkMuted)
            )
        }
    }
}

@Composable
fun TypingIndicator() {
    val transition = rememberInfiniteTransition(label = "typing")
    val dots = listOf(
        transition.animateFloat(
            initialValue = 0.3f, targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(400),
                repeatMode = RepeatMode.Reverse
            ), label = "dot1"
        ),
        transition.animateFloat(
            initialValue = 0.3f, targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(400, delayMillis = 150),
                repeatMode = RepeatMode.Reverse
            ), label = "dot2"
        ),
        transition.animateFloat(
            initialValue = 0.3f, targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(400, delayMillis = 300),
                repeatMode = RepeatMode.Reverse
            ), label = "dot3"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 60.dp)
                .sketchBorder(InkPrimary.copy(alpha = 0.2f), 1.5f)
                .background(PaperSurface, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dots.forEach { dot ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(dot.value)
                            .clip(CircleShape)
                            .background(InkPrimary)
                    )
                }
            }
        }
    }
}

@Composable
fun ErrorBubble(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val displayText = when {
        message.contains("Daily free limit reached") -> "Timbo AI is taking a short break. Please try again later."
        message.contains("401") || message.contains("Unauthorized") -> "Timbo AI is not available right now. Please try again later."
        message.contains("timeout") || message.contains("Timeout") -> "Request timed out. Please try again."
        else -> "Something went wrong. Tap to retry."
    }

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(200)) + slideInVertically(animationSpec = tween(200))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .sketchBorder(AlarmRed.copy(alpha = 0.4f), 1.5f)
                    .background(AlarmRed.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayText,
                        style = TimboBody.copy(color = AlarmRed, fontSize = 13.sp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onRetry, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = AlarmRed, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = InkMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CommandFeedbackCard(
    text: String,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(200)) + slideInVertically(animationSpec = tween(200))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .sketchBorder(InkAccent.copy(alpha = 0.3f), 1.5f)
                    .background(InkAccent.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .clickable { onDismiss() }
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "✓",
                        style = TimboBody.copy(color = InkAccent, fontSize = 16.sp),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = text.removePrefix("✓").trim(),
                        style = TimboBody.copy(color = InkPrimary, fontSize = 13.sp),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = InkMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInputBar(
    inputText: String,
    onInputTextChanged: (String) -> Unit,
    onSend: () -> Unit,
    isLoading: Boolean = false,
    onMicClick: () -> Unit = {},
    showMicPermissionDenied: Boolean = false
) {
    Surface(
        color = PaperSurface,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            if (showMicPermissionDenied) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AlarmRed.copy(alpha = 0.1f))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Microphone permission needed for voice input",
                        style = TimboCaption.copy(color = AlarmRed, fontSize = 12.sp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onMicClick) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice", tint = InkPrimary)
                }

            OutlinedTextField(
                value = inputText,
                onValueChange = onInputTextChanged,
                placeholder = { Text("Ask Timbo anything...", style = TimboBody.copy(color = InkMuted)) },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = InkAccent,
                    unfocusedBorderColor = PaperBorder,
                    focusedContainerColor = PaperBackground,
                    unfocusedContainerColor = PaperBackground
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (!isLoading && inputText.isNotBlank()) onSend()
                })
            )

            val canSend = inputText.isNotBlank() && !isLoading
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .then(
                        if (canSend) Modifier.bounceClick(scaleDown = 0.88f, onClick = onSend)
                        else Modifier
                    )
                    .clip(CircleShape)
                    .background(if (canSend) InkAccent else InkMuted.copy(alpha = 0.4f))
                    .clickable(enabled = canSend) { onSend() },
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = PaperSurface,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = PaperSurface, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
}

@Composable
private fun AiWelcome(onSuggestion: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(InkAccentSoft),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_timbo_ai),
                contentDescription = null,
                modifier = Modifier.size(56.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "How can I help?",
            style = TimboTitle.copy(fontWeight = FontWeight.SemiBold),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "I can write, plan, organise, or make a page for you.",
            style = TimboBody.copy(color = InkMuted, fontSize = 14.sp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        listOf(
            "Plan my week",
            "Create a shopping list",
            "Write a note about today"
        ).forEach { suggestion ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PaperSurface)
                    .clickable { onSuggestion(suggestion) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(InkAccent)
                )
                Spacer(Modifier.width(10.dp))
                Text(suggestion, style = TimboBody.copy(fontSize = 14.sp))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
