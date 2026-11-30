package com.timbo.note.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.timbo.note.data.local.dao.*
import com.timbo.note.data.local.entity.*

@Database(
    entities = [
        FolderEntity::class,
        TimboEntity::class,
        ContentBlockEntity::class,
        ChecklistItemEntity::class,
        ChatMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TimboDatabase : RoomDatabase() {
    abstract fun folderDao(): FolderDao
    abstract fun timboDao(): TimboDao
    abstract fun contentBlockDao(): ContentBlockDao
    abstract fun checklistItemDao(): ChecklistItemDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        val MIGRATION_1_2 = androidx.room.migration.Migration(1, 2) { database ->
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS `tbl_checklist_items_new` (
                    `id` TEXT NOT NULL,
                    `blockId` TEXT NOT NULL,
                    `text` TEXT NOT NULL,
                    `isChecked` INTEGER NOT NULL DEFAULT 0,
                    `position` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`blockId`) REFERENCES `tbl_content_blocks`(`id`) ON DELETE CASCADE
                )
            """.trimIndent())
            database.execSQL("INSERT INTO `tbl_checklist_items_new` SELECT `id`, `blockId`, `text`, `isChecked`, `position` FROM `tbl_checklist_items`")
            database.execSQL("DROP TABLE `tbl_checklist_items`")
            database.execSQL("ALTER TABLE `tbl_checklist_items_new` RENAME TO `tbl_checklist_items`")
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_tbl_checklist_items_blockId` ON `tbl_checklist_items` (`blockId`)")
        }
    }
}
