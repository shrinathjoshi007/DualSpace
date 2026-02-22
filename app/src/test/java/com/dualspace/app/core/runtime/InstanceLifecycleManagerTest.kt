package com.dualspace.app.core.runtime

import android.content.Context
import com.dualspace.app.core.clone.CloneEngine
import com.dualspace.app.core.util.PermissionHelper
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.repository.IInstanceRepository
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * TDD: Plan Phase 3.2 - delete only when STOPPED; "Close the app first to delete" when RUNNING.
 */
class InstanceLifecycleManagerTest {

    private lateinit var context: Context
    private lateinit var instanceRepository: IInstanceRepository
    private lateinit var cloneEngine: CloneEngine
    private lateinit var permissionHelper: PermissionHelper
    private lateinit var manager: InstanceLifecycleManager

    @Before
    fun setup() {
        context = mock()
        instanceRepository = mock()
        cloneEngine = mock()
        permissionHelper = mock()
        whenever(permissionHelper.hasNotificationPermission()).thenReturn(false)
        manager = InstanceLifecycleManager(
            context,
            instanceRepository,
            cloneEngine,
            permissionHelper
        )
    }

    @Test
    fun `deleteInstance when instance is RUNNING returns failure with message Close the app first to delete`() = runTest {
        val instanceId = "inst-1"
        val runningInstance = Instance(
            id = instanceId,
            packageName = "com.example.app",
            instanceName = "Work",
            runtimeState = RuntimeState.RUNNING,
            createdAt = 0L,
            lastOpenedAt = null,
            label = null
        )
        runBlocking { whenever(instanceRepository.getInstanceById(instanceId)).thenReturn(runningInstance) }

        val result = manager.deleteInstance(instanceId)

        assertTrue(result.isFailure)
        assertEquals("Close the app first to delete", result.exceptionOrNull()?.message)
        verify(cloneEngine, never()).destroyEnvironment(any())
        verify(instanceRepository, never()).deleteInstance(any())
    }

    @Test
    fun `deleteInstance when instance is STOPPED destroys environment and removes from repository`() = runTest {
        val instanceId = "inst-1"
        val stoppedInstance = Instance(
            id = instanceId,
            packageName = "com.example.app",
            instanceName = "Work",
            runtimeState = RuntimeState.STOPPED,
            createdAt = 0L,
            lastOpenedAt = null,
            label = null
        )
        runBlocking {
            whenever(instanceRepository.getInstanceById(instanceId)).thenReturn(stoppedInstance)
            whenever(cloneEngine.destroyEnvironment(instanceId)).thenReturn(Result.success(Unit))
        }

        val result = manager.deleteInstance(instanceId)

        assertTrue(result.isSuccess)
        verify(cloneEngine).destroyEnvironment(instanceId)
        verify(instanceRepository).deleteInstance(stoppedInstance)
    }

    @Test
    fun `openInstance when launch fails marks instance CORRUPTED and returns failure`() = runTest {
        val instanceId = "inst-1"
        val stoppedInstance = Instance(
            id = instanceId,
            packageName = "com.example.app",
            instanceName = "Work",
            runtimeState = RuntimeState.STOPPED,
            createdAt = 0L,
            lastOpenedAt = null,
            label = null
        )
        runBlocking {
            whenever(instanceRepository.getInstanceById(instanceId)).thenReturn(stoppedInstance)
            whenever(cloneEngine.launchInContainer(instanceId))
                .thenReturn(Result.failure(Exception("Could not open app")))
        }

        val result = manager.openInstance(instanceId)

        assertTrue(result.isFailure)
        assertEquals("Could not open app", result.exceptionOrNull()?.message)
        verify(cloneEngine).launchInContainer(instanceId)
        verify(instanceRepository).updateRuntimeState(instanceId, RuntimeState.CORRUPTED)
    }
}
