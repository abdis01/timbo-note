package com.timbo.note.domain.model

enum class BlockType {
    TEXT,
    HEADING,
    CHECKLIST,
    CALLOUT,
    QUOTE,
    CODE,
    DIVIDER,
    IMAGE,
    CAMERA,
    VOICE,
    REMINDER,
    RADIO_BUTTON
}

enum class AlarmRepeat { NONE, DAILY, WEEKLY }
enum class MessageRole { USER, ASSISTANT }
enum class AIProvider(val displayName: String) {
    GROQ("Groq"),
    OPENAI("OpenAI"),
    GEMINI("Gemini")
}

data class AlarmInfo(val time: Long, val repeat: AlarmRepeat, val sound: String)

data class Folder(
    val id: String,
    val userId: String,
    val date: String,
    val dayLabel: String,
    val timbos: List<Timbo> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class Timbo(
    val id: String,
    val folderId: String,
    val userId: String,
    val title: String,
    val blocks: List<ContentBlock> = emptyList(),
    val alarm: AlarmInfo? = null,
    val isPinned: Boolean = false,
    val isWidget: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ContentBlock(
    val id: String,
    val timboId: String,
    val type: BlockType,
    val content: String,
    val checklistItems: List<ChecklistItem>? = null,
    val position: Int
)

data class ChecklistItem(
    val id: String,
    val blockId: String,
    val text: String,
    val isChecked: Boolean = false,
    val position: Int
)

data class ChatMessage(
    val id: String,
    val userId: String,
    val timboId: String?,
    val role: MessageRole,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)
