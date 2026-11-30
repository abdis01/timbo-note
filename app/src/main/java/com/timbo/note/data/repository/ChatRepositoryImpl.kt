package com.timbo.note.data.repository

import com.timbo.note.data.local.dao.ChatMessageDao
import com.timbo.note.data.mapper.toDomain
import com.timbo.note.data.mapper.toEntity
import com.timbo.note.domain.model.ChatMessage
import com.timbo.note.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChatRepositoryImpl(
    private val chatMessageDao: ChatMessageDao
) : ChatRepository {
    override suspend fun sendMessage(message: ChatMessage) {
        chatMessageDao.insertMessage(message.toEntity())
    }

    override fun getGlobalChat(userId: String): Flow<List<ChatMessage>> {
        return chatMessageDao.getGlobalChat(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTimboChat(timboId: String): Flow<List<ChatMessage>> {
        return chatMessageDao.getTimboChat(timboId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun clearChat(userId: String, timboId: String?) {
        chatMessageDao.clearChat(userId, timboId)
    }
}
