package com.timbo.note.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PaperLines(modifier: Modifier = Modifier, color: Color = PaperBorder, opacity: Float = 0.4f) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val yStep = 28.dp.toPx()
        var currentY = yStep
        while (currentY < size.height) {
            drawLine(
                color = color,
                start = Offset(0f, currentY),
                end = Offset(size.width, currentY),
                strokeWidth = 1.dp.toPx(),
                alpha = opacity
            )
            currentY += yStep
        }
    }
}
