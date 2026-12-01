package com.timbo.note.data.repository

import com.timbo.note.data.local.dao.ChatMessageDao
import com.timbo.note.data.local.dao.TimboDao
import com.timbo.note.data.local.dao.ContentBlockDao
import com.timbo.note.data.local.dao.ChecklistItemDao
import com.timbo.note.data.mapper.toDomain
import com.timbo.note.data.mapper.toEntity
import com.timbo.note.data.network.*
import com.timbo.note.domain.ai.AICommandExecutor
import com.timbo.note.domain.model.ChatMessage
import com.timbo.note.domain.util.LocalProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ChatResult(val reply: String, val executedCommands: List<String>)

class AIChatRepository(
    private val timboAIService: TimboAIService,
    private val chatMessageDao: ChatMessageDao,
    private val timboDao: TimboDao,
    private val contentBlockDao: ContentBlockDao,
    private val checklistItemDao: ChecklistItemDao,
    private val aiCommandExecutor: AICommandExecutor,
    private val profileRepository: LocalProfileRepository
) {

    fun getChatMessages(userId: String, timboId: String?): Flow<List<ChatMessage>> {
        return if (timboId != null) {
            chatMessageDao.getTimboChat(timboId).map { items -> items.map { it.toDomain() } }
        } else {
            chatMessageDao.getGlobalChat(userId).map { items -> items.map { it.toDomain() } }
        }
    }

    suspend fun clearChat(userId: String, timboId: String?) {
        chatMessageDao.clearChat(userId, timboId)
    }

    suspend fun getTimboTitle(timboId: String): String? {
        return timboDao.getTimboById(timboId).firstOrNull()?.title?.takeIf { it.isNotBlank() }
    }

    suspend fun sendMessage(message: String, timboId: String?, userId: String): ChatResult {
        // 1. Save user message
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            userId = userId,
            timboId = timboId,
            role = com.timbo.note.domain.model.MessageRole.USER,
            content = message,
            createdAt = System.currentTimeMillis()
        )
        chatMessageDao.insertMessage(userMsg.toEntity())

        // 2. Load last 10 messages for history
        val dbMessages = if (timboId != null) {
            chatMessageDao.getTimboChat(timboId).firstOrNull() ?: emptyList()
        } else {
            chatMessageDao.getGlobalChat(userId).firstOrNull() ?: emptyList()
        }

        val history = dbMessages.takeLast(10).map {
            MessageDto(role = if (it.role.equals("USER", ignoreCase = true)) "user" else "assistant", content = it.content)
        }

        // 3. Load recent 5 Timbos with actual content previews
        val recentTimbos = timboDao.searchTimbos(userId, "").firstOrNull()?.take(5) ?: emptyList()
        val recentSummaries = mutableListOf<TimboSummaryDto>()
        for (t in recentTimbos) {
            val blocks = contentBlockDao.getBlocksForTimbo(t.id).firstOrNull() ?: emptyList()
            val firstBlock = blocks.firstOrNull()
            val preview = if (firstBlock != null) {
                when (firstBlock.type) {
                    com.timbo.note.domain.model.BlockType.TEXT.name -> firstBlock.content.take(80)
                    com.timbo.note.domain.model.BlockType.HEADING.name ->
                        firstBlock.content.substringAfter("|", firstBlock.content).take(80)
                    com.timbo.note.domain.model.BlockType.CALLOUT.name ->
                        try { org.json.JSONObject(firstBlock.content).optString("text", firstBlock.content) } catch (_: Exception) { firstBlock.content }.take(80)
                    com.timbo.note.domain.model.BlockType.QUOTE.name,
                    com.timbo.note.domain.model.BlockType.CODE.name -> firstBlock.content.take(80)
                    com.timbo.note.domain.model.BlockType.CHECKLIST.name,
                    com.timbo.note.domain.model.BlockType.RADIO_BUTTON.name -> {
                        val items = checklistItemDao.getItemsForBlock(firstBlock.id).firstOrNull() ?: emptyList()
                        items.joinToString(", ") { it.text }.take(80)
                    }
                    else -> "[${firstBlock.type.lowercase()}]"
                }
            } else "Empty"
            recentSummaries.add(TimboSummaryDto(
                id = t.id,
                title = t.title,
                contentPreview = preview,
                hasAlarm = t.alarmTime != null,
                alarmTime = t.alarmTime
            ))
        }

        val currentTimboSummary = if (timboId != null) {
            val t = timboDao.getTimboById(timboId).firstOrNull()
            if (t != null) {
                val blocks = contentBlockDao.getBlocksForTimbo(t.id).firstOrNull() ?: emptyList()
                val previewParts = mutableListOf<String>()
                for (b in blocks) {
                    val part = when (b.type) {
                        com.timbo.note.domain.model.BlockType.TEXT.name -> b.content.take(120)
                        com.timbo.note.domain.model.BlockType.CHECKLIST.name,
                        com.timbo.note.domain.model.BlockType.RADIO_BUTTON.name -> {
                            val items = checklistItemDao.getItemsForBlock(b.id).firstOrNull() ?: emptyList()
                            items.joinToString(", ") { it.text }.take(120)
                        }
                        else -> "[${b.type.lowercase()}]"
                    }
                    previewParts.add(part)
                }
                val preview = previewParts.joinToString("\n").take(300)
                TimboSummaryDto(
                    id = t.id,
                    title = t.title,
                    contentPreview = preview,
                    hasAlarm = t.alarmTime != null,
                    alarmTime = t.alarmTime
                )
            } else null
        } else null

        val userName = profileRepository.getOrCreate().name

        val contextDto = TimboContextDto(
            userName = userName,
            today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
            recentTimbos = recentSummaries,
            currentTimbo = currentTimboSummary
        )

        // 4. Build request
        val request = TimboAIRequest(
            message = message,
            history = history,
            context = contextDto
        )

        // 5. Call service
        return try {
            val response = timboAIService.sendMessage(request)

            // 6. Save assistant reply
            val aiMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                userId = userId,
                timboId = timboId,
                role = com.timbo.note.domain.model.MessageRole.ASSISTANT,
                content = response.reply,
                createdAt = System.currentTimeMillis()
            )
            chatMessageDao.insertMessage(aiMsg.toEntity())

            // 7. Execute commands
            val executed = if (response.commands != null) {
                aiCommandExecutor.executeCommands(response.commands, userId)
            } else emptyList()

            ChatResult(response.reply, executed)
        } catch (e: Exception) {
            e.printStackTrace()
            val errorMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                userId = userId,
                timboId = timboId,
                role = com.timbo.note.domain.model.MessageRole.ASSISTANT,
                content = "Sorry, I had trouble reaching the server. Please try again.",
                createdAt = System.currentTimeMillis()
            )
            chatMessageDao.insertMessage(errorMsg.toEntity())
            ChatResult(errorMsg.content, emptyList())
        }
    }
}
