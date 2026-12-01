package com.timbo.note.domain.ai

import com.timbo.note.data.network.AICommandDto
import com.timbo.note.domain.alarm.AlarmScheduler
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ChecklistItem
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.ContentBlockRepository
import com.timbo.note.domain.repository.FolderRepository
import com.timbo.note.domain.repository.TimboRepository
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class AICommandExecutor(
    private val timboRepository: TimboRepository,
    private val contentBlockRepository: ContentBlockRepository,
    private val folderRepository: FolderRepository,
    private val alarmScheduler: AlarmScheduler
) {
    suspend fun executeCommands(commands: List<AICommandDto>, userId: String): List<String> {
        val executedActions = mutableListOf<String>()

        for (command in commands) {
            try {
                when (command.type) {
                    "create_timbo" -> {
                        val title = command.data.get("title")?.asString ?: "New Timbo"
                        val folder = folderRepository.getOrCreateTodayFolder(userId)
                        val timboId = UUID.randomUUID().toString()

                        val alarmTime = if (command.data.has("alarmTime") && !command.data.get("alarmTime").isJsonNull) {
                            command.data.get("alarmTime").asLong
                        } else null

                        val timbo = Timbo(
                            id = timboId,
                            folderId = folder.id,
                            userId = userId,
                            title = title,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis(),
                            alarm = if (alarmTime != null) com.timbo.note.domain.model.AlarmInfo(alarmTime, com.timbo.note.domain.model.AlarmRepeat.NONE, "") else null
                        )
                        timboRepository.createTimbo(timbo)

                        if (command.data.has("content") && !command.data.has("blocks")) {
                            val contentStr = command.data.get("content").asString
                            val block = ContentBlock(
                                id = UUID.randomUUID().toString(),
                                timboId = timboId,
                                type = BlockType.TEXT,
                                content = contentStr,
                                position = 0
                            )
                            contentBlockRepository.addBlock(block)
                        }

                        if (command.data.has("blocks")) {
                            val blocksJson = command.data.getAsJsonArray("blocks")
                            blocksJson.forEachIndexed { index, blockElement ->
                                val blockObj = blockElement.asJsonObject
                                val typeStr = blockObj.get("type")?.asString ?: "text"
                                val type = when(typeStr.lowercase()) {
                                    "checklist" -> BlockType.CHECKLIST
                                    "heading" -> BlockType.HEADING
                                    "callout" -> BlockType.CALLOUT
                                    "quote" -> BlockType.QUOTE
                                    "code" -> BlockType.CODE
                                    "divider" -> BlockType.DIVIDER
                                    else -> BlockType.TEXT
                                }
                                val block = ContentBlock(
                                    id = UUID.randomUUID().toString(),
                                    timboId = timboId,
                                    type = type,
                                    content = blockObj.get("content")?.asString ?: "",
                                    position = index
                                )
                                contentBlockRepository.addBlock(block)

                                if (type == BlockType.CHECKLIST && blockObj.has("items")) {
                                    val itemsObj = blockObj.getAsJsonArray("items")
                                    itemsObj.forEachIndexed { itemIdx, itemEl ->
                                        val itemText = itemEl.asString
                                        contentBlockRepository.addChecklistItem(
                                            ChecklistItem(id = UUID.randomUUID().toString(), blockId = block.id, text = itemText, isChecked = false, position = itemIdx)
                                        )
                                    }
                                }
                            }
                        }

                        if (alarmTime != null) {
                            alarmScheduler.scheduleAlarm(timboId, title, alarmTime, com.timbo.note.domain.model.AlarmRepeat.NONE)
                            executedActions.add("✓ Created ''$title'' and set alarm")
                        } else {
                            executedActions.add("✓ Created ''$title'' Timbo")
                        }
                    }
                    "set_alarm" -> {
                        val timboId = command.data.get("timboId")?.asString ?: continue
                        val alarmTime = command.data.get("alarmTime")?.asLong ?: continue

                        val timbo = timboRepository.getTimboById(timboId).firstOrNull()
                        if (timbo != null) {
                            val updatedTimbo = timbo.copy(alarm = com.timbo.note.domain.model.AlarmInfo(alarmTime, com.timbo.note.domain.model.AlarmRepeat.NONE, ""))
                            timboRepository.updateTimbo(updatedTimbo)
                            alarmScheduler.scheduleAlarm(timboId, timbo.title, alarmTime, com.timbo.note.domain.model.AlarmRepeat.NONE)
                            executedActions.add("✓ Alarm set for ''${timbo.title}''")
                        }
                    }
                    "pin_timbo" -> {
                        val timboId = command.data.get("timboId")?.asString ?: continue
                        val timbo = timboRepository.getTimboById(timboId).firstOrNull()
                        if (timbo != null) {
                            timboRepository.updateTimbo(timbo.copy(isPinned = true))
                            executedActions.add("✓ Pinned ''${timbo.title}''")
                        }
                    }
                    "update_timbo" -> {
                        val timboId = command.data.get("timboId")?.asString ?: continue
                        val title = command.data.get("title")?.asString
                        val timbo = timboRepository.getTimboById(timboId).firstOrNull()
                        if (timbo != null && title != null) {
                            timboRepository.updateTimbo(timbo.copy(title = title))
                            executedActions.add("✓ Updated ''$title''")
                        }
                    }
                    "search_timbos" -> {
                        val query = command.data.get("query")?.asString ?: continue
                        val results = timboRepository.searchTimbos(userId, query).firstOrNull() ?: emptyList()
                        if (results.isEmpty()) {
                            executedActions.add("No Timbos found matching ''$query''")
                        } else {
                            val titles = results.joinToString(", ") { "'${it.title}'" }
                            executedActions.add("Found ${results.size} Timbo(s): $titles")
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return executedActions
    }
}
