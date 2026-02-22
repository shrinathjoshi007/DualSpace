package com.dualspace.app.core.runtime

import android.content.Context
import android.content.Intent
import android.os.Build
import com.dualspace.app.core.clone.CloneEngine
import com.dualspace.app.core.util.Logger
import com.dualspace.app.core.util.PermissionHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.repository.IInstanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central place for instance create, open, stop, delete, reset corrupted.
 * Prevents double-launch; on process start sets all instances to STOPPED.
 */
@Singleton
class InstanceLifecycleManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val instanceRepository: IInstanceRepository,
    private val cloneEngine: CloneEngine,
    private val permissionHelper: PermissionHelper
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** Call on app process start to reconcile state: we do not have a separate process per instance. */
    fun onProcessStart() {
        scope.launch {
            try {
                val all = instanceRepository.getAllInstances().first()
                all.filter { it.runtimeState == RuntimeState.RUNNING }.forEach { instance ->
                    instanceRepository.updateRuntimeState(instance.id, RuntimeState.STOPPED)
                    Logger.d("InstanceLifecycleManager: Set instance ${instance.id} to STOPPED on process start")
                }
            } catch (e: Exception) {
                Logger.e(e, "InstanceLifecycleManager: Error reconciling state on process start")
            }
        }
    }

    /** Open instance: launch via CloneEngine (stub = system launch; Phase 2 = container). Start FGS, mark RUNNING. */
    suspend fun openInstance(instanceId: String): Result<Unit> {
        return try {
            val instance = instanceRepository.getInstanceById(instanceId)
                ?: return Result.failure(Exception("Instance not found"))
            if (instance.runtimeState == RuntimeState.RUNNING) {
                Logger.d("InstanceLifecycleManager: Instance $instanceId already RUNNING")
                return Result.success(Unit)
            }
            val launchResult = cloneEngine.launchInContainer(instanceId)
            if (launchResult.isFailure) {
                instanceRepository.updateRuntimeState(instanceId, RuntimeState.CORRUPTED)
                return Result.failure(launchResult.exceptionOrNull() ?: Exception("Could not open app in isolated mode"))
            }
            instanceRepository.updateLastOpenedAt(instanceId, System.currentTimeMillis())
            instanceRepository.updateRuntimeState(instanceId, RuntimeState.RUNNING)
            if (permissionHelper.hasNotificationPermission()) {
                try {
                    val serviceIntent = Intent(context, InstanceForegroundService::class.java).apply {
                        putExtra(InstanceForegroundService.EXTRA_INSTANCE_ID, instanceId)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent)
                    } else {
                        @Suppress("DEPRECATION")
                        context.startService(serviceIntent)
                    }
                } catch (e: Exception) {
                    Logger.w(e, "InstanceLifecycleManager: Could not start foreground service (e.g. notification permission denied), instance still RUNNING")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Logger.e(e, "InstanceLifecycleManager: Error opening instance $instanceId")
            Result.failure(e)
        }
    }

    /** Stop instance: stop foreground service for this instance, set STOPPED. */
    suspend fun stopInstance(instanceId: String): Result<Unit> {
        return try {
            context.stopService(Intent(context, InstanceForegroundService::class.java))
            instanceRepository.updateRuntimeState(instanceId, RuntimeState.STOPPED)
            Result.success(Unit)
        } catch (e: Exception) {
            Logger.e(e, "InstanceLifecycleManager: Error stopping instance $instanceId")
            Result.failure(e)
        }
    }

    /** Delete instance: only when STOPPED; destroy environment (wipe dir) and remove from DB. */
    suspend fun deleteInstance(instanceId: String): Result<Unit> {
        return try {
            val instance = instanceRepository.getInstanceById(instanceId)
                ?: return Result.failure(Exception("Instance not found"))
            if (instance.runtimeState == RuntimeState.RUNNING) {
                return Result.failure(Exception("Close the app first to delete"))
            }
            val destroyResult = cloneEngine.destroyEnvironment(instanceId)
            if (destroyResult.isFailure) {
                Logger.w("InstanceLifecycleManager: Failed to wipe storage for $instanceId, still removing from DB")
            }
            instanceRepository.deleteInstance(instance)
            Result.success(Unit)
        } catch (e: Exception) {
            Logger.e(e, "InstanceLifecycleManager: Error deleting instance $instanceId")
            Result.failure(e)
        }
    }

    /** Mark instance as CORRUPTED (e.g. after app update). */
    suspend fun markCorrupted(instanceId: String) {
        instanceRepository.updateRuntimeState(instanceId, RuntimeState.CORRUPTED)
    }
}
