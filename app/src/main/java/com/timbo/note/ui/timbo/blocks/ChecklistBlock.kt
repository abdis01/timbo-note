package com.timbo.note.ui.timbo.blocks

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.*

@Composable
fun ChecklistBlock(
    block: ContentBlock,
    onToggleItem: (String, Boolean) -> Unit,
    onAddItem: (String) -> Unit,
    modifier: Modifier = Modifier,
    onUpdateItemText: ((String, String) -> Unit)? = null,
    onDeleteItem: ((String) -> Unit)? = null,
    onClearCompleted: (() -> Unit)? = null
) {
    val items = block.checklistItems.orEmpty().sortedBy { it.position }
    val doneCount = items.count { it.isChecked }
    val totalCount = items.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(PaperSurface)
            .border(1.dp, PaperBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        if (totalCount > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$doneCount of $totalCount done",
                    style = TimboMono.copy(fontSize = 11.sp, color = if (doneCount == totalCount) InkAccent else InkMuted)
                )
                if (doneCount > 0 && onClearCompleted != null) {
                    Text(
                        text = "Clear done",
                        style = TimboCaption.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkAccent
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onClearCompleted() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            val progress by animateFloatAsState(
                targetValue = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f,
                animationSpec = tween(220),
                label = "checklistProgress"
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = InkAccent,
                trackColor = PaperSurfaceMuted
            )
            Spacer(Modifier.height(10.dp))
        }

        items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleItem(item.id, !item.isChecked) },
                    contentAlignment = Alignment.Center
                ) {
                    PaperCheckbox(checked = item.isChecked)
                }

                if (onUpdateItemText != null) {
                    var localText by remember(item.id, item.text) { mutableStateOf(item.text) }
                    BasicTextField(
                        value = localText,
                        onValueChange = { updated ->
                            localText = updated
                            onUpdateItemText(item.id, updated)
                        },
                        textStyle = TimboBody.copy(
                            color = if (item.isChecked) InkMuted else InkPrimary,
                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        cursorBrush = SolidColor(InkAccent),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    )
                } else {
                    Text(
                        text = item.text,
                        style = TimboBody.copy(
                            color = if (item.isChecked) InkMuted else InkPrimary,
                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onToggleItem(item.id, !item.isChecked) }
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                    )
                }

                if (onDeleteItem != null) {
                    IconButton(
                        onClick = { onDeleteItem(item.id) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove item",
                            tint = InkMuted.copy(alpha = 0.55f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        var newItemText by remember { mutableStateOf("") }
        val submitNewItem = {
            if (newItemText.isNotBlank()) {
                onAddItem(newItemText.trim())
                newItemText = ""
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = submitNewItem,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add checklist item",
                    tint = if (newItemText.isNotBlank()) InkAccent else InkMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            BasicTextField(
                value = newItemText,
                onValueChange = { value ->
                    if (value.endsWith("\n")) {
                        val trimmed = value.dropLast(1).trim()
                        if (trimmed.isNotBlank()) {
                            onAddItem(trimmed)
                            newItemText = ""
                        }
                    } else {
                        newItemText = value
                    }
                },
                textStyle = TimboBody.copy(color = InkPrimary),
                cursorBrush = SolidColor(InkAccent),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitNewItem() }),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                decorationBox = { innerTextField ->
                    if (newItemText.isEmpty()) {
                        Text(
                            text = "Add a task...",
                            style = TimboBody.copy(color = InkMuted.copy(alpha = 0.65f))
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

@Composable
private fun PaperCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier
) {
    val fill by animateColorAsState(
        targetValue = if (checked) InkAccent else PaperSurface,
        animationSpec = tween(160),
        label = "checkFill"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) InkAccent else InkMuted.copy(alpha = 0.55f),
        animationSpec = tween(160),
        label = "checkBorder"
    )
    val tickColor = PaperSurface

    Canvas(modifier = modifier.size(20.dp)) {
        val radius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        drawRoundRect(
            color = fill,
            cornerRadius = radius
        )
        drawRoundRect(
            color = borderColor,
            cornerRadius = radius,
            style = Stroke(width = 1.6.dp.toPx())
        )
        if (checked) {
            val path = Path().apply {
                moveTo(size.width * 0.24f, size.height * 0.52f)
                lineTo(size.width * 0.43f, size.height * 0.72f)
                lineTo(size.width * 0.78f, size.height * 0.30f)
            }
            drawPath(
                path = path,
                color = tickColor,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}
