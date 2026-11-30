package com.timbo.note.ui.theme

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.random.Random

/**
 * A very quiet paper grain. It should be felt, not noticed.
 */
@Composable
fun PaperCanvas(modifier: Modifier = Modifier) {
    val isDark = TimboPalette.isDark
    val bitmap = remember(isDark) {
        val bmp = Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        val paint = AndroidPaint().apply {
            color = if (isDark) {
                android.graphics.Color.argb(10, 255, 255, 255)
            } else {
                android.graphics.Color.argb(9, 20, 30, 22)
            }
            style = AndroidPaint.Style.FILL
            isAntiAlias = true
        }

        for (i in 0..4200) {
            val x = Random.nextFloat() * 600
            val y = Random.nextFloat() * 600
            val radius = Random.nextFloat() * 1.3f
            canvas.drawCircle(x, y, radius, paint)
        }
        bmp.asImageBitmap()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val patternWidth = bitmap.width.toFloat()
        val patternHeight = bitmap.height.toFloat()

        var startX = 0f
        while (startX < size.width) {
            var startY = 0f
            while (startY < size.height) {
                drawImage(image = bitmap, topLeft = Offset(startX, startY))
                startY += patternHeight
            }
            startX += patternWidth
        }
    }
}
