package com.timbo.note.ui.timbo.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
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

data class BlockOption(
    val type: BlockType,
    val icon: ImageVector,
    val label: String,
    val desc: String,
    val slashHint: String
)

private data class BlockGroup(val title: String, val items: List<BlockOption>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBlockBottomSheet(
    onDismiss: () -> Unit,
    onBlockSelected: (BlockType) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val groups = listOf(
        BlockGroup(
            title = "Writing & Structure",
            items = listOf(
                BlockOption(BlockType.TEXT, Icons.Rounded.Notes, "Text", "Plain paragraph with '/' commands.", "/text"),
                BlockOption(BlockType.HEADING, Icons.Rounded.Title, "Heading", "Large section title (H1, H2, H3).", "/h1"),
                BlockOption(BlockType.CALLOUT, Icons.Rounded.Lightbulb, "Callout", "Highlighted note, tip, or warning.", "/callout"),
                BlockOption(BlockType.QUOTE, Icons.Rounded.FormatQuote, "Quote", "Editorial pull-quote block.", "/quote"),
                BlockOption(BlockType.DIVIDER, Icons.Rounded.HorizontalRule, "Divider", "Clean visual section break.", "---")
            )
        ),
        BlockGroup(
            title = "Tasks & Code",
            items = listOf(
                BlockOption(BlockType.CHECKLIST, Icons.Rounded.CheckBox, "Checklist", "Track tasks with progress bar.", "/todo"),
                BlockOption(BlockType.CODE, Icons.Rounded.Code, "Code Snippet", "Monospace block with one-tap copy.", "/code")
            )
        ),
        BlockGroup(
            title = "Media & Time",
            items = listOf(
                BlockOption(BlockType.IMAGE, Icons.Rounded.Image, "Image", "Pick an image from your gallery.", "/image"),
                BlockOption(BlockType.CAMERA, Icons.Rounded.PhotoCamera, "Camera", "Capture a photo directly.", "/camera"),
                BlockOption(BlockType.VOICE, Icons.Rounded.Mic, "Voice Note", "Record a quick audio memo.", "/voice"),
                BlockOption(BlockType.REMINDER, Icons.Rounded.Alarm, "Reminder", "Schedule an inline date & time alert.", "/reminder")
            )
        )
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Insert block",
                style = TimboTitle.copy(fontSize = 21.sp, color = InkPrimary, fontWeight = FontWeight.SemiBold)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Choose a block or type its shortcut in any text block.",
                style = TimboCaption.copy(color = InkMuted)
            )

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                groups.forEach { group ->
                    item(key = "header-${group.title}") {
                        Text(
                            text = group.title,
                            style = TimboCaption.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkAccent
                            ),
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp)
                        )
                    }
                    items(group.items, key = { it.type.name }) { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onBlockSelected(option.type) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PaperBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = null,
                                    tint = InkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    style = TimboBody.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = option.desc,
                                    style = TimboCaption.copy(fontSize = 12.sp, color = InkMuted)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(PaperSurfaceMuted)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = option.slashHint,
                                    style = TimboMono.copy(fontSize = 11.sp, color = InkMuted)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
