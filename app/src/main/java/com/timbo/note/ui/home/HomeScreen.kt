package com.timbo.note.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.R
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.Timbo
import com.timbo.note.ui.home.components.ChatBar
import com.timbo.note.ui.home.components.TimboCard
import com.timbo.note.ui.theme.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToFolder: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToTimbo: (String) -> Unit,
    onNavigateToGlobalChat: () -> Unit
) {
    val folders by viewModel.folders.collectAsState()
    val allTimbos by viewModel.allTimbos.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val lastMessagePreview by viewModel.lastMessagePreview.collectAsState()

    var showCreateSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var timboToDelete by remember { mutableStateOf<String?>(null) }

    val requestDelete: (String) -> Unit = {
        timboToDelete = it
        showDeleteDialog = true
    }

    Scaffold(
        bottomBar = {
            ChatBar(onChatClicked = onNavigateToGlobalChat, lastMessagePreview = lastMessagePreview)
        },
        containerColor = PaperBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(InkAccentSoft)
                        .clickable { onNavigateToProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    val initial = currentUser?.name?.take(1)?.uppercase() ?: "Y"
                    Text(
                        text = initial,
                        style = TimboTitle.copy(color = InkAccent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PaperSurfaceMuted)
                        .clickable { onNavigateToSearch() }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text("Search pages...", style = TimboBody.copy(color = InkMuted, fontSize = 14.sp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(InkAccent)
                        .clickable { showCreateSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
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
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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

                        Column(modifier = Modifier.padding(top = 16.dp, bottom = 20.dp)) {
                            Text(
                                text = title,
                                style = TimboHeading.copy(fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "A quiet place for your thoughts.",
                                style = TimboBody.copy(color = InkMuted, fontSize = 14.sp)
                            )
                        }
                    }

                    if (allTimbos.isEmpty()) {
                        item(key = "empty") {
                            EmptyHome(onCreate = { showCreateSheet = true })
                        }
                    } else {
                        val recent = allTimbos.sortedByDescending { it.updatedAt }.take(6)
                        item(key = "recent-label") {
                            SectionHeader("Recent")
                        }
                        items(recent, key = { "recent-${it.id}" }) { timbo ->
                            TimboCard(
                                timbo = timbo,
                                onClick = { onNavigateToTimbo(timbo.id) },
                                onDelete = { requestDelete(timbo.id) }
                            )
                        }

                        val visibleFolders = folders.filter { folder ->
                            allTimbos.any { it.folderId == folder.id }
                        }
                        if (visibleFolders.isNotEmpty()) {
                            item(key = "spacer-folders") { Spacer(Modifier.height(16.dp)) }
                        }

                        visibleFolders.forEach { folder ->
                            val folderTimbos = allTimbos
                                .filter { it.folderId == folder.id }
                                .sortedByDescending { it.updatedAt }

                            item(key = "folder-${folder.id}") {
                                FolderHeader(
                                    folder = folder,
                                    onClick = { onNavigateToFolder(folder.id) }
                                )
                            }
                            items(folderTimbos, key = { "folder-${folder.id}-${it.id}" }) { timbo ->
                                TimboCard(
                                    timbo = timbo,
                                    onClick = { onNavigateToTimbo(timbo.id) },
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
            Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
                Text(
                    "New",
                    style = TimboTitle.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(12.dp))
                CreateOption(
                    icon = Icons.Default.Description,
                    title = "Blank page",
                    description = "Start with an empty note",
                    onClick = {
                        showCreateSheet = false
                        viewModel.getOrCreateTimboForShake { newId ->
                            onNavigateToTimbo(newId)
                        }
                    }
                )
                CreateOption(
                    icon = Icons.Default.AutoAwesome,
                    title = "Ask Timbo AI",
                    description = "Create a page by describing it",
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
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            color = InkMuted
        ),
        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
    )
}

@Composable
private fun FolderHeader(folder: Folder, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = folder.dayLabel,
                style = TimboBody.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium)
            )
            Text(folder.date, style = TimboCaption.copy(fontSize = 11.sp, color = InkMuted))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = InkMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun EmptyHome(onCreate: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_timbo_logo),
            contentDescription = null,
            modifier = Modifier.size(112.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "A blank page is a good start",
            style = TimboTitle.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Write a note, make a list, or ask Timbo AI to help.",
            style = TimboBody.copy(color = InkMuted, fontSize = 14.sp),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onCreate,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = InkAccent, contentColor = PaperSurface)
        ) {
            Text("New page", style = TimboBody.copy(fontWeight = FontWeight.Medium, color = PaperSurface))
        }
    }
}

@Composable
private fun CreateOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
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
