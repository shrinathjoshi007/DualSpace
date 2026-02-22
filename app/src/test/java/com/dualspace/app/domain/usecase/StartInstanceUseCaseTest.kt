package com.dualspace.app.domain.usecase

import com.dualspace.app.core.runtime.InstanceLifecycleManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class StartInstanceUseCaseTest {

    private lateinit var instanceLifecycleManager: InstanceLifecycleManager
    private lateinit var startInstanceUseCase: StartInstanceUseCase

    @Before
    fun setup() {
        instanceLifecycleManager = mock()
        startInstanceUseCase = StartInstanceUseCase(instanceLifecycleManager)
    }

    @Test
    fun `invoke should start instance successfully`() = runTest {
        val instanceId = "instance-1"
        whenever(instanceLifecycleManager.openInstance(instanceId))
            .thenReturn(Result.success(Unit))
        val result = startInstanceUseCase(instanceId)
        assertTrue(result.isSuccess)
        verify(instanceLifecycleManager).openInstance(instanceId)
    }

    @Test
    fun `invoke should return failure when open fails`() = runTest {
        val instanceId = "instance-1"
        whenever(instanceLifecycleManager.openInstance(instanceId))
            .thenReturn(Result.failure(Exception("Failed to launch")))
        val result = startInstanceUseCase(instanceId)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Failed to launch") == true)
        verify(instanceLifecycleManager).openInstance(instanceId)
    }
}
