package com.timbo.note.data.mapper

import com.timbo.note.data.local.entity.*
import com.timbo.note.domain.model.*

fun FolderEntity.toDomain(timbos: List<Timbo> = emptyList()) = Folder(
    id = id,
    userId = userId,
    date = date,
    dayLabel = dayLabel,
    timbos = timbos,
    createdAt = createdAt
)

fun Folder.toEntity() = FolderEntity(
    id = id,
    userId = userId,
    date = date,
    dayLabel = dayLabel,
    createdAt = createdAt
)

fun TimboEntity.toDomain(blocks: List<ContentBlock> = emptyList()) = Timbo(
    id = id,
    folderId = folderId,
    userId = userId,
    title = title,
    blocks = blocks,
    alarm = if (alarmTime != null && alarmRepeat != null) {
        AlarmInfo(
            time = alarmTime,
            repeat = try { AlarmRepeat.valueOf(alarmRepeat.uppercase()) } catch (e: Exception) { AlarmRepeat.NONE },
            sound = alarmSound
        )
    } else null,
    isPinned = isPinned,
    isWidget = isWidget,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Timbo.toEntity() = TimboEntity(
    id = id,
    folderId = folderId,
    userId = userId,
    title = title,
    createdAt = createdAt,
    updatedAt = updatedAt,
    alarmTime = alarm?.time,
    alarmRepeat = alarm?.repeat?.name,
    alarmSound = alarm?.sound ?: "timbo_bell",
    isPinned = isPinned,
    isWidget = isWidget,
    widgetId = null // Optional or unmapped
)

fun ContentBlockEntity.toDomain(checklistItems: List<ChecklistItem>? = null) = ContentBlock(
    id = id,
    timboId = timboId,
    type = try { BlockType.valueOf(type.uppercase()) } catch (e: Exception) { BlockType.TEXT },
    content = content,
    checklistItems = checklistItems,
    position = position
)

fun ContentBlock.toEntity() = ContentBlockEntity(
    id = id,
    timboId = timboId,
    type = type.name,
    content = content,
    position = position
)

fun ChecklistItemEntity.toDomain() = ChecklistItem(
    id = id,
    blockId = blockId,
    text = text,
    isChecked = isChecked,
    position = position
)

fun ChecklistItem.toEntity() = ChecklistItemEntity(
    id = id,
    blockId = blockId,
    text = text,
    isChecked = isChecked,
    position = position
)

fun ChatMessageEntity.toDomain() = ChatMessage(
    id = id,
    userId = userId,
    timboId = timboId,
    role = try { MessageRole.valueOf(role.uppercase()) } catch (e: Exception) { MessageRole.USER },
    content = content,
    createdAt = createdAt
)

fun ChatMessage.toEntity() = ChatMessageEntity(
    id = id,
    userId = userId,
    timboId = timboId,
    role = role.name,
    content = content,
    createdAt = createdAt
)
