package com.timbo.note.ui.folder

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.R
import com.timbo.note.ui.components.TimboNoteCard
import com.timbo.note.ui.theme.*

@Composable
fun FolderScreen(
    viewModel: FolderViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTimbo: (String) -> Unit
) {
    val folder by viewModel.folder.collectAsState()
    val timbos by viewModel.timbos.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var timboToDelete by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .background(PaperBackground)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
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

                Spacer(modifier = Modifier.width(6.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder?.dayLabel ?: "Day",
                        style = TimboHeading.copy(fontSize = 22.sp, lineHeight = 28.sp, color = InkPrimary)
                    )
                    folder?.date?.let { date ->
                        Text(
                            text = "$date · ${timbos.size} page${if (timbos.size != 1) "s" else ""}",
                            style = TimboMono.copy(fontSize = 11.sp, color = InkMuted)
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.createTimboInFolder(onNavigateToTimbo) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New page in this day",
                        tint = InkAccent
                    )
                }
            }
        },
        containerColor = PaperBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (timbos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_timbo_logo),
                            contentDescription = "Empty day",
                            modifier = Modifier.size(72.dp),
                            alpha = 0.6f
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No pages for this day yet",
                            style = TimboTitle.copy(fontSize = 19.sp, color = InkPrimary)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Tap below to start a page in this folder.",
                            style = TimboBody.copy(fontSize = 14.sp, color = InkMuted)
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = { viewModel.createTimboInFolder(onNavigateToTimbo) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkAccent, contentColor = PaperSurface)
                        ) {
                            Text("New page", style = TimboBody.copy(fontWeight = FontWeight.Medium, color = PaperSurface))
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(timbos.sortedByDescending { it.updatedAt }, key = { it.id }) { timbo ->
                        TimboNoteCard(
                            timbo = timbo,
                            onClick = { onNavigateToTimbo(timbo.id) },
                            onTogglePin = { viewModel.togglePin(timbo) },
                            onDuplicate = { viewModel.duplicateTimbo(timbo, onNavigateToTimbo) },
                            onDelete = {
                                timboToDelete = timbo.id
                                showDeleteDialog = true
                            }
                        )
                    }
                }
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
            text = { Text("Are you sure you want to delete this page? This action cannot be undone.", style = TimboBody) },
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
