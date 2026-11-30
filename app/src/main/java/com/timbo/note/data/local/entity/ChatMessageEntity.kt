package com.timbo.note.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tbl_chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val timboId: String? = null, // null = global chat
    val role: String, // "user" / "assistant"
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)
