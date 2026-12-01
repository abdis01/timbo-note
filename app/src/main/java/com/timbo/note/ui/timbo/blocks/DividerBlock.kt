package com.timbo.note.ui.timbo.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.timbo.note.ui.theme.PaperBorder

@Composable
fun DividerBlock(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = PaperBorder, thickness = 1.dp)
        Box(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(PaperBorder)
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = PaperBorder, thickness = 1.dp)
    }
}
