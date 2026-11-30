package com.timbo.note.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tbl_folders")
data class FolderEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val date: String, // "yyyy-MM-dd" format
    val dayLabel: String, // "Saturday, June 14" format
    val createdAt: Long = System.currentTimeMillis()
)
