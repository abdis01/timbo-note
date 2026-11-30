package com.timbo.note.domain.util

import com.timbo.note.data.local.dao.FolderDao
import com.timbo.note.data.local.entity.FolderEntity
import com.timbo.note.data.mapper.toDomain
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class FolderManager(
    private val folderDao: FolderDao
) {
    suspend fun getOrCreateTodayFolder(userId: String): com.timbo.note.domain.model.Folder {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayLabelFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        
        val dateString = dateFormat.format(Date())
        val dayLabelString = dayLabelFormat.format(Date())

        val existingFolderEntity = folderDao.getFolderByDate(dateString).firstOrNull()

        if (existingFolderEntity != null) {
            return existingFolderEntity.toDomain()
        }

        val newFolder = FolderEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            date = dateString,
            dayLabel = dayLabelString,
            createdAt = System.currentTimeMillis()
        )
        folderDao.insertFolder(newFolder)
        return newFolder.toDomain()
    }
}
