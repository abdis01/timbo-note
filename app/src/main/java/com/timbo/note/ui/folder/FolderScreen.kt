package com.timbo.note.ui.folder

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.Timbo
import com.timbo.note.ui.folder.components.TimboCard
import com.timbo.note.ui.theme.AlarmRed
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.PaperBackground
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.TimboBody
import com.timbo.note.ui.theme.TimboHeading

@Composable
fun FolderScreen(
    viewModel: FolderViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTimbo: (String) -> Unit
) {
    val folder by viewModel.folder.collectAsState()
    val timbos by viewModel.timbos.collectAsState()

    var selectedTimbo by remember { mutableStateOf<Timbo?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var timboToDelete by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(PaperBackground)
                    .padding(horizontal = 16.dp),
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

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = folder?.dayLabel ?: "Folder",
                    style = TimboHeading.copy(fontSize = 24.sp, color = InkPrimary),
                    modifier = Modifier.weight(1f)
                )
            }
        },
        containerColor = PaperBackground
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (timbos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.timbo.note.R.drawable.ic_timbo_logo),
                            contentDescription = "Empty page",
                            modifier = Modifier.size(64.dp),
                            alpha = 0.5f
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No Timbos here yet", style = TimboHeading.copy(fontSize = 18.sp, color = InkPrimary))
                        Text("Create one from home screen", style = TimboBody.copy(fontSize = 14.sp, color = com.timbo.note.ui.theme.InkMuted))
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(timbos, key = { it.id }) { timbo ->
                        TimboCard(
                            timbo = timbo,
                            onClick = { onNavigateToTimbo(timbo.id) },
                            onLongPress = { selectedTimbo = timbo },
                            onDelete = {
                                timboToDelete = timbo.id
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }

            // Context Menu representation
            selectedTimbo?.let { timbo ->
                DropdownMenu(
                    expanded = true,
                    onDismissRequest = { selectedTimbo = null },
                    modifier = Modifier.background(PaperSurface)
                ) {
                    DropdownMenuItem(
                        onClick = {
                            viewModel.togglePin(timbo)
                            selectedTimbo = null
                        },
                        text = { Text(if (timbo.isPinned) "Unpin" else "Pin", style = TimboBody) }
                    )
                    DropdownMenuItem(
                        onClick = {
                            timboToDelete = timbo.id
                            showDeleteDialog = true
                            selectedTimbo = null
                        },
                        text = { Text("Delete", style = TimboBody) }
                    )
                }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                timboToDelete = null
            },
            title = { Text("Delete Note", style = TimboHeading) },
            text = { Text("Are you sure you want to delete this note? This action cannot be undone.", style = TimboBody) },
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
