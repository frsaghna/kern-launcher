package com.kern.launcher.data.repository

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.kern.launcher.data.room.dao.AppIndexDao
import com.kern.launcher.data.room.dao.AppUsageDao
import com.kern.launcher.data.room.entity.AppIndexEntity
import com.kern.launcher.data.room.entity.AppUsageEntity
import com.kern.launcher.model.AppInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * App index with reboot-fast startup (v5):
 *
 * 1. The persisted index (Room `app_index`) emits immediately, so search
 *    works the moment Kern opens after a reboot.
 * 2. A background scan diffs PackageManager against the index and only
 *    writes changes. Labels load during scan; icons never do.
 * 3. Icons load lazily per visible row, from a disk cache keyed by
 *    package + versionCode, falling back to PackageManager once.
 */
class AppRepository(
    private val context: Context,
    private val appUsageDao: AppUsageDao,
    private val appIndexDao: AppIndexDao
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshMutex = Mutex()
    private val iconMemoryCache = ConcurrentHashMap<String, ImageBitmap>()

    init {
        registerPackageReceiver()
        scope.launch { refreshIndex() }
    }

    fun getInstalledAppsFlow(): Flow<List<AppInfo>> {
        return appIndexDao.observeAll()
            .combine(appUsageDao.getAllAppUsages()) { indexed, usages ->
                val usageMap = usages.associateBy { it.packageName }
                indexed.map { entity ->
                    val usage = usageMap[entity.packageName]
                    AppInfo(
                        packageName = entity.packageName,
                        activityName = entity.activityName,
                        label = entity.label,
                        lowercaseLabel = entity.lowercaseLabel,
                        versionCode = entity.versionCode,
                        usageCount = usage?.usageCount ?: 0,
                        lastUsedTime = usage?.lastUsedTime ?: 0L
                    )
                }
            }
            .flowOn(Dispatchers.IO)
    }

    private fun registerPackageReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val changedPackage = intent?.data?.schemeSpecificPart
                if (changedPackage != null) {
                    iconMemoryCache.keys.removeAll { it.startsWith("$changedPackage@") }
                }
                scope.launch { refreshIndex() }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_FULLY_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        context.registerReceiver(receiver, filter)
    }

    /** Background diff scan. Never blocks the cached index from emitting. */
    suspend fun refreshIndex() = refreshMutex.withLock {
        withContext(Dispatchers.IO) {
            val scanned = scanLabels()
            val cached = appIndexDao.getAll().associateBy { it.packageName }
            val now = System.currentTimeMillis()

            val changed = scanned.mapNotNull { app ->
                val existing = cached[app.packageName]
                if (existing != null &&
                    existing.activityName == app.activityName &&
                    existing.label == app.label
                ) {
                    null // unchanged: keep cached version info, no write
                } else {
                    val (versionCode, lastUpdate) = packageVersion(app.packageName)
                    AppIndexEntity(
                        packageName = app.packageName,
                        activityName = app.activityName,
                        label = app.label,
                        lowercaseLabel = app.lowercaseLabel,
                        versionCode = versionCode,
                        lastUpdateTime = lastUpdate,
                        updatedAt = now
                    )
                }
            }
            if (changed.isNotEmpty()) appIndexDao.upsertAll(changed)

            val scannedPackages = scanned.mapTo(HashSet()) { it.packageName }
            val removed = cached.keys.filter { it !in scannedPackages }
            if (removed.isNotEmpty()) appIndexDao.deleteByPackages(removed)
        }
    }

    /**
     * Labels only. Dedupes by package before loading any label, and does
     * not use MATCH_ALL (which also returns disabled components).
     */
    private fun scanLabels(): List<AppInfo> {
        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val seen = HashSet<String>()
        return packageManager.queryIntentActivities(intent, 0).mapNotNull { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            if (packageName.isBlank() || !seen.add(packageName)) return@mapNotNull null
            val label = resolveInfo.loadLabel(packageManager).toString()
            AppInfo(
                packageName = packageName,
                activityName = resolveInfo.activityInfo.name,
                label = label,
                lowercaseLabel = label.lowercase()
            )
        }
    }

    private fun packageVersion(packageName: String): Pair<Long, Long> {
        return try {
            val info = context.packageManager.getPackageInfo(packageName, 0)
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            versionCode to info.lastUpdateTime
        } catch (e: Exception) {
            0L to 0L
        }
    }

    /**
     * Lazy icon for one visible row. Memory -> disk cache -> PackageManager.
     * Callers must not call this when app icons are turned off.
     */
    suspend fun loadIcon(packageName: String, versionCode: Long): ImageBitmap? =
        withContext(Dispatchers.IO) {
            val key = "$packageName@$versionCode"
            iconMemoryCache[key]?.let { return@withContext it }

            val cacheFile = File(File(context.cacheDir, "icons"), "${packageName}_$versionCode.png")
            if (cacheFile.exists()) {
                BitmapFactory.decodeFile(cacheFile.absolutePath)?.let { bitmap ->
                    val image = bitmap.asImageBitmap()
                    iconMemoryCache[key] = image
                    return@withContext image
                }
            }

            val bitmap = try {
                context.packageManager.getApplicationIcon(packageName).toBitmap(96)
            } catch (e: Exception) {
                null
            } ?: return@withContext null

            try {
                cacheFile.parentFile?.mkdirs()
                cacheFile.outputStream().use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            } catch (e: Exception) {
                // Disk cache is best-effort; the icon still shows.
            }
            val image = bitmap.asImageBitmap()
            iconMemoryCache[key] = image
            image
        }

    private fun Drawable.toBitmap(size: Int): Bitmap? {
        return try {
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            setBounds(0, 0, size, size)
            draw(canvas)
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    suspend fun incrementAppUsage(packageName: String, activityName: String) = withContext(Dispatchers.IO) {
        val existing = appUsageDao.getAppUsage(packageName)
        val updated = AppUsageEntity(
            packageName = packageName,
            activityName = activityName,
            usageCount = (existing?.usageCount ?: 0) + 1,
            lastUsedTime = System.currentTimeMillis()
        )
        appUsageDao.insertOrUpdate(updated)
    }
}
