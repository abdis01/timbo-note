package com.timbo.note.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
fun TimboNoteCard(
    timbo: Timbo,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onTogglePin: (() -> Unit)? = null,
    onDuplicate: (() -> Unit)? = null,
    compact: Boolean = false
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val primaryBlockType = timbo.blocks
        .sortedBy { it.position }
        .firstOrNull { it.type != BlockType.DIVIDER }
        ?.type

    val leadingIcon: ImageVector = when (primaryBlockType) {
        BlockType.CHECKLIST, BlockType.RADIO_BUTTON -> Icons.Rounded.CheckBox
        BlockType.IMAGE -> Icons.Rounded.Image
        BlockType.CAMERA -> Icons.Rounded.PhotoCamera
        BlockType.VOICE -> Icons.Rounded.Mic
        BlockType.REMINDER -> Icons.Rounded.Alarm
        BlockType.CODE -> Icons.Rounded.Code
        BlockType.QUOTE -> Icons.Rounded.FormatQuote
        BlockType.CALLOUT -> Icons.Rounded.Lightbulb
        BlockType.HEADING -> Icons.Rounded.Title
        else -> Icons.Rounded.Description
    }

    val preview = NoteExportHelper.timboPreview(timbo)
    val timeText = remember(timbo.updatedAt) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timbo.updatedAt))
    }
    val shape = RoundedCornerShape(14.dp)

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(PaperSurface)
                .border(1.dp, PaperBorder, shape)
                .pointerInput(timbo.id) {
                    detectTapGestures(
                        onTap = { onClick() },
                        onLongPress = { menuExpanded = true }
                    )
                }
                .padding(horizontal = 14.dp, vertical = if (compact) 11.dp else 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (timbo.isPinned) InkAccentSoft else PaperSurfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (timbo.isPinned) InkAccent else InkMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = timbo.title.ifBlank { "Untitled" },
                        style = TimboBody.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (timbo.isPinned) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pinned",
                            tint = PinYellow,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (timbo.alarm != null) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Reminder active",
                            tint = AlarmRed,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = preview,
                    style = TimboCaption.copy(fontSize = 13.sp, color = InkMuted),
                    maxLines = if (compact) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = timeText,
                    style = TimboMono.copy(fontSize = 11.sp, color = InkMuted)
                )
                Spacer(Modifier.height(2.dp))
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "Page actions",
                            tint = InkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(PaperSurface)
                    ) {
                        if (onTogglePin != null) {
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = null,
                                        tint = if (timbo.isPinned) PinYellow else InkPrimary
                                    )
                                },
                                text = {
                                    Text(
                                        if (timbo.isPinned) "Unpin page" else "Pin to top",
                                        style = TimboBody
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onTogglePin()
                                }
                            )
                        }
                        if (onDuplicate != null) {
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        tint = InkPrimary
                                    )
                                },
                                text = { Text("Duplicate", style = TimboBody) },
                                onClick = {
                                    menuExpanded = false
                                    onDuplicate()
                                }
                            )
                        }
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = AlarmRed
                                )
                            },
                            text = { Text("Delete", style = TimboBody.copy(color = AlarmRed)) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}
