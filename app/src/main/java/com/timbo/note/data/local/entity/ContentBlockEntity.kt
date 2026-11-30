package com.timbo.note.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tbl_content_blocks")
data class ContentBlockEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val timboId: String,
    val type: String, // "text" / "image" / "checklist" / "voice" / "sketch" / "camera"
    val content: String,
    val position: Int,
    val createdAt: Long = System.currentTimeMillis()
)
