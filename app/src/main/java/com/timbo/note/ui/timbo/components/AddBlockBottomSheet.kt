package com.timbo.note.ui.timbo.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.BlockType
import com.timbo.note.ui.theme.*

data class BlockOption(val type: BlockType, val icon: ImageVector, val label: String, val desc: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBlockBottomSheet(
    onDismiss: () -> Unit,
    onBlockSelected: (BlockType) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    val options = listOf(
        BlockOption(BlockType.TEXT, Icons.Default.Create, "Text", "Just start writing with plain text."),
        BlockOption(BlockType.CHECKLIST, Icons.Default.Checklist, "Checklist", "Track tasks with a to-do list."),
        BlockOption(BlockType.IMAGE, Icons.Default.Image, "Image", "Upload an image from your gallery."),
        BlockOption(BlockType.CAMERA, Icons.Default.CameraAlt, "Camera", "Capture a photo directly."),
        BlockOption(BlockType.VOICE, Icons.Default.Mic, "Voice Note", "Record a quick voice memo."),
        BlockOption(BlockType.REMINDER, Icons.Default.Alarm, "Reminder", "Set a date and time reminder.")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Add Block",
                style = TimboTitle.copy(fontSize = 18.sp, color = InkPrimary, fontWeight = FontWeight.SemiBold)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(options) { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onBlockSelected(option.type) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PaperBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = option.icon, contentDescription = null, tint = InkPrimary)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = option.label, style = TimboBody.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium))
                            Text(text = option.desc, style = TimboCaption.copy(fontSize = 12.sp, color = InkMuted))
                        }
                    }
                }
            }
        }
    }
}
