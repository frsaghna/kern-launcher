package com.kern.launcher.data.room

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kern.launcher.data.room.dao.AppIndexDao
import com.kern.launcher.data.room.dao.LegacyNoteDao
import com.kern.launcher.data.room.dao.AppUsageDao
import com.kern.launcher.data.room.dao.CommandHistoryDao
import com.kern.launcher.data.room.dao.HiddenAppDao
import com.kern.launcher.data.room.entity.AppIndexEntity
import com.kern.launcher.data.room.entity.LegacyNoteEntity
import com.kern.launcher.data.room.entity.AppUsageEntity
import com.kern.launcher.data.room.entity.CommandHistoryEntity
import com.kern.launcher.data.room.entity.HiddenAppEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class AppDatabaseDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var legacyNoteDao: LegacyNoteDao
    private lateinit var appIndexDao: AppIndexDao
    private lateinit var appUsageDao: AppUsageDao
    private lateinit var commandHistoryDao: CommandHistoryDao
    private lateinit var hiddenAppDao: HiddenAppDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        legacyNoteDao = db.legacyNoteDao()
        appIndexDao = db.appIndexDao()
        appUsageDao = db.appUsageDao()
        commandHistoryDao = db.commandHistoryDao()
        hiddenAppDao = db.hiddenAppDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testLegacyNoteDaoRoundTrip() = runBlocking {
        assertEquals(0, legacyNoteDao.observeCount().first())
        assertEquals(0, legacyNoteDao.getAll().size)
    }

    @Test
    fun testAppIndexDaoRoundTrip() = runBlocking {
        appIndexDao.upsertAll(
            listOf(
                AppIndexEntity(
                    packageName = "com.example.app",
                    activityName = "com.example.app.MainActivity",
                    label = "Example",
                    lowercaseLabel = "example",
                    versionCode = 42L,
                    lastUpdateTime = 1000L,
                    updatedAt = 2000L
                )
            )
        )
        val all = appIndexDao.getAll()
        assertEquals(1, all.size)
        assertEquals("example", all.first().lowercaseLabel)
        appIndexDao.deleteByPackages(listOf("com.example.app"))
        assertEquals(0, appIndexDao.getAll().size)
    }

    @Test
    fun testAppUsageDaoRoundTrip() = runBlocking {
        val usage = AppUsageEntity(
            packageName = "com.example.app",
            activityName = "com.example.app.MainActivity",
            usageCount = 5,
            lastUsedTime = 123456789L
        )
        appUsageDao.insertOrUpdate(usage)

        val retrieved = appUsageDao.getAppUsage("com.example.app")
        assertNotNull(retrieved)
        assertEquals(5, retrieved?.usageCount)
    }

    @Test
    fun testCommandHistoryDaoRoundTrip() = runBlocking {
        val item = CommandHistoryEntity(
            query = "wifi off",
            timestamp = 1000L,
            executionCount = 1
        )
        commandHistoryDao.insert(item)

        val retrieved = commandHistoryDao.findByQuery("wifi off")
        assertNotNull(retrieved)
        assertEquals(1000L, retrieved?.timestamp)

        commandHistoryDao.clearHistory()
        assertNull(commandHistoryDao.findByQuery("wifi off"))
    }

    @Test
    fun testHiddenAppDaoRoundTrip() = runBlocking {
        val hidden = HiddenAppEntity(packageName = "com.secret.app", appName = "Secret App")
        hiddenAppDao.hideApp(hidden)

        val retrieved = hiddenAppDao.getHiddenApp("com.secret.app")
        assertNotNull(retrieved)

        hiddenAppDao.unhideApp("com.secret.app")
        assertNull(hiddenAppDao.getHiddenApp("com.secret.app"))
    }
}
