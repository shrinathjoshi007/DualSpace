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
 * Stub implementation: uses AppCloner for launch (same app, no container).
 * createEnvironment ensures storage layout exists; destroyEnvironment wipes dir.
 * Phase 2: replace with VirtualizationCloneEngine that launches in container.
 */
@Singleton
class LegacyCloneEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appCloner: AppCloner,
    private val instanceRepository: IInstanceRepository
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
                Logger.d("LegacyCloneEngine: Environment ready for ${instance.id}")
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Logger.e(e, "LegacyCloneEngine: createEnvironment failed for ${instance.id}")
            Result.failure(e)
        }
    }

    override suspend fun launchInContainer(instanceId: String): Result<Unit> {
        return try {
            val instance = getInstance(instanceId) ?: return Result.failure(Exception("Instance not found"))
            val launched = appCloner.launchInstance(instance)
            if (launched) Result.success(Unit) else Result.failure(Exception("App not available"))
        } catch (e: Exception) {
            Logger.e(e, "LegacyCloneEngine: launchInContainer failed for $instanceId")
            Result.failure(e)
        }
    }

    override suspend fun destroyEnvironment(instanceId: String): Result<Unit> {
        return try {
            val instance = getInstance(instanceId) ?: return Result.failure(Exception("Instance not found"))
            val deleted = InstanceStorageHelper.deleteInstanceDir(context, instance.packageName, instance.id)
            if (deleted) Result.success(Unit) else Result.failure(Exception("Failed to delete clone storage"))
        } catch (e: Exception) {
            Logger.e(e, "LegacyCloneEngine: destroyEnvironment failed for $instanceId")
            Result.failure(e)
        }
    }

    private suspend fun getInstance(instanceId: String): Instance? {
        return instanceRepository.getInstanceById(instanceId)
    }
}
