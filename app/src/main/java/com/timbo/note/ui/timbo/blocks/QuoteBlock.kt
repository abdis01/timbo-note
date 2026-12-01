package com.timbo.note.ui.timbo.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.*

@Composable
fun QuoteBlock(
    block: ContentBlock,
    onContentChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .heightIn(min = 30.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(InkAccent)
        )

        Spacer(Modifier.width(12.dp))

        BasicTextField(
            value = block.content,
            onValueChange = onContentChange,
            textStyle = TimboTitle.copy(
                fontSize = 17.sp,
                lineHeight = 25.sp,
                fontStyle = FontStyle.Italic,
                color = InkPrimary.copy(alpha = 0.9f)
            ),
            cursorBrush = SolidColor(InkAccent),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                if (block.content.isEmpty()) {
                    Text(
                        text = "Quote or reflection...",
                        style = TimboTitle.copy(
                            fontSize = 17.sp,
                            fontStyle = FontStyle.Italic,
                            color = InkMuted.copy(alpha = 0.5f)
                        )
                    )
                }
                innerTextField()
            }
        )
    }
}
