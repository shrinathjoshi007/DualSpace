package com.dualspace.app.core.util

import android.content.Context
import android.content.Intent
import com.dualspace.app.core.constant.Constants
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Create instance only (no work profile, no install). Allocates instanceId, creates per-instance
 * storage dir, returns Instance with runtimeState = STOPPED. Launch/stop/delete are best-effort;
 * full lifecycle is handled in InstanceLifecycleManager (Phase 3).
 */
@Singleton
class AppCloner @Inject constructor(
    @ApplicationContext private val context: Context
) {

    @Suppress("UNUSED_PARAMETER")
    suspend fun cloneApp(
        packageName: String,
        instanceName: String,
        allowNotifications: Boolean,
        keepInBackground: Boolean
    ): Result<Instance> {
        Logger.d("AppCloner: Creating instance for $packageName with name $instanceName")
        return try {
            val usableSpace = context.filesDir.usableSpace
            if (usableSpace < Constants.MIN_FREE_SPACE_FOR_INSTANCE_BYTES) {
                Logger.e("AppCloner: Not enough space: $usableSpace bytes")
                return Result.failure(Exception("Not enough space"))
            }
            val instanceId = UUID.randomUUID().toString()
            val dir = InstanceStorageHelper.getOrCreateInstanceDir(context, packageName, instanceId)
            if (dir == null) {
                Logger.e("AppCloner: Failed to create instance dir (e.g. not enough space)")
                return Result.failure(Exception("Not enough space"))
            }
            val instance = Instance(
                id = instanceId,
                packageName = packageName,
                instanceName = instanceName,
                runtimeState = RuntimeState.STOPPED,
                createdAt = System.currentTimeMillis(),
                lastOpenedAt = null
            )
            Logger.d("AppCloner: Instance created successfully with ID ${instance.id}")
            Result.success(instance)
        } catch (e: Exception) {
            Logger.e(e, "AppCloner: Exception creating instance for $packageName")
            Result.failure(e)
        }
    }

    fun launchInstance(instance: Instance): Boolean {
        Logger.d("AppCloner: Launching instance ${instance.id} (${instance.packageName})")
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(instance.packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                Logger.w("AppCloner: No launch intent for ${instance.packageName}")
                false
            }
        } catch (e: Exception) {
            Logger.e(e, "AppCloner: Exception launching instance ${instance.id}")
            false
        }
    }

    fun stopInstance(instance: Instance): Boolean {
        Logger.d("AppCloner: Stopping instance ${instance.id} (no-op for standard launch)")
        return true
    }

    fun deleteInstance(instance: Instance): Boolean {
        Logger.d("AppCloner: Deleting instance ${instance.id} (wiping storage)")
        return InstanceStorageHelper.deleteInstanceDir(context, instance.packageName, instance.id)
    }
}
