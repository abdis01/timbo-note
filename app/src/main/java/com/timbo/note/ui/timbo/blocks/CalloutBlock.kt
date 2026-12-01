package com.timbo.note.ui.timbo.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.components.NoteExportHelper
import com.timbo.note.ui.theme.*

@Composable
fun CalloutBlock(
    block: ContentBlock,
    onContentChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val (tone, text) = NoteExportHelper.parseCalloutContent(block.content)

    val (bgColor, accentColor, icon, label) = when (tone) {
        "tip" -> Quad(InkAccentSoft, InkAccent, Icons.Rounded.Lightbulb, "Tip")
        "warn" -> Quad(CalloutWarnSoft, PinYellow, Icons.Rounded.WarningAmber, "Warning")
        "alert" -> Quad(CalloutAlertSoft, AlarmRed, Icons.Rounded.ErrorOutline, "Important")
        else -> Quad(CalloutNoteSoft, CalloutNoteInk, Icons.Rounded.Info, "Note")
    }

    val nextTone = when (tone) {
        "note" -> "tip"
        "tip" -> "warn"
        "warn" -> "alert"
        else -> "note"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accentColor.copy(alpha = 0.14f))
                .clickable {
                    onContentChange(NoteExportHelper.encodeCalloutContent(nextTone, text))
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Switch callout tone ($label)",
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$label · tap icon to switch",
                style = TimboCaption.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor
                )
            )
            Spacer(Modifier.height(4.dp))
            BasicTextField(
                value = text,
                onValueChange = { updated ->
                    onContentChange(NoteExportHelper.encodeCalloutContent(tone, updated))
                },
                textStyle = TimboBody.copy(color = InkPrimary),
                cursorBrush = SolidColor(accentColor),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    if (text.isEmpty()) {
                        Text(
                            text = "Write a highlighted note...",
                            style = TimboBody.copy(color = InkMuted.copy(alpha = 0.65f))
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

private data class Quad(
    val bg: Color,
    val accent: Color,
    val icon: ImageVector,
    val label: String
)
