package com.timbo.note.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.R
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.Folder
import com.timbo.note.ui.components.TimboNoteCard
import com.timbo.note.ui.home.components.ChatBar
import com.timbo.note.ui.theme.*
import java.util.Calendar

private enum class HomeFilter(val label: String) {
    ALL("All"),
    PINNED("Pinned"),
    REMINDERS("Reminders"),
    CHECKLISTS("Checklists")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToFolder: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToTimbo: (String) -> Unit,
    onNavigateToGlobalChat: () -> Unit,
    onNavigateToVoiceChat: (() -> Unit)? = null
) {
    val folders by viewModel.folders.collectAsState()
    val allTimbos by viewModel.allTimbos.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val lastMessagePreview by viewModel.lastMessagePreview.collectAsState()

    var selectedFilter by remember { mutableStateOf(HomeFilter.ALL) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var timboToDelete by remember { mutableStateOf<String?>(null) }

    val requestDelete: (String) -> Unit = {
        timboToDelete = it
        showDeleteDialog = true
    }

    val filteredTimbos = remember(allTimbos, selectedFilter) {
        when (selectedFilter) {
            HomeFilter.ALL -> allTimbos
            HomeFilter.PINNED -> allTimbos.filter { it.isPinned }
            HomeFilter.REMINDERS -> allTimbos.filter {
                it.alarm != null || it.blocks.any { b -> b.type == BlockType.REMINDER }
            }
            HomeFilter.CHECKLISTS -> allTimbos.filter {
                it.blocks.any { b -> b.type == BlockType.CHECKLIST || b.type == BlockType.RADIO_BUTTON }
            }
        }
    }

    Scaffold(
        bottomBar = {
            ChatBar(
                onChatClicked = onNavigateToGlobalChat,
                lastMessagePreview = lastMessagePreview,
                onMicClicked = onNavigateToVoiceChat
            )
        },
        containerColor = PaperBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top bar with 48dp accessible controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(InkAccentSoft)
                        .border(1.dp, InkAccent.copy(alpha = 0.25f), CircleShape)
                        .clickable { onNavigateToProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    val initial = currentUser?.name?.take(1)?.uppercase() ?: "Y"
                    Text(
                        text = initial,
                        style = TimboTitle.copy(color = InkAccent, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PaperSurface)
                        .border(1.dp, PaperBorder, RoundedCornerShape(12.dp))
                        .clickable { onNavigateToSearch() }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Search pages, checklists, days...",
                        style = TimboBody.copy(color = InkMuted, fontSize = 14.sp),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(InkAccent)
                        .clickable { showCreateSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New page",
                        tint = PaperSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = InkAccent, strokeWidth = 2.dp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "greeting") {
                        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        val greetingText = when {
                            hour < 12 -> "Good morning"
                            hour < 18 -> "Good afternoon"
                            else -> "Good evening"
                        }
                        val nameStr = currentUser?.name?.split(" ")?.firstOrNull() ?: ""
                        val title = if (nameStr.isNotBlank() && nameStr != "You") "$greetingText, $nameStr" else greetingText

                        Column(modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)) {
                            Text(
                                text = title,
                                style = TimboHeading.copy(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold)
                            )
                            Spacer(Modifier.height(4.dp))
                            val subtitle = if (allTimbos.isEmpty()) {
                                "Your quiet local-first notebook."
                            } else {
                                val pinnedCount = allTimbos.count { it.isPinned }
                                val reminderCount = allTimbos.count { it.alarm != null }
                                buildString {
                                    append("${allTimbos.size} page${if (allTimbos.size != 1) "s" else ""}")
                                    if (pinnedCount > 0) append(" · $pinnedCount pinned")
                                    if (reminderCount > 0) append(" · $reminderCount reminder${if (reminderCount != 1) "s" else ""}")
                                }
                            }
                            Text(
                                text = subtitle,
                                style = TimboBody.copy(color = InkMuted, fontSize = 14.sp)
                            )
                        }
                    }

                    if (allTimbos.isNotEmpty()) {
                        item(key = "filters") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                items(HomeFilter.entries) { filter ->
                                    val selected = selectedFilter == filter
                                    val shape = RoundedCornerShape(10.dp)
                                    Box(
                                        modifier = Modifier
                                            .clip(shape)
                                            .background(if (selected) InkAccent else PaperSurface)
                                            .border(
                                                width = 1.dp,
                                                color = if (selected) InkAccent else PaperBorder,
                                                shape = shape
                                            )
                                            .clickable { selectedFilter = filter }
                                            .padding(horizontal = 13.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = filter.label,
                                            style = TimboBody.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (selected) PaperSurface else InkPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (allTimbos.isEmpty()) {
                        item(key = "empty") {
                            EmptyHome(
                                onCreateBlank = {
                                    viewModel.getOrCreateTimboForShake { newId -> onNavigateToTimbo(newId) }
                                },
                                onCreateTemplate = { tpl ->
                                    viewModel.createTemplatedTimbo(tpl) { newId -> onNavigateToTimbo(newId) }
                                }
                            )
                        }
                    } else if (filteredTimbos.isEmpty()) {
                        item(key = "empty-filter") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No matching pages",
                                    style = TimboTitle.copy(fontSize = 18.sp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Try switching back to All or create a new page.",
                                    style = TimboCaption
                                )
                                Spacer(Modifier.height(14.dp))
                                TextButton(onClick = { selectedFilter = HomeFilter.ALL }) {
                                    Text("Show all pages", color = InkAccent)
                                }
                            }
                        }
                    } else {
                        if (selectedFilter == HomeFilter.ALL) {
                            val pinned = filteredTimbos.filter { it.isPinned }.sortedByDescending { it.updatedAt }
                            if (pinned.isNotEmpty()) {
                                item(key = "pinned-label") {
                                    SectionHeader("Pinned")
                                }
                                items(pinned, key = { "pinned-${it.id}" }) { timbo ->
                                    TimboNoteCard(
                                        timbo = timbo,
                                        onClick = { onNavigateToTimbo(timbo.id) },
                                        onTogglePin = { viewModel.togglePin(timbo) },
                                        onDuplicate = {
                                            viewModel.duplicateTimbo(timbo) { newId -> onNavigateToTimbo(newId) }
                                        },
                                        onDelete = { requestDelete(timbo.id) },
                                        compact = true
                                    )
                                }
                            }

                            val recent = filteredTimbos.sortedByDescending { it.updatedAt }.take(5)
                            item(key = "recent-label") {
                                SectionHeader("Recent")
                            }
                            items(recent, key = { "recent-${it.id}" }) { timbo ->
                                TimboNoteCard(
                                    timbo = timbo,
                                    onClick = { onNavigateToTimbo(timbo.id) },
                                    onTogglePin = { viewModel.togglePin(timbo) },
                                    onDuplicate = {
                                        viewModel.duplicateTimbo(timbo) { newId -> onNavigateToTimbo(newId) }
                                    },
                                    onDelete = { requestDelete(timbo.id) }
                                )
                            }

                            val visibleFolders = folders.filter { folder ->
                                filteredTimbos.any { it.folderId == folder.id }
                            }
                            visibleFolders.forEach { folder ->
                                val folderTimbos = filteredTimbos
                                    .filter { it.folderId == folder.id }
                                    .sortedByDescending { it.updatedAt }

                                item(key = "folder-${folder.id}") {
                                    FolderHeader(
                                        folder = folder,
                                        pageCount = folderTimbos.size,
                                        onClick = { onNavigateToFolder(folder.id) }
                                    )
                                }
                                items(folderTimbos, key = { "folder-${folder.id}-${it.id}" }) { timbo ->
                                    TimboNoteCard(
                                        timbo = timbo,
                                        onClick = { onNavigateToTimbo(timbo.id) },
                                        onTogglePin = { viewModel.togglePin(timbo) },
                                        onDuplicate = {
                                            viewModel.duplicateTimbo(timbo) { newId -> onNavigateToTimbo(newId) }
                                        },
                                        onDelete = { requestDelete(timbo.id) },
                                        compact = true
                                    )
                                }
                            }
                        } else {
                            item(key = "filtered-header") {
                                SectionHeader("${selectedFilter.label} (${filteredTimbos.size})")
                            }
                            items(filteredTimbos.sortedByDescending { it.updatedAt }, key = { "flt-${it.id}" }) { timbo ->
                                TimboNoteCard(
                                    timbo = timbo,
                                    onClick = { onNavigateToTimbo(timbo.id) },
                                    onTogglePin = { viewModel.togglePin(timbo) },
                                    onDuplicate = {
                                        viewModel.duplicateTimbo(timbo) { newId -> onNavigateToTimbo(newId) }
                                    },
                                    onDelete = { requestDelete(timbo.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCreateSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PaperSurface
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    "New page",
                    style = TimboTitle.copy(fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(12.dp))
                CreateOption(
                    icon = Icons.Rounded.Description,
                    title = "Blank page",
                    description = "Start writing freely with '/' block commands",
                    onClick = {
                        showCreateSheet = false
                        viewModel.getOrCreateTimboForShake { newId -> onNavigateToTimbo(newId) }
                    }
                )
                CreateOption(
                    icon = Icons.Rounded.MenuBook,
                    title = "Daily reflection",
                    description = "Prompt quote, notes section, and priorities",
                    onClick = {
                        showCreateSheet = false
                        viewModel.createTemplatedTimbo("journal") { newId -> onNavigateToTimbo(newId) }
                    }
                )
                CreateOption(
                    icon = Icons.Rounded.Groups,
                    title = "Meeting notes",
                    description = "Attendees callout, agenda, and action items",
                    onClick = {
                        showCreateSheet = false
                        viewModel.createTemplatedTimbo("meeting") { newId -> onNavigateToTimbo(newId) }
                    }
                )
                CreateOption(
                    icon = Icons.Rounded.CheckBox,
                    title = "Task sprint",
                    description = "Focused checklist with progress tracking",
                    onClick = {
                        showCreateSheet = false
                        viewModel.createTemplatedTimbo("tasks") { newId -> onNavigateToTimbo(newId) }
                    }
                )
                HorizontalDivider(color = PaperBorder, modifier = Modifier.padding(vertical = 8.dp))
                CreateOption(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Ask Timbo AI",
                    description = "Describe what you need and let Timbo build it",
                    onClick = {
                        showCreateSheet = false
                        onNavigateToGlobalChat()
                    }
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                timboToDelete = null
            },
            title = { Text("Delete page", style = TimboTitle) },
            text = { Text("This page and everything in it will be deleted. This cannot be undone.", style = TimboBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        timboToDelete?.let { viewModel.deleteTimbo(it) }
                        showDeleteDialog = false
                        timboToDelete = null
                    }
                ) {
                    Text("Delete", color = AlarmRed)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        timboToDelete = null
                    }
                ) {
                    Text("Cancel", color = InkPrimary)
                }
            },
            containerColor = PaperSurface
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = TimboCaption.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkMuted
        ),
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
    )
}

@Composable
private fun FolderHeader(folder: Folder, pageCount: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CalendarToday,
            contentDescription = null,
            tint = InkAccent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = folder.dayLabel,
                style = TimboBody.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = "${folder.date} · $pageCount page${if (pageCount != 1) "s" else ""}",
                style = TimboMono.copy(fontSize = 11.sp, color = InkMuted)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Open day folder",
            tint = InkMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun EmptyHome(
    onCreateBlank: () -> Unit,
    onCreateTemplate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_timbo_logo),
            contentDescription = null,
            modifier = Modifier.size(104.dp)
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            "A quiet desk waiting for ideas",
            style = TimboTitle.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Start with a blank sheet, pick a template, or ask Timbo AI below.",
            style = TimboBody.copy(color = InkMuted, fontSize = 14.sp),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onCreateBlank,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = InkAccent, contentColor = PaperSurface),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text("Start a blank page", style = TimboBody.copy(fontWeight = FontWeight.Medium, color = PaperSurface))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onCreateTemplate("journal") },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Daily journal", style = TimboCaption.copy(color = InkPrimary, fontWeight = FontWeight.Medium))
            }
            OutlinedButton(
                onClick = { onCreateTemplate("tasks") },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Task sprint", style = TimboCaption.copy(color = InkPrimary, fontWeight = FontWeight.Medium))
            }
        }
    }
}

@Composable
private fun CreateOption(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(InkAccentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = InkAccent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = TimboBody.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium))
            Text(description, style = TimboCaption.copy(fontSize = 12.sp, color = InkMuted))
        }
    }
}
