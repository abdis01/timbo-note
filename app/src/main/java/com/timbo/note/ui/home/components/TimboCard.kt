package com.timbo.note.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.Timbo
import com.timbo.note.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TimboCard(
    timbo: Timbo,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preview = when (val block = timbo.blocks.firstOrNull { it.content.isNotBlank() || it.checklistItems?.isNotEmpty() == true }) {
        null -> "Empty page"
        else -> when (block.type) {
            BlockType.CHECKLIST, BlockType.RADIO_BUTTON ->
                "${block.checklistItems?.size ?: 0} checklist items"
            BlockType.IMAGE -> "Image"
            BlockType.CAMERA -> "Photo"
            BlockType.VOICE -> "Voice note"
            BlockType.REMINDER -> "Reminder"
            else -> block.content
        }
    }

    val time = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timbo.updatedAt))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .background(PaperSurface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(InkAccentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = InkAccent,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = timbo.title.ifBlank { "Untitled" },
                    style = TimboBody.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium, color = InkPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (timbo.isPinned) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        tint = PinYellow,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = preview,
                style = TimboCaption.copy(fontSize = 12.sp, color = InkMuted),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(time, style = TimboCaption.copy(fontSize = 11.sp, color = InkMuted))
            Spacer(Modifier.height(6.dp))
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = InkMuted.copy(alpha = 0.55f),
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .clickable { onDelete() }
            )
        }
    }
}
