package com.timbo.note.domain.repository

import com.timbo.note.domain.model.*
import kotlinx.coroutines.flow.Flow

interface FolderRepository {
    suspend fun getOrCreateTodayFolder(userId: String): Folder
    fun getAllFolders(userId: String): Flow<List<Folder>>
    fun getFolderById(id: String): Flow<Folder?>
    suspend fun deleteFolder(id: String)
}

interface TimboRepository {
    suspend fun createTimbo(timbo: Timbo)
    suspend fun updateTimbo(timbo: Timbo)
    suspend fun deleteTimbo(id: String)
    fun getTimbosForFolder(folderId: String): Flow<List<Timbo>>
    fun getTimboById(id: String): Flow<Timbo?>
    fun getAllTimbos(userId: String): Flow<List<Timbo>>
    fun searchTimbos(userId: String, query: String): Flow<List<Timbo>>
    fun getPinnedTimbos(userId: String): Flow<List<Timbo>>
}

interface ContentBlockRepository {
    suspend fun addBlock(block: ContentBlock)
    suspend fun updateBlock(block: ContentBlock)
    suspend fun deleteBlock(id: String)
    fun getBlocksForTimbo(timboId: String): Flow<List<ContentBlock>>
    
    suspend fun addChecklistItem(item: ChecklistItem)
    suspend fun updateChecklistItem(item: ChecklistItem)
    suspend fun deleteChecklistItem(itemId: String)
    suspend fun toggleChecklistItem(itemId: String, isChecked: Boolean)
}

interface ChatRepository {
    suspend fun sendMessage(message: ChatMessage)
    fun getGlobalChat(userId: String): Flow<List<ChatMessage>>
    fun getTimboChat(timboId: String): Flow<List<ChatMessage>>
    suspend fun clearChat(userId: String, timboId: String?)
}
