package com.timbo.note.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.timbo.note.data.local.entity.FolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: FolderEntity)

    @Query("SELECT * FROM tbl_folders WHERE date = :date LIMIT 1")
    fun getFolderByDate(date: String): Flow<FolderEntity?>

    @Query("SELECT * FROM tbl_folders WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllFolders(userId: String): Flow<List<FolderEntity>>

    @Query("SELECT * FROM tbl_folders WHERE id = :id LIMIT 1")
    fun getFolderById(id: String): Flow<FolderEntity?>

    @Query("DELETE FROM tbl_folders WHERE id = :id")
    suspend fun deleteFolderById(id: String)
}
