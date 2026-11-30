package com.timbo.note.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.timbo.note.data.local.entity.ChecklistItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChecklistItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ChecklistItemEntity)

    @Update
    suspend fun updateItem(item: ChecklistItemEntity)

    @Query("DELETE FROM tbl_checklist_items WHERE id = :id")
    suspend fun deleteItem(id: String)

    @Query("DELETE FROM tbl_checklist_items WHERE blockId = :blockId")
    suspend fun deleteItemsForBlock(blockId: String)

    @Query("SELECT * FROM tbl_checklist_items WHERE blockId = :blockId ORDER BY position ASC")
    fun getItemsForBlock(blockId: String): Flow<List<ChecklistItemEntity>>

    @Query("UPDATE tbl_checklist_items SET isChecked = :isChecked WHERE id = :id")
    suspend fun toggleItem(id: String, isChecked: Boolean)
}
