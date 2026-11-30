package com.timbo.note.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.timbo.note.data.local.entity.ContentBlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentBlockDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlock(block: ContentBlockEntity)

    @Update
    suspend fun updateBlock(block: ContentBlockEntity)

    @Query("DELETE FROM tbl_content_blocks WHERE id = :id")
    suspend fun deleteBlock(id: String)

    @Query("SELECT * FROM tbl_content_blocks WHERE timboId = :timboId ORDER BY position ASC")
    fun getBlocksForTimbo(timboId: String): Flow<List<ContentBlockEntity>>

    @Query("DELETE FROM tbl_content_blocks WHERE timboId = :timboId")
    suspend fun deleteAllBlocksForTimbo(timboId: String)
}
