package com.timbo.note.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.timbo.note.data.local.entity.TimboEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimboDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimbo(timbo: TimboEntity)

    @Update
    suspend fun updateTimbo(timbo: TimboEntity)

    @Query("DELETE FROM tbl_timbos WHERE id = :id")
    suspend fun deleteTimbo(id: String)

    @Query("SELECT * FROM tbl_timbos WHERE folderId = :folderId ORDER BY createdAt DESC")
    fun getTimbosForFolder(folderId: String): Flow<List<TimboEntity>>

    @Query("SELECT * FROM tbl_timbos WHERE id = :id LIMIT 1")
    fun getTimboById(id: String): Flow<TimboEntity?>

    @Query("SELECT * FROM tbl_timbos WHERE userId = :userId AND isPinned = 1 ORDER BY updatedAt DESC")
    fun getPinnedTimbos(userId: String): Flow<List<TimboEntity>>

    @Query("SELECT * FROM tbl_timbos WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getAllTimbos(userId: String): Flow<List<TimboEntity>>

    @Query("SELECT * FROM tbl_timbos WHERE userId = :userId AND (title LIKE '%' || :query || '%' OR id IN (SELECT timboId FROM tbl_content_blocks WHERE content LIKE '%' || :query || '%') OR id IN (SELECT timboId FROM tbl_content_blocks WHERE id IN (SELECT blockId FROM tbl_checklist_items WHERE text LIKE '%' || :query || '%'))) ORDER BY updatedAt DESC")
    fun searchTimbos(userId: String, query: String): Flow<List<TimboEntity>>
}
