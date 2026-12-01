package com.timbo.note.ui.components

import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.model.Timbo
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NoteExportHelper {

    fun cleanHeadingContent(raw: String): Pair<Int, String> {
        return when {
            raw.startsWith("H1|") -> 1 to raw.removePrefix("H1|")
            raw.startsWith("H2|") -> 2 to raw.removePrefix("H2|")
            raw.startsWith("H3|") -> 3 to raw.removePrefix("H3|")
            else -> 1 to raw
        }
    }

    fun parseCalloutContent(raw: String): Pair<String, String> {
        return try {
            val json = JSONObject(raw)
            val tone = json.optString("tone", "note")
            val text = json.optString("text", "")
            tone to text
        } catch (_: Exception) {
            "note" to raw
        }
    }

    fun encodeCalloutContent(tone: String, text: String): String {
        return JSONObject().apply {
            put("tone", tone)
            put("text", text)
        }.toString()
    }

    fun parseCodeContent(raw: String): Pair<String, String> {
        val idx = raw.indexOf("|")
        return if (idx in 1..20 && !raw.substring(0, idx).contains('\n')) {
            raw.substring(0, idx) to raw.substring(idx + 1)
        } else {
            "code" to raw
        }
    }

    fun blockPreview(block: ContentBlock): String {
        return when (block.type) {
            BlockType.TEXT -> block.content.trim()
            BlockType.HEADING -> cleanHeadingContent(block.content).second.trim()
            BlockType.CALLOUT -> parseCalloutContent(block.content).second.trim()
            BlockType.QUOTE -> "\"${block.content.trim()}\""
            BlockType.CODE -> parseCodeContent(block.content).second.trim()
            BlockType.DIVIDER -> "—"
            BlockType.CHECKLIST, BlockType.RADIO_BUTTON -> {
                val items = block.checklistItems.orEmpty()
                if (items.isEmpty()) "Empty checklist"
                else {
                    val done = items.count { it.isChecked }
                    val sample = items.firstOrNull { !it.isChecked }?.text ?: items.first().text
                    "$done/${items.size} done · $sample"
                }
            }
            BlockType.IMAGE -> if (block.content.isNotBlank()) "Attached image" else "Empty image slot"
            BlockType.CAMERA -> if (block.content.isNotBlank()) "Captured photo" else "Camera ready"
            BlockType.VOICE -> if (block.content.isNotBlank()) "Voice memo" else "Voice slot"
            BlockType.REMINDER -> {
                val ts = try { JSONObject(block.content).optLong("timestamp", 0L) } catch (_: Exception) { 0L }
                if (ts > 0L) {
                    "Reminder: " + SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(ts))
                } else "Unscheduled reminder"
            }
        }
    }

    fun timboPreview(timbo: Timbo): String {
        val meaningful = timbo.blocks
            .sortedBy { it.position }
            .firstOrNull { block ->
                when (block.type) {
                    BlockType.DIVIDER -> false
                    BlockType.CHECKLIST, BlockType.RADIO_BUTTON -> !block.checklistItems.isNullOrEmpty()
                    BlockType.CALLOUT -> parseCalloutContent(block.content).second.isNotBlank()
                    BlockType.HEADING -> cleanHeadingContent(block.content).second.isNotBlank()
                    BlockType.CODE -> parseCodeContent(block.content).second.isNotBlank()
                    else -> block.content.isNotBlank()
                }
            }
        return meaningful?.let { blockPreview(it) } ?: "Blank page"
    }

    fun countWords(timbo: Timbo): Int {
        val parts = mutableListOf<String>()
        if (timbo.title.isNotBlank()) parts.add(timbo.title)
        timbo.blocks.forEach { block ->
            when (block.type) {
                BlockType.TEXT, BlockType.QUOTE -> parts.add(block.content)
                BlockType.HEADING -> parts.add(cleanHeadingContent(block.content).second)
                BlockType.CALLOUT -> parts.add(parseCalloutContent(block.content).second)
                BlockType.CODE -> parts.add(parseCodeContent(block.content).second)
                BlockType.CHECKLIST, BlockType.RADIO_BUTTON -> {
                    block.checklistItems?.forEach { parts.add(it.text) }
                }
                else -> {}
            }
        }
        return parts.joinToString(" ")
            .trim()
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
    }

    fun toMarkdown(timbo: Timbo): String {
        return buildString {
            appendLine("# ${timbo.title.ifBlank { "Untitled" }}")
            appendLine()
            timbo.blocks.sortedBy { it.position }.forEach { block ->
                when (block.type) {
                    BlockType.TEXT -> if (block.content.isNotBlank()) {
                        appendLine(block.content.trim())
                        appendLine()
                    }
                    BlockType.HEADING -> {
                        val (level, text) = cleanHeadingContent(block.content)
                        if (text.isNotBlank()) {
                            appendLine("${"#".repeat(level.coerceIn(1, 3))} $text")
                            appendLine()
                        }
                    }
                    BlockType.CHECKLIST, BlockType.RADIO_BUTTON -> {
                        val items = block.checklistItems.orEmpty()
                        if (items.isNotEmpty()) {
                            items.sortedBy { it.position }.forEach { item ->
                                appendLine("- [${if (item.isChecked) "x" else " "}] ${item.text}")
                            }
                            appendLine()
                        }
                    }
                    BlockType.CALLOUT -> {
                        val (tone, text) = parseCalloutContent(block.content)
                        if (text.isNotBlank()) {
                            appendLine("> **${tone.replaceFirstChar { it.uppercase() }}:** $text")
                            appendLine()
                        }
                    }
                    BlockType.QUOTE -> if (block.content.isNotBlank()) {
                        appendLine("> ${block.content.trim()}")
                        appendLine()
                    }
                    BlockType.CODE -> {
                        val (lang, code) = parseCodeContent(block.content)
                        if (code.isNotBlank()) {
                            appendLine("```$lang")
                            appendLine(code)
                            appendLine("```")
                            appendLine()
                        }
                    }
                    BlockType.DIVIDER -> {
                        appendLine("---")
                        appendLine()
                    }
                    BlockType.REMINDER -> {
                        val ts = try { JSONObject(block.content).optLong("timestamp", 0L) } catch (_: Exception) { 0L }
                        val label = try { JSONObject(block.content).optString("label", "Reminder") } catch (_: Exception) { "Reminder" }
                        if (ts > 0L) {
                            val fmt = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()).format(Date(ts))
                            appendLine("- Reminder ($label): $fmt")
                            appendLine()
                        }
                    }
                    BlockType.IMAGE -> if (block.content.isNotBlank()) appendLine("[Image: ${block.content}]").appendLine()
                    BlockType.CAMERA -> if (block.content.isNotBlank()) appendLine("[Photo: ${block.content}]").appendLine()
                    BlockType.VOICE -> if (block.content.isNotBlank()) appendLine("[Voice Memo]").appendLine()
                }
            }
        }.trim()
    }

    fun exportAllMarkdown(timbos: List<Timbo>): String {
        if (timbos.isEmpty()) return "# Timbo Note Export\n\nNo pages yet."
        return timbos
            .sortedByDescending { it.updatedAt }
            .joinToString("\n\n---\n\n") { toMarkdown(it) }
    }
}
