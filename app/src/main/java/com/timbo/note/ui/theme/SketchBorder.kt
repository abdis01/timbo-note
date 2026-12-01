package com.timbo.note.ui.theme

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

fun Modifier.sketchBorder(
    color: Color = PaperBorder,
    strokeWidth: Float = 1f,
    shape: Shape = RoundedCornerShape(14.dp)
): Modifier {
    return this.border(strokeWidth.dp, color, shape)
}
