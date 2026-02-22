package com.dualspace.app.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.local.database.DualSpaceDatabase
import com.dualspace.app.data.local.database.entity.AppMetadataEntity
import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.data.model.SupportLevel
import com.dualspace.app.domain.repository.IAppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Collections
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: DualSpaceDatabase
) : IAppRepository {

    private val packageManager: PackageManager = context.packageManager
    private val cacheMaxSize = 100
    private val appInfoCache = Collections.synchronizedMap(mutableMapOf<String, AppInfo>())

    private val unsupportedApps = setOf(
        "com.android.settings",
        "com.google.android.gms",
        "com.android.systemui"
    )

    private val limitedSupportApps = setOf(
        "com.whatsapp",
        "com.instagram.android"
    )

    private fun AppMetadataEntity.toAppInfo(): AppInfo {
        return AppInfo(
            packageName = packageName,
            appName = appName,
            iconPath = iconPath,
            supportLevel = supportLevel,
            instanceCount = instanceCount
        )
    }

    private fun AppInfo.toEntity(): AppMetadataEntity {
        return AppMetadataEntity(
            packageName = packageName,
            appName = appName,
            iconPath = iconPath,
            supportLevel = supportLevel,
            instanceCount = instanceCount
        )
    }

    override suspend fun getInstalledApps(): List<AppInfo> {
        Logger.d("AppRepository: Getting installed apps (launcher-only)")
        return try {
            val launcherIntent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
            val resolveInfos = packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            val packageNames = resolveInfos.map { it.activityInfo.packageName }.distinct()
            val apps = packageNames
                .filter { !isSystemApp(it) }
                .mapNotNull { packageName ->
                    try {
                        val appInfo = packageManager.getApplicationInfo(packageName, 0)
                        val appName = appInfo.loadLabel(packageManager).toString()
                        val supportLevel = checkAppSupport(packageName)
                        AppInfo(
                            packageName = packageName,
                            appName = appName,
                            iconPath = null,
                            supportLevel = supportLevel,
                            instanceCount = 0
                        )
                    } catch (e: Exception) {
                        Logger.w(e, "AppRepository: Skipping package $packageName")
                        null
                    }
                }
            Logger.d("AppRepository: Found ${apps.size} launchable apps")
            apps
        } catch (e: Exception) {
            Logger.e(e, "AppRepository: Error getting installed apps")
            throw e
        }
    }

    override suspend fun getAppInfo(packageName: String): AppInfo? {
        Logger.d("AppRepository: Getting app info for $packageName")
        
        // Check cache first
        appInfoCache[packageName]?.let {
            Logger.d("AppRepository: Retrieved app info from cache for $packageName")
            return it
        }
        
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            val appName = appInfo.loadLabel(packageManager).toString()
            val metadata = database.appMetadataDao().getAppMetadata(packageName)
            val info = AppInfo(
                packageName = packageName,
                appName = appName,
                iconPath = metadata?.iconPath,
                supportLevel = checkAppSupport(packageName),
                instanceCount = metadata?.instanceCount ?: 0
            )
            
            synchronized(appInfoCache) {
                if (appInfoCache.size >= cacheMaxSize) {
                    val firstKey = appInfoCache.keys.firstOrNull()
                    firstKey?.let { appInfoCache.remove(it) }
                }
                appInfoCache[packageName] = info
            }
            
            Logger.d("AppRepository: Retrieved app info for $packageName: $appName")
            info
        } catch (e: Exception) {
            Logger.w(e, "AppRepository: Error getting app info for $packageName")
            null
        }
    }
    
    fun clearCache() {
        synchronized(appInfoCache) { appInfoCache.clear() }
        Logger.d("AppRepository: Cache cleared")
    }

    override suspend fun checkAppSupport(packageName: String): SupportLevel {
        return when {
            unsupportedApps.contains(packageName) -> SupportLevel.NOT_SUPPORTED
            limitedSupportApps.contains(packageName) -> SupportLevel.LIMITED
            else -> SupportLevel.SUPPORTED
        }
    }

    override suspend fun updateAppMetadata(appInfo: AppInfo) {
        database.appMetadataDao().insertAppMetadata(appInfo.toEntity())
    }

    override suspend fun getAppMetadata(packageName: String): AppInfo? {
        return database.appMetadataDao().getAppMetadata(packageName)?.toAppInfo()
    }

    override fun getAllAppMetadata(): Flow<List<AppInfo>> {
        return database.appMetadataDao().getAllAppMetadata().map { entities ->
            entities.map { it.toAppInfo() }
        }
    }

    private fun isSystemApp(packageName: String): Boolean {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0 ||
            (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
        } catch (e: Exception) {
            true
        }
    }
}
