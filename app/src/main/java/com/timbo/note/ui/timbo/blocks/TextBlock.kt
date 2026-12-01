package com.timbo.note.ui.timbo.blocks

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.InkAccent
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.TimboBody

@Composable
fun TextBlock(
    block: ContentBlock,
    onContentChange: (String) -> Unit,
    onSlashCommand: () -> Unit,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = false,
    onConvertBlock: ((BlockType, String) -> Unit)? = null
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(autoFocus) {
        if (autoFocus && block.content.isEmpty()) {
            try {
                focusRequester.requestFocus()
            } catch (_: Exception) {
            }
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
                val converter = onConvertBlock
                when {
                    converter != null && newContent == "# " ->
                        converter(BlockType.HEADING, "H1|")
                    converter != null && newContent == "## " ->
                        converter(BlockType.HEADING, "H2|")
                    converter != null && newContent == "### " ->
                        converter(BlockType.HEADING, "H3|")
                    converter != null && (newContent == "[] " || newContent == "- [ ] ") ->
                        converter(BlockType.CHECKLIST, "")
                    converter != null && newContent == "> " ->
                        converter(BlockType.QUOTE, "")
                    converter != null && newContent == "---" ->
                        converter(BlockType.DIVIDER, "")
                    converter != null && newContent == "```" ->
                        converter(BlockType.CODE, "code|")
                    converter != null && newContent == "/h1" ->
                        converter(BlockType.HEADING, "H1|")
                    converter != null && newContent == "/h2" ->
                        converter(BlockType.HEADING, "H2|")
                    converter != null && newContent == "/todo" ->
                        converter(BlockType.CHECKLIST, "")
                    converter != null && newContent == "/callout" ->
                        converter(BlockType.CALLOUT, "")
                    converter != null && newContent == "/quote" ->
                        converter(BlockType.QUOTE, "")
                    converter != null && newContent == "/code" ->
                        converter(BlockType.CODE, "code|")
                    converter != null && newContent == "/divider" ->
                        converter(BlockType.DIVIDER, "")
                    newContent.endsWith("/") && (newContent == "/" || newContent.endsWith("\n/") || newContent.endsWith(" /")) -> {
                        onContentChange(newContent.dropLast(1))
                        onSlashCommand()
                    }
                    else -> onContentChange(newContent)
                }
            },
            textStyle = TimboBody.copy(color = InkPrimary),
            cursorBrush = SolidColor(InkAccent),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            decorationBox = { innerTextField ->
                if (block.content.isEmpty()) {
                    Text(
                        text = "Write, or type '/' for blocks (# , [] , > , ---)...",
                        style = TimboBody.copy(color = InkMuted.copy(alpha = 0.55f))
                    )
                }
                innerTextField()
            }
        )
    }
}
