package com.dualspace.app.core.util

import android.content.Context
import com.dualspace.app.core.clone.InstanceStorageLayout
import java.io.File

/**
 * Manages per-instance (clone) storage using InstanceStorageLayout.
 * Creates full layout (files, shared_prefs, databases, cache) for container binding in Phase 2.
 */
object InstanceStorageHelper {

    /**
     * Creates the full instance layout and returns the root dir.
     * @return The root directory, or null if creation failed.
     */
    fun getOrCreateInstanceDir(context: Context, packageName: String, instanceId: String): File? {
        return try {
            val subdirs = InstanceStorageLayout.getRequiredSubdirs(context, packageName, instanceId)
            val root = subdirs.first().parentFile ?: return null
            if (!root.exists() && !root.mkdirs()) return null
            for (dir in subdirs) {
                if (!dir.exists() && !dir.mkdirs()) {
                    Logger.e("InstanceStorageHelper: Failed to create ${dir.name}")
                    return null
                }
            }
            root
        } catch (e: Exception) {
            Logger.e(e, "InstanceStorageHelper: Failed to get or create instance dir for $packageName/$instanceId")
            null
        }
    }

    /**
     * Returns the instance root directory without creating it.
     */
    fun getInstanceDir(context: Context, packageName: String, instanceId: String): File {
        return InstanceStorageLayout.getInstanceRoot(context, packageName, instanceId)
    }

    /**
     * Deletes the instance directory and its contents. Best-effort; logs and returns false on failure.
     */
    fun deleteInstanceDir(context: Context, packageName: String, instanceId: String): Boolean {
        return try {
            val dir = getInstanceDir(context, packageName, instanceId)
            if (!dir.exists()) return true
            deleteRecursively(dir)
        } catch (e: Exception) {
            Logger.e(e, "InstanceStorageHelper: Failed to delete instance dir for $packageName/$instanceId")
            false
        }
    }

    private fun deleteRecursively(file: File): Boolean {
        if (file.isDirectory) {
            file.listFiles()?.forEach { deleteRecursively(it) }
        }
        return file.delete()
    }
}
