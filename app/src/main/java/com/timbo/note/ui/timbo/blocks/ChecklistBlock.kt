package com.timbo.note.ui.timbo.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.InkAccent
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.TimboBody

@Composable
fun ChecklistBlock(
    block: ContentBlock,
    onToggleItem: (String, Boolean) -> Unit,
    onAddItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            block.checklistItems?.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleItem(item.id, !item.isChecked) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SquareCheckbox(checked = item.isChecked)
                    Text(
                        text = item.text,
                        style = TimboBody.copy(
                            color = if (item.isChecked) InkMuted else InkPrimary,
                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            var newItemText by remember { mutableStateOf("") }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add item",
                    tint = InkAccent,
                    modifier = Modifier.size(20.dp)
                )

                BasicTextField(
                    value = newItemText,
                    onValueChange = {
                        if (it.endsWith("\n")) {
                            if (newItemText.isNotBlank()) {
                                onAddItem(newItemText)
                                newItemText = ""
                            }
                        } else {
                            newItemText = it
                        }
                    },
                    textStyle = TimboBody.copy(color = InkPrimary),
                    cursorBrush = SolidColor(InkPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp),
                    decorationBox = { innerTextField ->
                        if (newItemText.isEmpty()) {
                            Text(
                                text = "List item...",
                                style = TimboBody.copy(color = InkMuted)
                            )
                        }
                        innerTextField()
                    }
                )
            }
        }
    }
}

@Composable
private fun SquareCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier
) {
    val checkedColor = InkPrimary
    val uncheckedColor = InkPrimary.copy(alpha = 0.5f)
    val checkmarkColor = PaperSurface

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(0.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val strokeWidth = 2.dp.toPx()
            val size = this.size

            if (checked) {
                drawRect(
                    color = checkedColor,
                    topLeft = Offset.Zero,
                    size = size
                )
                val path = Path().apply {
                    moveTo(size.width * 0.2f, size.height * 0.5f)
                    lineTo(size.width * 0.45f, size.height * 0.72f)
                    lineTo(size.width * 0.8f, size.height * 0.28f)
                }
                drawPath(
                    path = path,
                    color = checkmarkColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            } else {
                drawRect(
                    color = uncheckedColor,
                    topLeft = Offset.Zero,
                    size = size,
                    style = Stroke(width = strokeWidth)
                )
            }
        }
    }
}
