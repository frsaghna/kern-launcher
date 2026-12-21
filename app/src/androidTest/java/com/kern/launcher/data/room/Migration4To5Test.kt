package com.kern.launcher.data.room

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class Migration4To5Test {

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migrate4To5PreservesNotesAndUserData() {
        helper.createDatabase(TEST_DB, 4).apply {
            execSQL(
                "INSERT INTO notes (id, content, createdAt, reminderAt, isPinned, isCompleted, isStarred) " +
                    "VALUES (1, 'buy coffee', 1000, NULL, 1, 0, 1)"
            )
            execSQL(
                "INSERT INTO notes (id, content, createdAt, reminderAt, isPinned, isCompleted, isStarred) " +
                    "VALUES (2, 'call mom', 2000, 3000, 0, 1, 0)"
            )
            execSQL("INSERT INTO aliases (alias, targetCommandOrPackage) VALUES ('yt', 'com.google.android.youtube')")
            execSQL(
                "INSERT INTO app_usage (packageName, activityName, usageCount, lastUsedTime) " +
                    "VALUES ('com.example.app', 'com.example.app.Main', 7, 4000)"
            )
            execSQL(
                "INSERT INTO command_history (id, query, timestamp, executionCount) " +
                    "VALUES (1, 'whatsapp', 5000, 3)"
            )
            execSQL(
                "INSERT INTO hidden_apps (packageName, appName, hiddenAt) " +
                    "VALUES ('com.secret.app', 'Secret', 6000)"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 5, true, AppDatabase.MIGRATION_4_5)

        // Notes preserved in legacy_notes, content and flags intact.
        db.query("SELECT content, isPinned, isStarred FROM legacy_notes ORDER BY id").use { cursor ->
            assertEquals(2, cursor.count)
            assertTrue(cursor.moveToFirst())
            assertEquals("buy coffee", cursor.getString(0))
            assertEquals(1, cursor.getInt(1))
            assertEquals(1, cursor.getInt(2))
            assertTrue(cursor.moveToNext())
            assertEquals("call mom", cursor.getString(0))
        }

        // Aliases and notes tables gone, app_index created empty.
        db.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name IN ('notes','aliases','legacy_notes','app_index')"
        ).use { cursor ->
            val tables = mutableSetOf<String>()
            while (cursor.moveToNext()) tables.add(cursor.getString(0))
            assertEquals(setOf("legacy_notes", "app_index"), tables)
        }
        db.query("SELECT COUNT(*) FROM app_index").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
        }

        // Usage, history and hidden apps survive.
        db.query("SELECT usageCount FROM app_usage WHERE packageName='com.example.app'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(7, cursor.getInt(0))
        }
        db.query("SELECT query FROM command_history WHERE id=1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("whatsapp", cursor.getString(0))
        }
        db.query("SELECT appName FROM hidden_apps WHERE packageName='com.secret.app'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Secret", cursor.getString(0))
        }
        db.close()
    }

    companion object {
        private const val TEST_DB = "migration-test"
    }
}
