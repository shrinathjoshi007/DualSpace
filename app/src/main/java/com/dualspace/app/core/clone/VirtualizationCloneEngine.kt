package com.dualspace.app.core.clone

import android.content.Context
import com.dualspace.app.core.util.AppCloner
import com.dualspace.app.core.util.InstanceStorageHelper
import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.model.Instance
import com.dualspace.app.domain.repository.IInstanceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Phase 2: Virtualization clone engine. Ensures instance storage layout exists per
 * [InstanceStorageLayout]; destroy deletes instance dir.
 *
 * Path redirection / container launch is deferred: we cannot redirect another app's process
 * storage from outside without a full VA or multi-process loader. So launch uses system
 * launch (same as LegacyCloneEngine) for now. On any launch failure we return a clear
 * Result.failure and callers mark the instance as CORRUPTED so UI can show "Open original app".
 * Full in-process/container launch with path redirection is TBD.
 */
@Singleton
class VirtualizationCloneEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appCloner: AppCloner,
    private val instanceRepository: IInstanceRepository,
    private val cloneabilityChecker: CloneabilityChecker
) : CloneEngine {

    override suspend fun createEnvironment(instance: Instance): Result<Unit> {
        return try {
            val dir = InstanceStorageHelper.getOrCreateInstanceDir(
                context,
                instance.packageName,
                instance.id
            )
            if (dir == null) {
                Result.failure(Exception("Failed to create clone storage"))
            } else {
                Logger.d("VirtualizationCloneEngine: Environment ready for ${instance.id}")
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Logger.e(e, "VirtualizationCloneEngine: createEnvironment failed for ${instance.id}")
            Result.failure(e)
        }
    }

    /**
     * Launches the target app. Path redirection is deferred: we use system launch (same process
     * as the original app), so storage is not yet isolated per instance. Re-checks cloneability
     * (e.g. REQUIRE_SECURE_ENV) before launch. On failure returns Result.failure with a clear
     * message; callers should mark instance as CORRUPTED and optionally show "Open original app".
     */
    override suspend fun launchInContainer(instanceId: String): Result<Unit> {
        return try {
            val instance = getInstance(instanceId)
                ?: return Result.failure(Exception("Instance not found"))
            if (!cloneabilityChecker.canClone(instance.packageName)) {
                Logger.w("VirtualizationCloneEngine: App ${instance.packageName} no longer clonable (e.g. REQUIRE_SECURE_ENV)")
                return Result.failure(Exception("App no longer available or cannot be opened in isolated mode"))
            }
            val launched = appCloner.launchInstance(instance)
            if (launched) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Could not open app"))
            }
        } catch (e: Exception) {
            Logger.e(e, "VirtualizationCloneEngine: launchInContainer failed for $instanceId")
            Result.failure(Exception("Could not open app in isolated mode", e))
        }
    }

    override suspend fun destroyEnvironment(instanceId: String): Result<Unit> {
        return try {
            val instance = getInstance(instanceId) ?: return Result.failure(Exception("Instance not found"))
            val deleted = InstanceStorageHelper.deleteInstanceDir(context, instance.packageName, instance.id)
            if (deleted) Result.success(Unit) else Result.failure(Exception("Failed to delete clone storage"))
        } catch (e: Exception) {
            Logger.e(e, "VirtualizationCloneEngine: destroyEnvironment failed for $instanceId")
            Result.failure(e)
        }
    }

    private suspend fun getInstance(instanceId: String): Instance? {
        return instanceRepository.getInstanceById(instanceId)
    }
}
