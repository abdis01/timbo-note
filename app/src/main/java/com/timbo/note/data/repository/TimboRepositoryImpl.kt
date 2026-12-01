package com.timbo.note.data.repository

import com.timbo.note.data.local.dao.ChecklistItemDao
import com.timbo.note.data.local.dao.ContentBlockDao
import com.timbo.note.data.local.dao.TimboDao
import com.timbo.note.data.mapper.toDomain
import com.timbo.note.data.mapper.toEntity
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.TimboRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class TimboRepositoryImpl(
    private val timboDao: TimboDao,
    private val contentBlockDao: ContentBlockDao,
    private val checklistItemDao: ChecklistItemDao
) : TimboRepository {

    private suspend fun loadBlocksForTimbo(timboId: String): List<ContentBlock> {
        return contentBlockDao.getBlocksForTimbo(timboId).first().map { entity ->
            val items = if (entity.type == BlockType.CHECKLIST.name || entity.type == BlockType.RADIO_BUTTON.name) {
                checklistItemDao.getItemsForBlock(entity.id).first().map { it.toDomain() }
            } else null
            entity.toDomain(items)
        }
    }

    override suspend fun createTimbo(timbo: Timbo) {
        timboDao.insertTimbo(timbo.toEntity())
    }

    override suspend fun updateTimbo(timbo: Timbo) {
        timboDao.updateTimbo(timbo.toEntity())
    }

    override suspend fun deleteTimbo(id: String) {
        timboDao.deleteTimbo(id)
    }

    override fun getTimbosForFolder(folderId: String): Flow<List<Timbo>> {
        return timboDao.getTimbosForFolder(folderId).map { entities ->
            entities.map { it.toDomain(loadBlocksForTimbo(it.id)) }
        }
    }

    override fun getTimboById(id: String): Flow<Timbo?> {
        return timboDao.getTimboById(id).map { it?.toDomain(loadBlocksForTimbo(it.id)) }
    }

    override fun getAllTimbos(userId: String): Flow<List<Timbo>> {
        return timboDao.getAllTimbos(userId).map { entities ->
            entities.map { it.toDomain(loadBlocksForTimbo(it.id)) }
        }
    }

    override fun searchTimbos(userId: String, query: String): Flow<List<Timbo>> {
        return timboDao.searchTimbos(userId, query).map { entities ->
            entities.map { it.toDomain(loadBlocksForTimbo(it.id)) }
        }
    }

    override fun getPinnedTimbos(userId: String): Flow<List<Timbo>> {
        return timboDao.getPinnedTimbos(userId).map { entities ->
            entities.map { it.toDomain(loadBlocksForTimbo(it.id)) }
        }
    }
}
