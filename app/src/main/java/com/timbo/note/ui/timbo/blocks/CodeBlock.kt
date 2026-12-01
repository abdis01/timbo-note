package com.timbo.note.ui.timbo.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.components.NoteExportHelper
import com.timbo.note.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun CodeBlock(
    block: ContentBlock,
    onContentChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val (lang, code) = NoteExportHelper.parseCodeContent(block.content)
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1600)
            copied = false
        }
    }

    val languages = listOf("code", "kotlin", "js", "python", "sql", "bash")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CodeSurface)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lang,
                style = TimboMono.copy(fontSize = 11.sp, color = CodeInk.copy(alpha = 0.65f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        val next = languages[(languages.indexOf(lang) + 1) % languages.size]
                        onContentChange("$next|$code")
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(enabled = code.isNotBlank()) {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = "Copy code",
                    tint = if (copied) InkAccent else CodeInk.copy(alpha = 0.72f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (copied) "Copied" else "Copy",
                    style = TimboMono.copy(
                        fontSize = 11.sp,
                        color = if (copied) InkAccent else CodeInk.copy(alpha = 0.72f)
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        BasicTextField(
            value = code,
            onValueChange = { updated -> onContentChange("$lang|$updated") },
            textStyle = TimboMono.copy(color = CodeInk),
            cursorBrush = SolidColor(InkAccent),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                if (code.isEmpty()) {
                    Text(
                        text = "// Paste or write code...",
                        style = TimboMono.copy(color = CodeInk.copy(alpha = 0.4f))
                    )
                }
                innerTextField()
            }
        )
    }
}
