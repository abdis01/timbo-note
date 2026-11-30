package com.timbo.note.data.repository

import com.timbo.note.data.local.dao.FolderDao
import com.timbo.note.data.mapper.toDomain
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.repository.FolderRepository
import com.timbo.note.domain.util.FolderManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FolderRepositoryImpl(
    private val folderDao: FolderDao,
    private val folderManager: FolderManager
) : FolderRepository {
    override suspend fun getOrCreateTodayFolder(userId: String): Folder {
        return folderManager.getOrCreateTodayFolder(userId)
    }

    override fun getAllFolders(userId: String): Flow<List<Folder>> {
        return folderDao.getAllFolders(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getFolderById(id: String): Flow<Folder?> {
        return folderDao.getFolderById(id).map { it?.toDomain() }
    }

    override suspend fun deleteFolder(id: String) {
        folderDao.deleteFolderById(id)
    }
}
