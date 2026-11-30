package com.timbo.note.ui.timbo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.BlockType
import com.timbo.note.ui.theme.AlarmRed
import com.timbo.note.ui.theme.InkAccent
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.PaperBackground
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.PinYellow
import com.timbo.note.ui.theme.TimboBody
import com.timbo.note.ui.theme.TimboHeading
import com.timbo.note.ui.timbo.blocks.CameraBlock
import com.timbo.note.ui.timbo.blocks.ChecklistBlock
import com.timbo.note.ui.timbo.blocks.ImageBlock
import com.timbo.note.ui.timbo.blocks.TextBlock
import com.timbo.note.ui.timbo.blocks.VoiceBlock
import com.timbo.note.ui.timbo.blocks.ReminderBlock
import com.timbo.note.ui.timbo.components.AddBlockBottomSheet
import com.timbo.note.ui.timbo.components.AlarmBottomSheet

@Composable
fun TimboScreen(
    viewModel: TimboViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToGlobalChat: () -> Unit
) {
    val timbo by viewModel.timbo.collectAsState()
    val blocks by viewModel.blocks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val undoAvailable by viewModel.undoAvailable.collectAsState()

    var showAddBlockSheet by remember { mutableStateOf(false) }
    var showAlarmSheet by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showPinOptions by remember { mutableStateOf(false) }

    if (isLoading || timbo == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading...", style = TimboBody)
        }
        return
    }

    val currentTimbo = timbo!!
    val context = androidx.compose.ui.platform.LocalContext.current
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.fillMaxSize().background(PaperBackground)) {
        // Main content area with status bar padding
        Column(
            modifier = Modifier
                .weight(1f)
                .statusBarsPadding()
        ) {
            // Back button + undo row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = InkPrimary,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onNavigateBack() }
                )

                if (undoAvailable) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Undo previous changes",
                        tint = InkAccent,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(22.dp)
                            .clickable { viewModel.undoLastDelete() }
                    )
                }
            }

            // Title + blocks list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp)
            ) {
                item {
                    BasicTextField(
                        value = currentTimbo.title,
                        onValueChange = { viewModel.updateTitle(it) },
                        textStyle = TimboHeading.copy(
                            fontSize = 36.sp,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        cursorBrush = SolidColor(InkPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp, top = 16.dp),
                        decorationBox = { innerTextField ->
                            if (currentTimbo.title.isEmpty()) {
                                Text(
                                    "Page Title",
                                    style = TimboHeading.copy(
                                        fontSize = 36.sp,
                                        color = InkMuted.copy(alpha = 0.5f),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            innerTextField()
                        }
                    )
                }

                val sortedBlocks = blocks.sortedBy { it.position }

                items(sortedBlocks, key = { it.id }) { block ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            when (block.type) {
                        BlockType.TEXT -> TextBlock(
                            block = block,
                            onContentChange = { newContent ->
                                viewModel.updateBlock(block.copy(content = newContent))
                            },
                            onSlashCommand = {
                                showAddBlockSheet = true
                            }
                        )
                        BlockType.CHECKLIST -> ChecklistBlock(
                            block = block,
                            onToggleItem = { itemId, isChecked ->
                                viewModel.toggleChecklistItem(itemId, isChecked)
                            },
                            onAddItem = { text ->
                                viewModel.addChecklistItem(block.id, text)
                            }
                        )
                        BlockType.REMINDER -> ReminderBlock(
                            block = block,
                            onReminderSet = { time, label ->
                                val json = org.json.JSONObject().apply {
                                    put("timestamp", time)
                                    put("label", label)
                                }
                                viewModel.updateBlock(block.copy(content = json.toString()))
                                viewModel.setAlarm(time, com.timbo.note.domain.model.AlarmRepeat.NONE)
                            }
                        )
                        BlockType.IMAGE -> ImageBlock(
                            block = block,
                            onImageSelected = { uri ->
                                viewModel.updateBlock(block.copy(content = uri))
                            },
                            onImageTap = { /* full screen view */ }
                        )
                        BlockType.VOICE -> VoiceBlock(
                            block = block,
                            onVoiceRecorded = { path ->
                                viewModel.updateBlock(block.copy(content = path))
                            }
                        )
                        BlockType.CAMERA -> CameraBlock(
                            block = block,
                            onImageCaptured = { path ->
                                viewModel.updateBlock(block.copy(content = path))
                            }
                        )
                        else -> {} // Handle any other block types gracefully
                    }
                        }

                        IconButton(
                            onClick = { viewModel.deleteBlock(block.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete element",
                                tint = InkMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    val lastBlock = sortedBlocks.lastOrNull()
                                    if (lastBlock == null || lastBlock.type != BlockType.TEXT || lastBlock.content.isNotEmpty()) {
                                        viewModel.addBlock(BlockType.TEXT)
                                    }
                                }
                            )
                    ) {
                        if (sortedBlocks.isEmpty()) {
                            Text(
                                "Type '/' for commands",
                                style = TimboBody.copy(color = InkMuted.copy(alpha = 0.5f), fontSize = 16.sp),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Unified scrollable toolbar — anchored above keyboard / nav bar
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(PaperSurface)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item {
                IconButton(onClick = { viewModel.addBlock(BlockType.TEXT) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Create, contentDescription = "Text", tint = InkPrimary, modifier = Modifier.size(20.dp))
                }
            }
            item {
                IconButton(onClick = { viewModel.addBlock(BlockType.CHECKLIST) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Checklist, contentDescription = "Checklist", tint = InkPrimary, modifier = Modifier.size(20.dp))
                }
            }
            item {
                IconButton(onClick = { viewModel.addBlock(BlockType.IMAGE) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Image, contentDescription = "Image", tint = InkPrimary, modifier = Modifier.size(20.dp))
                }
            }
            item {
                IconButton(onClick = { viewModel.addBlock(BlockType.CAMERA) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = InkPrimary, modifier = Modifier.size(20.dp))
                }
            }
            item {
                IconButton(onClick = { viewModel.addBlock(BlockType.VOICE) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice", tint = InkPrimary, modifier = Modifier.size(20.dp))
                }
            }
            item {
                IconButton(onClick = { showAlarmSheet = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Alarm, contentDescription = "Reminder", tint = if (currentTimbo.alarm != null) AlarmRed else InkPrimary, modifier = Modifier.size(20.dp))
                }
            }
            item {
                IconButton(onClick = { onNavigateToGlobalChat() }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Lightbulb, contentDescription = "AI Companion", tint = InkAccent, modifier = Modifier.size(20.dp))
                }
            }
            item {
                IconButton(onClick = {
                    val shareText = buildString {
                        append(currentTimbo.title.ifBlank { "Untitled" })
                        append("\n\n")
                        blocks.filter { it.type == BlockType.TEXT || it.type == BlockType.CHECKLIST }
                            .forEach { block ->
                                if (block.type == BlockType.TEXT) {
                                    if (block.content.isNotBlank()) appendLine(block.content).appendLine()
                                } else {
                                    block.checklistItems?.forEach { item ->
                                        appendLine((if (item.isChecked) "[x] " else "[ ] ") + item.text)
                                    }
                                    appendLine()
                                }
                            }
                    }.trim()
                    val sendIntent = android.content.Intent().apply {
                        action = android.content.Intent.ACTION_SEND
                        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    context.startActivity(android.content.Intent.createChooser(sendIntent, null))
                }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = InkPrimary, modifier = Modifier.size(20.dp))
                }
            }
            item {
                IconButton(onClick = { showPinOptions = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.PushPin, contentDescription = "Pin", tint = if (currentTimbo.isPinned) PinYellow else InkPrimary, modifier = Modifier.size(20.dp))
                }
            }
            item {
                Box {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = InkPrimary, modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(PaperSurface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Delete Timbo", style = TimboBody.copy(color = AlarmRed)) },
                            onClick = {
                                showMenu = false
                                viewModel.deleteTimbo { onNavigateBack() }
                            }
                        )
                    }
                }
            }
            item {
                IconButton(onClick = { focusManager.clearFocus() }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.KeyboardHide, contentDescription = "Hide Keyboard", tint = InkMuted, modifier = Modifier.size(20.dp))
                }
            }
        }
    }

    if (showAddBlockSheet) {
        AddBlockBottomSheet(
            onDismiss = { showAddBlockSheet = false },
            onBlockSelected = { type ->
                viewModel.addBlock(type)
                showAddBlockSheet = false
            }
        )
    }

    if (showAlarmSheet) {
        AlarmBottomSheet(
            hasExistingAlarm = currentTimbo.alarm != null,
            onDismiss = { showAlarmSheet = false },
            onSaveAlarm = { time, repeat ->
                viewModel.setAlarm(time, repeat)
                val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    val vibratorManager = context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                    vibratorManager.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
                }
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator.vibrate(android.os.VibrationEffect.createOneShot(50, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(50)
                }
                showAlarmSheet = false
            },
            onRemoveAlarm = {
                viewModel.removeAlarm()
                showAlarmSheet = false
            }
        )
    }

    if (showPinOptions) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPinOptions = false },
            title = { Text("Pin Timbo", style = TimboHeading) },
            text = { Text("Choose how you want to pin this Timbo.", style = TimboBody) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.togglePin()
                    showPinOptions = false
                    val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(context)
                    val myProvider = android.content.ComponentName(context, com.timbo.note.ui.widget.TimboWidgetReceiver::class.java)
                    if (appWidgetManager.isRequestPinAppWidgetSupported) {
                        appWidgetManager.requestPinAppWidget(myProvider, null, null)
                    } else {
                        android.widget.Toast.makeText(context, "Pin to home screen is not supported on this device.", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Pin + Add Widget", color = InkAccent) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.togglePin()
                    showPinOptions = false
                }) { Text("Pin to App Only", color = InkPrimary) }
            },
            containerColor = PaperSurface
        )
    }
}
