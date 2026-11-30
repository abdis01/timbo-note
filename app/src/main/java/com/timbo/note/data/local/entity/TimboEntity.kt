package com.timbo.note.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tbl_timbos")
data class TimboEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val folderId: String,
    val userId: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val alarmTime: Long? = null,
    val alarmRepeat: String? = null, // "none" / "daily" / "weekly"
    val alarmSound: String = "timbo_bell",
    val isPinned: Boolean = false,
    val isWidget: Boolean = false,
    val widgetId: Int? = null
)
