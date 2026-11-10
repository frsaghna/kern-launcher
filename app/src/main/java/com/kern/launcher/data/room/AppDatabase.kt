package com.kern.launcher.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kern.launcher.data.room.dao.AliasDao
import com.kern.launcher.data.room.dao.AppUsageDao
import com.kern.launcher.data.room.dao.CommandHistoryDao
import com.kern.launcher.data.room.dao.HiddenAppDao
import com.kern.launcher.data.room.dao.NoteDao
import com.kern.launcher.data.room.entity.AliasEntity
import com.kern.launcher.data.room.entity.AppUsageEntity
import com.kern.launcher.data.room.entity.CommandHistoryEntity
import com.kern.launcher.data.room.entity.HiddenAppEntity
import com.kern.launcher.data.room.entity.NoteEntity

@Database(
    entities = [
        AppUsageEntity::class,
        CommandHistoryEntity::class,
        AliasEntity::class,
        HiddenAppEntity::class,
        NoteEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appUsageDao(): AppUsageDao
    abstract fun commandHistoryDao(): CommandHistoryDao
    abstract fun aliasDao(): AliasDao
    abstract fun hiddenAppDao(): HiddenAppDao
    abstract fun noteDao(): NoteDao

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

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kern_launcher.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
