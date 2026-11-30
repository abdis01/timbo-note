package com.timbo.note.ui.timbo.blocks

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.TimboBody

import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect

@Composable
fun TextBlock(
    block: ContentBlock,
    onContentChange: (String) -> Unit,
    onSlashCommand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        if (block.content.isEmpty()) {
            focusRequester.requestFocus()
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        BasicTextField(
            value = block.content,
            onValueChange = { newContent ->
                if (newContent.endsWith("/") && (newContent == "/" || newContent.endsWith("\n/") || newContent.endsWith(" /"))) {
                    onContentChange(newContent.dropLast(1))
                    onSlashCommand()
                } else {
                    onContentChange(newContent)
                }
            },
            textStyle = TimboBody.copy(color = InkPrimary),
            cursorBrush = SolidColor(InkPrimary),
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            decorationBox = { innerTextField ->
                if (block.content.isEmpty()) {
                    Text(
                        text = "Type '/' for commands",
                        style = TimboBody.copy(color = InkMuted.copy(alpha = 0.5f))
                    )
                }
                innerTextField()
            }
        )
    }
}
