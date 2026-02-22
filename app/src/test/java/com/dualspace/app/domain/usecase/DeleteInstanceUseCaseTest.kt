package com.dualspace.app.domain.usecase

import com.dualspace.app.core.runtime.InstanceLifecycleManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DeleteInstanceUseCaseTest {

    private lateinit var instanceLifecycleManager: InstanceLifecycleManager
    private lateinit var deleteInstanceUseCase: DeleteInstanceUseCase

    @Before
    fun setup() {
        instanceLifecycleManager = mock()
        deleteInstanceUseCase = DeleteInstanceUseCase(instanceLifecycleManager)
    }

    @Test
    fun `invoke should delete instance successfully`() = runTest {
        val instanceId = "instance-1"
        whenever(instanceLifecycleManager.deleteInstance(instanceId))
            .thenReturn(Result.success(Unit))
        val result = deleteInstanceUseCase(instanceId)
        assertTrue(result.isSuccess)
        verify(instanceLifecycleManager).deleteInstance(instanceId)
    }

    @Test
    fun `invoke should return failure when delete fails`() = runTest {
        val instanceId = "non-existent"
        whenever(instanceLifecycleManager.deleteInstance(instanceId))
            .thenReturn(Result.failure(Exception("Instance not found")))
        val result = deleteInstanceUseCase(instanceId)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("not found") == true)
        verify(instanceLifecycleManager).deleteInstance(instanceId)
    }

    @Test
    fun `invoke returns failure with message Close the app first to delete when instance is running`() = runTest {
        val instanceId = "instance-1"
        whenever(instanceLifecycleManager.deleteInstance(instanceId))
            .thenReturn(Result.failure(Exception("Close the app first to delete")))
        val result = deleteInstanceUseCase(instanceId)
        assertTrue(result.isFailure)
        assertEquals("Close the app first to delete", result.exceptionOrNull()?.message)
        verify(instanceLifecycleManager).deleteInstance(instanceId)
    }
}
