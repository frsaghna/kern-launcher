package com.kern.launcher.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kern.launcher.data.room.dao.AppIndexDao
import com.kern.launcher.data.room.dao.AppUsageDao
import com.kern.launcher.data.room.dao.CommandHistoryDao
import com.kern.launcher.data.room.dao.HiddenAppDao
import com.kern.launcher.data.room.dao.LegacyNoteDao
import com.kern.launcher.data.room.entity.AppIndexEntity
import com.kern.launcher.data.room.entity.AppUsageEntity
import com.kern.launcher.data.room.entity.CommandHistoryEntity
import com.kern.launcher.data.room.entity.HiddenAppEntity
import com.kern.launcher.data.room.entity.LegacyNoteEntity

@Database(
    entities = [
        AppUsageEntity::class,
        CommandHistoryEntity::class,
        HiddenAppEntity::class,
        LegacyNoteEntity::class,
        AppIndexEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appUsageDao(): AppUsageDao
    abstract fun commandHistoryDao(): CommandHistoryDao
    abstract fun hiddenAppDao(): HiddenAppDao
    abstract fun legacyNoteDao(): LegacyNoteDao
    abstract fun appIndexDao(): AppIndexDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `content` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `reminderAt` INTEGER,
                        `isPinned` INTEGER NOT NULL DEFAULT 0,
                        `isCompleted` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `notes` ADD COLUMN `isStarred` INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * v5 slim-down. Notes are NOT dropped: they are copied into
         * `legacy_notes` so the user can export them from Settings.
         * The orphaned `aliases` table is dropped. `app_index` is created
         * for the persisted app index. Usage, history and hidden apps are
         * untouched.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `legacy_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `content` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `reminderAt` INTEGER,
                        `isPinned` INTEGER NOT NULL DEFAULT 0,
                        `isStarred` INTEGER NOT NULL DEFAULT 0,
                        `isCompleted` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `legacy_notes`
                        (`id`, `content`, `createdAt`, `reminderAt`, `isPinned`, `isStarred`, `isCompleted`)
                    SELECT `id`, `content`, `createdAt`, `reminderAt`, `isPinned`, `isStarred`, `isCompleted`
                    FROM `notes`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE IF EXISTS `notes`")
                db.execSQL("DROP TABLE IF EXISTS `aliases`")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `app_index` (
                        `packageName` TEXT NOT NULL,
                        `activityName` TEXT NOT NULL,
                        `label` TEXT NOT NULL,
                        `lowercaseLabel` TEXT NOT NULL,
                        `versionCode` INTEGER NOT NULL DEFAULT 0,
                        `lastUpdateTime` INTEGER NOT NULL DEFAULT 0,
                        `updatedAt` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`packageName`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kern_launcher.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
