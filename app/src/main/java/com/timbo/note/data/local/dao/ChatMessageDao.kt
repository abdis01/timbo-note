package com.timbo.note.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.timbo.note.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("SELECT * FROM tbl_chat_messages WHERE userId = :userId AND timboId IS NULL ORDER BY createdAt ASC")
    fun getGlobalChat(userId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM tbl_chat_messages WHERE timboId = :timboId ORDER BY createdAt ASC")
    fun getTimboChat(timboId: String): Flow<List<ChatMessageEntity>>

    @Query("DELETE FROM tbl_chat_messages WHERE userId = :userId AND (timboId = :timboId OR (:timboId IS NULL AND timboId IS NULL))")
    suspend fun clearChat(userId: String, timboId: String?)
}
