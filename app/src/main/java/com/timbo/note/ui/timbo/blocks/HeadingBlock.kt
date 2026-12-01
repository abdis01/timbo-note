package com.timbo.note.ui.timbo.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.components.NoteExportHelper
import com.timbo.note.ui.theme.*

@Composable
fun HeadingBlock(
    block: ContentBlock,
    onContentChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val (level, text) = NoteExportHelper.cleanHeadingContent(block.content)
    val fontSize = when (level) {
        1 -> 24.sp
        2 -> 20.sp
        else -> 17.sp
    }
    val lineHeight = when (level) {
        1 -> 30.sp
        2 -> 26.sp
        else -> 23.sp
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = if (level == 1) 10.dp else 6.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(PaperSurfaceMuted)
                .clickable {
                    val nextLevel = if (level >= 3) 1 else level + 1
                    onContentChange("H$nextLevel|$text")
                }
                .padding(horizontal = 7.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "H$level",
                style = TimboMono.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = InkMuted)
            )
        }

        Spacer(Modifier.width(10.dp))

        BasicTextField(
            value = text,
            onValueChange = { updated ->
                onContentChange("H$level|$updated")
            },
            textStyle = TimboHeading.copy(
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
            ),
            cursorBrush = SolidColor(InkAccent),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                if (text.isEmpty()) {
                    Text(
                        text = "Heading $level",
                        style = TimboHeading.copy(
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            color = InkMuted.copy(alpha = 0.45f)
                        )
                    )
                }
                innerTextField()
            }
        )
    }
}
