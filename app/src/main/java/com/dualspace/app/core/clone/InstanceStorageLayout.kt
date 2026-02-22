package com.dualspace.app.core.clone

import android.content.Context
import java.io.File

/**
 * Canonical layout for per-instance (clone) storage.
 * Used by InstanceStorageHelper and Phase 2 container for path redirection.
 * Layout: virtual/{packageName}/{instanceId}/{files|shared_prefs|databases|cache}
 */
object InstanceStorageLayout {

    private const val VIRTUAL_ROOT = "virtual"
    const val SUBDIR_FILES = "files"
    const val SUBDIR_SHARED_PREFS = "shared_prefs"
    const val SUBDIR_DATABASES = "databases"
    const val SUBDIR_CACHE = "cache"

    fun getInstanceRoot(context: Context, packageName: String, instanceId: String): File {
        return context.filesDir.resolve(VIRTUAL_ROOT).resolve(packageName).resolve(instanceId)
    }

    fun getFilesDir(context: Context, packageName: String, instanceId: String): File {
        return getInstanceRoot(context, packageName, instanceId).resolve(SUBDIR_FILES)
    }

    fun getSharedPrefsDir(context: Context, packageName: String, instanceId: String): File {
        return getInstanceRoot(context, packageName, instanceId).resolve(SUBDIR_SHARED_PREFS)
    }

    fun getDatabasesDir(context: Context, packageName: String, instanceId: String): File {
        return getInstanceRoot(context, packageName, instanceId).resolve(SUBDIR_DATABASES)
    }

    fun getCacheDir(context: Context, packageName: String, instanceId: String): File {
        return getInstanceRoot(context, packageName, instanceId).resolve(SUBDIR_CACHE)
    }

    /**
     * All subdirs that must exist for a valid instance layout (for container binding).
     */
    fun getRequiredSubdirs(context: Context, packageName: String, instanceId: String): List<File> {
        val root = getInstanceRoot(context, packageName, instanceId)
        return listOf(
            root.resolve(SUBDIR_FILES),
            root.resolve(SUBDIR_SHARED_PREFS),
            root.resolve(SUBDIR_DATABASES),
            root.resolve(SUBDIR_CACHE)
        )
    }
}
