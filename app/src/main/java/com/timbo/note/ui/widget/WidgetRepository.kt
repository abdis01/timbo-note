package com.timbo.note.ui.widget

import android.content.Context
import com.timbo.note.data.local.entity.ContentBlockEntity
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ChecklistItem
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.model.Timbo
import com.timbo.note.data.mapper.toDomain
import kotlinx.coroutines.flow.firstOrNull

object WidgetRepository {

    private suspend fun ContentBlockEntity.toDomainWithItems(
        checklistDao: com.timbo.note.data.local.dao.ChecklistItemDao
    ): ContentBlock {
        val items: List<ChecklistItem>? = if (type == "CHECKLIST") {
            checklistDao.getItemsForBlock(id).firstOrNull()?.map { it.toDomain() }
        } else null
        return toDomain(items)
    }

    private suspend fun loadBlocks(
        timboId: String,
        contentBlockDao: com.timbo.note.data.local.dao.ContentBlockDao,
        checklistDao: com.timbo.note.data.local.dao.ChecklistItemDao
    ): List<ContentBlock> {
        return contentBlockDao.getBlocksForTimbo(timboId).firstOrNull()
            ?.sortedBy { it.position }
            ?.map { it.toDomainWithItems(checklistDao) }
            ?: emptyList()
    }

    suspend fun getWidgetTimboData(context: Context): Pair<Timbo?, String?> {
        val app = context.applicationContext as com.timbo.note.TimboApplication
        val timboDao = app.database.timboDao()
        val contentBlockDao = app.database.contentBlockDao()
        val checklistDao = app.database.checklistItemDao()
        
        val userId = com.timbo.note.domain.LocalUser.ID

        val pinnedEntity = timboDao.getPinnedTimbos(userId).firstOrNull()?.firstOrNull()
        val timbo = pinnedEntity?.let { entity ->
            entity.toDomain(loadBlocks(entity.id, contentBlockDao, checklistDao))
        } ?: timboDao.searchTimbos(userId, "").firstOrNull()?.firstOrNull()?.let { entity ->
            entity.toDomain(loadBlocks(entity.id, contentBlockDao, checklistDao))
        }

        var blockPreview: String? = null
        val firstBlock = timbo?.blocks?.firstOrNull { it.type != BlockType.DIVIDER }
        if (firstBlock != null) {
            blockPreview = when (firstBlock.type) {
                BlockType.TEXT -> firstBlock.content
                BlockType.HEADING -> firstBlock.content.substringAfter("|", firstBlock.content)
                BlockType.QUOTE -> "\"${firstBlock.content}\""
                BlockType.CALLOUT -> firstBlock.content.let { raw ->
                    try {
                        org.json.JSONObject(raw).optString("text", raw)
                    } catch (_: Exception) {
                        raw
                    }
                }
                BlockType.CODE -> firstBlock.content.substringAfter("|", firstBlock.content)
                BlockType.DIVIDER -> "—"
                BlockType.CHECKLIST, BlockType.RADIO_BUTTON -> {
                    val items = firstBlock.checklistItems
                    val done = items?.count { it.isChecked } ?: 0
                    val total = items?.size ?: 0
                    "Checklist: $done/$total done"
                }
                BlockType.REMINDER -> "Reminder"
                BlockType.IMAGE -> "Image"
                BlockType.VOICE -> "Voice note"
                BlockType.CAMERA -> "Photo"
            }
        }
        return Pair(timbo, blockPreview)
    }
}
