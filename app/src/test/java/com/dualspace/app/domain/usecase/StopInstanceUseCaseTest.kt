package com.dualspace.app.domain.usecase

import com.dualspace.app.core.runtime.InstanceLifecycleManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class StopInstanceUseCaseTest {

    private lateinit var instanceLifecycleManager: InstanceLifecycleManager
    private lateinit var stopInstanceUseCase: StopInstanceUseCase

    @Before
    fun setup() {
        instanceLifecycleManager = mock()
        stopInstanceUseCase = StopInstanceUseCase(instanceLifecycleManager)
    }

    @Test
    fun `invoke should stop instance successfully`() = runTest {
        val instanceId = "instance-1"
        whenever(instanceLifecycleManager.stopInstance(instanceId))
            .thenReturn(Result.success(Unit))
        val result = stopInstanceUseCase(instanceId)
        assertTrue(result.isSuccess)
        verify(instanceLifecycleManager).stopInstance(instanceId)
    }

    @Test
    fun `invoke should return failure when stop fails`() = runTest {
        val instanceId = "instance-1"
        whenever(instanceLifecycleManager.stopInstance(instanceId))
            .thenReturn(Result.failure(Exception("Failed to stop")))
        val result = stopInstanceUseCase(instanceId)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Failed to stop") == true)
        verify(instanceLifecycleManager).stopInstance(instanceId)
    }
}
