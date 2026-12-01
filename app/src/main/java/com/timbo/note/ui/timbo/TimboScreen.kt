package com.timbo.note.ui.timbo

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.AlarmRepeat
import com.timbo.note.domain.model.BlockType
import com.timbo.note.ui.components.NoteExportHelper
import com.timbo.note.ui.theme.*
import com.timbo.note.ui.timbo.blocks.*
import com.timbo.note.ui.timbo.components.AddBlockBottomSheet
import com.timbo.note.ui.timbo.components.AlarmBottomSheet
import com.timbo.note.ui.timbo.components.ImageViewerDialog
import com.timbo.note.ui.widget.TimboWidgetReceiver
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TimboScreen(
    viewModel: TimboViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToGlobalChat: () -> Unit,
    onNavigateToTimbo: ((String) -> Unit)? = null
) {
    val timbo by viewModel.timbo.collectAsState()
    val blocks by viewModel.blocks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val undoAvailable by viewModel.undoAvailable.collectAsState()
    val newlyAddedBlockId by viewModel.newlyAddedBlockId.collectAsState()

    var showAddBlockSheet by remember { mutableStateOf(false) }
    var showAlarmSheet by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showPinOptions by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var viewerImagePath by remember { mutableStateOf<String?>(null) }

    if (isLoading || timbo == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PaperBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = InkAccent, strokeWidth = 2.dp)
        }
        return
    }

    val currentTimbo = timbo!!
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    val sortedBlocks = remember(blocks) { blocks.sortedBy { it.position } }
    val wordCount = remember(currentTimbo, sortedBlocks) {
        NoteExportHelper.countWords(currentTimbo.copy(blocks = sortedBlocks))
    }
    val updatedStr = remember(currentTimbo.updatedAt) {
        SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(Date(currentTimbo.updatedAt))
    }

    val shareMarkdown = {
        val md = NoteExportHelper.toMarkdown(currentTimbo.copy(blocks = sortedBlocks))
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, md)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share note"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .statusBarsPadding()
        ) {
            // Top editorial bar with 48dp touch targets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = InkPrimary
                    )
                }

                Spacer(Modifier.weight(1f))

                if (undoAvailable) {
                    IconButton(
                        onClick = { viewModel.undoLastDelete() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo delete block",
                            tint = InkAccent
                        )
                    }
                }

                IconButton(
                    onClick = { showPinOptions = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = if (currentTimbo.isPinned) "Pinned" else "Pin page",
                        tint = if (currentTimbo.isPinned) PinYellow else InkMuted
                    )
                }

                IconButton(
                    onClick = { showAlarmSheet = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (currentTimbo.alarm != null) Icons.Rounded.NotificationsActive else Icons.Rounded.Alarm,
                        contentDescription = "Set reminder",
                        tint = if (currentTimbo.alarm != null) AlarmRed else InkMuted
                    )
                }

                IconButton(
                    onClick = onNavigateToGlobalChat,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Ask Timbo AI",
                        tint = InkAccent
                    )
                }

                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Page options",
                            tint = InkPrimary
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(PaperSurface)
                    ) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.AddBox, contentDescription = null, tint = InkPrimary) },
                            text = { Text("Insert block", style = TimboBody) },
                            onClick = {
                                showMenu = false
                                showAddBlockSheet = true
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null, tint = InkPrimary) },
                            text = { Text("Export Markdown", style = TimboBody) },
                            onClick = {
                                showMenu = false
                                shareMarkdown()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = InkPrimary) },
                            text = { Text("Copy as Markdown", style = TimboBody) },
                            onClick = {
                                showMenu = false
                                val md = NoteExportHelper.toMarkdown(currentTimbo.copy(blocks = sortedBlocks))
                                clipboard.setText(AnnotatedString(md))
                                Toast.makeText(context, "Copied Markdown to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.FileCopy, contentDescription = null, tint = InkPrimary) },
                            text = { Text("Duplicate page", style = TimboBody) },
                            onClick = {
                                showMenu = false
                                viewModel.duplicateTimbo { newId ->
                                    Toast.makeText(context, "Page duplicated", Toast.LENGTH_SHORT).show()
                                    onNavigateToTimbo?.invoke(newId)
                                }
                            }
                        )
                        HorizontalDivider(color = PaperBorder)
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AlarmRed) },
                            text = { Text("Delete page", style = TimboBody.copy(color = AlarmRed)) },
                            onClick = {
                                showMenu = false
                                showDeleteConfirm = true
                            }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp)
            ) {
                item(key = "title-header") {
                    Column(modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)) {
                        BasicTextField(
                            value = currentTimbo.title,
                            onValueChange = { viewModel.updateTitle(it) },
                            textStyle = TimboHeading.copy(
                                fontSize = 32.sp,
                                lineHeight = 38.sp,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            cursorBrush = SolidColor(InkAccent),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                if (currentTimbo.title.isEmpty()) {
                                    Text(
                                        "Untitled page",
                                        style = TimboHeading.copy(
                                            fontSize = 32.sp,
                                            lineHeight = 38.sp,
                                            color = InkMuted.copy(alpha = 0.45f),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$updatedStr · $wordCount words",
                                style = TimboMono.copy(fontSize = 11.sp, color = InkMuted)
                            )

                            currentTimbo.alarm?.let { alarm ->
                                val alarmDateStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                                    .format(Date(alarm.time))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AlarmRed.copy(alpha = 0.12f))
                                        .clickable { showAlarmSheet = true }
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Alarm,
                                        contentDescription = null,
                                        tint = AlarmRed,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = alarmDateStr,
                                        style = TimboMono.copy(fontSize = 11.sp, color = AlarmRed)
                                    )
                                }
                            }
                        }
                    }
                }

                itemsIndexed(sortedBlocks, key = { _, block -> block.id }) { index, block ->
                    var blockMenuOpen by remember(block.id) { mutableStateOf(false) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            when (block.type) {
                                BlockType.TEXT -> TextBlock(
                                    block = block,
                                    autoFocus = block.id == newlyAddedBlockId,
                                    onContentChange = { newContent ->
                                        viewModel.updateBlock(block.copy(content = newContent))
                                    },
                                    onSlashCommand = { showAddBlockSheet = true },
                                    onConvertBlock = { newType, newContent ->
                                        viewModel.convertBlockType(block.id, newType, newContent)
                                    }
                                )
                                BlockType.HEADING -> HeadingBlock(
                                    block = block,
                                    onContentChange = { newContent ->
                                        viewModel.updateBlock(block.copy(content = newContent))
                                    }
                                )
                                BlockType.CALLOUT -> CalloutBlock(
                                    block = block,
                                    onContentChange = { newContent ->
                                        viewModel.updateBlock(block.copy(content = newContent))
                                    }
                                )
                                BlockType.QUOTE -> QuoteBlock(
                                    block = block,
                                    onContentChange = { newContent ->
                                        viewModel.updateBlock(block.copy(content = newContent))
                                    }
                                )
                                BlockType.CODE -> CodeBlock(
                                    block = block,
                                    onContentChange = { newContent ->
                                        viewModel.updateBlock(block.copy(content = newContent))
                                    }
                                )
                                BlockType.DIVIDER -> DividerBlock()
                                BlockType.CHECKLIST, BlockType.RADIO_BUTTON -> ChecklistBlock(
                                    block = block,
                                    onToggleItem = { itemId, isChecked ->
                                        viewModel.toggleChecklistItem(itemId, isChecked)
                                    },
                                    onAddItem = { text ->
                                        viewModel.addChecklistItem(block.id, text)
                                    },
                                    onUpdateItemText = { itemId, newText ->
                                        viewModel.updateChecklistItemText(itemId, newText)
                                    },
                                    onDeleteItem = { itemId ->
                                        viewModel.deleteChecklistItem(itemId)
                                    },
                                    onClearCompleted = {
                                        viewModel.clearCompletedChecklistItems(block.id)
                                    }
                                )
                                BlockType.REMINDER -> ReminderBlock(
                                    block = block,
                                    onReminderSet = { time, label ->
                                        val json = JSONObject().apply {
                                            put("timestamp", time)
                                            put("label", label)
                                        }
                                        viewModel.updateBlock(block.copy(content = json.toString()))
                                        viewModel.setAlarm(time, AlarmRepeat.NONE)
                                    }
                                )
                                BlockType.IMAGE -> ImageBlock(
                                    block = block,
                                    onImageSelected = { uri ->
                                        viewModel.updateBlock(block.copy(content = uri))
                                    },
                                    onImageTap = { path ->
                                        viewerImagePath = path
                                    }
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
                                    },
                                    onImageTap = { path ->
                                        viewerImagePath = path
                                    }
                                )
                            }
                        }

                        Box {
                            IconButton(
                                onClick = { blockMenuOpen = true },
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DragIndicator,
                                    contentDescription = "Block options",
                                    tint = InkMuted.copy(alpha = 0.45f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = blockMenuOpen,
                                onDismissRequest = { blockMenuOpen = false },
                                modifier = Modifier.background(PaperSurface)
                            ) {
                                if (index > 0) {
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Rounded.ArrowUpward, contentDescription = null) },
                                        text = { Text("Move up", style = TimboBody) },
                                        onClick = {
                                            blockMenuOpen = false
                                            viewModel.moveBlockUp(block.id)
                                        }
                                    )
                                }
                                if (index < sortedBlocks.lastIndex) {
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Rounded.ArrowDownward, contentDescription = null) },
                                        text = { Text("Move down", style = TimboBody) },
                                        onClick = {
                                            blockMenuOpen = false
                                            viewModel.moveBlockDown(block.id)
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                                    text = { Text("Duplicate block", style = TimboBody) },
                                    onClick = {
                                        blockMenuOpen = false
                                        viewModel.duplicateBlock(block.id)
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AlarmRed) },
                                    text = { Text("Delete block", style = TimboBody.copy(color = AlarmRed)) },
                                    onClick = {
                                        blockMenuOpen = false
                                        viewModel.deleteBlock(block.id)
                                    }
                                )
                            }
                        }
                    }
                }

                item(key = "empty-canvas-tap") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp)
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
                            .padding(top = 10.dp)
                    ) {
                        if (sortedBlocks.isEmpty()) {
                            Text(
                                "Tap anywhere to write, or type '/' for blocks...",
                                style = TimboBody.copy(color = InkMuted.copy(alpha = 0.6f), fontSize = 15.sp)
                            )
                            Spacer(Modifier.height(18.dp))
                            Text(
                                "Start from a template",
                                style = TimboCaption.copy(fontWeight = FontWeight.SemiBold, color = InkMuted)
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    TemplateChip("Meeting notes", Icons.Rounded.Groups) {
                                        viewModel.applyTemplate("meeting")
                                    }
                                }
                                item {
                                    TemplateChip("Daily journal", Icons.Rounded.MenuBook) {
                                        viewModel.applyTemplate("journal")
                                    }
                                }
                                item {
                                    TemplateChip("Task sprint", Icons.Rounded.CheckBox) {
                                        viewModel.applyTemplate("tasks")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom editor toolbar with 48dp accessible touch targets
        Surface(
            color = PaperSurface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .imePadding()
                    .navigationBarsPadding()
            ) {
                HorizontalDivider(color = PaperBorder, thickness = 1.dp)
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "All blocks",
                            tint = InkAccent,
                            onClick = { showAddBlockSheet = true }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.Notes,
                            contentDescription = "Text block",
                            onClick = { viewModel.addBlock(BlockType.TEXT) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.Title,
                            contentDescription = "Heading",
                            onClick = { viewModel.addBlock(BlockType.HEADING) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.CheckBox,
                            contentDescription = "Checklist",
                            onClick = { viewModel.addBlock(BlockType.CHECKLIST) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.Lightbulb,
                            contentDescription = "Callout",
                            onClick = { viewModel.addBlock(BlockType.CALLOUT) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.FormatQuote,
                            contentDescription = "Quote",
                            onClick = { viewModel.addBlock(BlockType.QUOTE) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.Code,
                            contentDescription = "Code block",
                            onClick = { viewModel.addBlock(BlockType.CODE) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.Image,
                            contentDescription = "Image",
                            onClick = { viewModel.addBlock(BlockType.IMAGE) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.PhotoCamera,
                            contentDescription = "Camera",
                            onClick = { viewModel.addBlock(BlockType.CAMERA) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.Mic,
                            contentDescription = "Voice note",
                            onClick = { viewModel.addBlock(BlockType.VOICE) }
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.Share,
                            contentDescription = "Share Markdown",
                            onClick = shareMarkdown
                        )
                    }
                    item {
                        ToolbarIconButton(
                            icon = Icons.Rounded.KeyboardHide,
                            contentDescription = "Hide keyboard",
                            tint = InkMuted,
                            onClick = { focusManager.clearFocus() }
                        )
                    }
                }
            }
        }
    }

    viewerImagePath?.let { path ->
        ImageViewerDialog(
            imagePath = path,
            onDismiss = { viewerImagePath = null }
        )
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
                triggerLightHaptic(context)
                showAlarmSheet = false
            },
            onRemoveAlarm = {
                viewModel.removeAlarm()
                showAlarmSheet = false
            }
        )
    }

    if (showPinOptions) {
        AlertDialog(
            onDismissRequest = { showPinOptions = false },
            title = {
                Text(
                    if (currentTimbo.isPinned) "Pinned Page" else "Pin Page",
                    style = TimboTitle
                )
            },
            text = {
                Text(
                    if (currentTimbo.isPinned) {
                        "This page is pinned to your top bar. You can also place it on your Android home screen as a widget."
                    } else {
                        "Pin this page to the top of your workspace or add a home-screen widget."
                    },
                    style = TimboBody
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setPinned(true)
                    showPinOptions = false
                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    val myProvider = ComponentName(context, TimboWidgetReceiver::class.java)
                    if (appWidgetManager.isRequestPinAppWidgetSupported) {
                        appWidgetManager.requestPinAppWidget(myProvider, null, null)
                    } else {
                        Toast.makeText(context, "Home screen widget pinning is not supported on this launcher.", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Pin + Home Widget", color = InkAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.togglePin()
                    showPinOptions = false
                }) {
                    Text(
                        if (currentTimbo.isPinned) "Unpin" else "Pin in App",
                        color = if (currentTimbo.isPinned) AlarmRed else InkPrimary
                    )
                }
            },
            containerColor = PaperSurface
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete page?", style = TimboTitle) },
            text = { Text("This page and all its blocks will be permanently deleted.", style = TimboBody) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteTimbo { onNavigateBack() }
                }) { Text("Delete", color = AlarmRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel", color = InkPrimary) }
            },
            containerColor = PaperSurface
        )
    }
}

@Composable
private fun ToolbarIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: androidx.compose.ui.graphics.Color = InkPrimary,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun TemplateChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(PaperSurface)
            .border(1.dp, PaperBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = InkAccent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = TimboBody.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium))
    }
}

private fun triggerLightHaptic(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(45)
        }
    } catch (_: Exception) {
    }
}
