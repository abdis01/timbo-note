package com.timbo.note.data.repository

import com.timbo.note.data.local.dao.ChecklistItemDao
import com.timbo.note.data.local.dao.ContentBlockDao
import com.timbo.note.data.mapper.toDomain
import com.timbo.note.data.mapper.toEntity
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.repository.ContentBlockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ContentBlockRepositoryImpl(
    private val contentBlockDao: ContentBlockDao,
    private val checklistItemDao: ChecklistItemDao
) : ContentBlockRepository {
    override suspend fun addBlock(block: ContentBlock) {
        contentBlockDao.insertBlock(block.toEntity())
        if (block.type == BlockType.CHECKLIST || block.type == BlockType.RADIO_BUTTON) {
            block.checklistItems?.forEach { item ->
                checklistItemDao.insertItem(item.toEntity().copy(blockId = block.id))
            }
        }
    }

    override suspend fun updateBlock(block: ContentBlock) {
        contentBlockDao.updateBlock(block.toEntity())
        if (block.checklistItems != null && (block.type == BlockType.CHECKLIST || block.type == BlockType.RADIO_BUTTON)) {
            val existingItems = checklistItemDao.getItemsForBlock(block.id).first()
            val existingIds = existingItems.map { it.id }.toSet()
            val newIds = block.checklistItems.map { it.id }.toSet()

            val idsToDelete = existingIds - newIds
            if (idsToDelete.isNotEmpty()) {
                idsToDelete.forEach { id -> checklistItemDao.deleteItem(id) }
            }

            block.checklistItems.forEach { item ->
                val entity = item.toEntity().copy(blockId = block.id)
                if (item.id in existingIds) {
                    checklistItemDao.updateItem(entity)
                } else {
                    checklistItemDao.insertItem(entity)
                }
            }
        }
    }

    override suspend fun deleteBlock(id: String) {
        contentBlockDao.deleteBlock(id)
    }

    override fun getBlocksForTimbo(timboId: String): Flow<List<ContentBlock>> {
        return contentBlockDao.getBlocksForTimbo(timboId).map { entities ->
            entities.map { entity ->
                val items = if (entity.type == BlockType.CHECKLIST.name || entity.type == BlockType.RADIO_BUTTON.name) {
                    checklistItemDao.getItemsForBlock(entity.id).first().map { it.toDomain() }
                } else null
                entity.toDomain(items)
            }
        }
    }

    override suspend fun addChecklistItem(item: com.timbo.note.domain.model.ChecklistItem) {
        checklistItemDao.insertItem(item.toEntity())
    }

    override suspend fun updateChecklistItem(item: com.timbo.note.domain.model.ChecklistItem) {
        checklistItemDao.updateItem(item.toEntity())
    }

    override suspend fun deleteChecklistItem(itemId: String) {
        checklistItemDao.deleteItem(itemId)
    }

    override suspend fun toggleChecklistItem(itemId: String, isChecked: Boolean) {
        checklistItemDao.toggleItem(itemId, isChecked)
    }
}
