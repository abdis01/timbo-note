package com.timbo.note.ui.folder.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.Timbo
import com.timbo.note.ui.theme.AlarmRed
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.PinYellow
import com.timbo.note.ui.theme.TimboBody
import com.timbo.note.ui.theme.TimboHeading
import com.timbo.note.ui.theme.sketchBorder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TimboCard(
    timbo: Timbo,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onDelete: () -> Unit
) {
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val formattedTime = timeFormat.format(Date(timbo.createdAt))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .sketchBorder(InkPrimary.copy(alpha = 0.3f), 1.5f)
            .clip(RoundedCornerShape(4.dp))
            .background(PaperSurface)
            .pointerInput(key1 = timbo.id) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongPress() }
                )
            }
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timbo.title.takeIf { it.isNotBlank() } ?: "Untitled Timbo",
                    style = TimboHeading.copy(fontSize = 16.sp, color = InkPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = AlarmRed,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable { onDelete() }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            val previewText = if (timbo.blocks.isNotEmpty()) {
                val firstBlock = timbo.blocks.first()
                when (firstBlock.type.name) {
                    "IMAGE", "CAMERA" -> "[Image]"
                    "CHECKLIST" -> "[Checklist: ${firstBlock.checklistItems?.size ?: 0} items]"
                    "VOICE" -> "[Voice Note]"
                    else -> firstBlock.content
                }
            } else {
                "Empty..."
            }

            Text(
                text = previewText,
                style = TimboBody.copy(fontSize = 12.sp, color = InkMuted),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(48.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedTime,
                    style = TimboBody.copy(fontSize = 10.sp, color = InkMuted),
                    modifier = Modifier.weight(1f)
                )

                if (timbo.isPinned) {
                    Text("📌", fontSize = 12.sp, color = PinYellow, modifier = Modifier.padding(end = 4.dp))
                }

                if (timbo.alarm != null) {
                    Text("🔔", fontSize = 12.sp, color = AlarmRed)
                }
            }
        }
    }
}
