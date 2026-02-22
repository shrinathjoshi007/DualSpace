package com.dualspace.app.domain.usecase

import com.dualspace.app.core.clone.CloneabilityChecker
import com.dualspace.app.core.clone.CloneEngine
import com.dualspace.app.core.clone.InstanceLimitPolicy
import com.dualspace.app.core.util.AppCloner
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
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class CreateInstanceUseCaseTest {

    private lateinit var appCloner: AppCloner
    private lateinit var instanceRepository: IInstanceRepository
    private lateinit var cloneabilityChecker: CloneabilityChecker
    private lateinit var instanceLimitPolicy: InstanceLimitPolicy
    private lateinit var cloneEngine: CloneEngine
    private lateinit var createInstanceUseCase: CreateInstanceUseCase

    @Before
    fun setup() {
        appCloner = mock()
        instanceRepository = mock()
        cloneabilityChecker = mock()
        instanceLimitPolicy = mock()
        cloneEngine = mock()
        whenever(cloneabilityChecker.canClone(any())).thenReturn(true)
        runBlocking {
            whenever(instanceLimitPolicy.canCreateClone(any())).thenReturn(true)
        }
        createInstanceUseCase = CreateInstanceUseCase(
            appCloner,
            instanceRepository,
            cloneabilityChecker,
            instanceLimitPolicy,
            cloneEngine
        )
    }

    @Test
    fun `invoke should create instance successfully`() = runTest {
        val packageName = "com.example.app"
        val instanceName = "Work"
        val allowNotifications = true
        val keepInBackground = true
        val expectedInstance = Instance(
            id = "instance-1",
            packageName = packageName,
            instanceName = instanceName,
            runtimeState = RuntimeState.STOPPED,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        whenever(appCloner.cloneApp(packageName, instanceName, allowNotifications, keepInBackground))
            .thenReturn(Result.success(expectedInstance))
        val result = createInstanceUseCase(packageName, instanceName, allowNotifications, keepInBackground)
        assertTrue(result.isSuccess)
        assertEquals(expectedInstance, result.getOrNull())
        verify(instanceRepository).insertInstance(expectedInstance)
    }

    @Test
    fun `invoke should return failure when cloning fails`() = runTest {
        val packageName = "com.example.app"
        val instanceName = "Work"
        val error = Exception("Failed to create work profile")
        whenever(appCloner.cloneApp(any(), any(), any(), any()))
            .thenReturn(Result.failure(error))
        val result = createInstanceUseCase(packageName, instanceName, true, true)
        assertTrue(result.isFailure)
        assertEquals(error.message, result.exceptionOrNull()?.message)
        verify(instanceRepository, never()).insertInstance(any())
    }

    @Test
    fun `invoke returns failure when app cannot be cloned for security reasons`() = runTest {
        val packageName = "com.secure.app"
        whenever(cloneabilityChecker.canClone(packageName)).thenReturn(false)
        val result = createInstanceUseCase(packageName, "Work", true, true)
        assertTrue(result.isFailure)
        assertEquals("This app cannot be cloned for security reasons", result.exceptionOrNull()?.message)
        verify(appCloner, never()).cloneApp(any(), any(), any(), any())
        verify(instanceRepository, never()).insertInstance(any())
    }

    @Test
    fun `invoke returns failure when clone limit reached`() = runTest {
        val packageName = "com.example.app"
        whenever(cloneabilityChecker.canClone(packageName)).thenReturn(true)
        runBlocking { whenever(instanceLimitPolicy.canCreateClone(packageName)).thenReturn(false) }
        val result = createInstanceUseCase(packageName, "Work", true, true)
        assertTrue(result.isFailure)
        assertEquals("Clone limit reached. Upgrade for more clones.", result.exceptionOrNull()?.message)
        verify(appCloner, never()).cloneApp(any(), any(), any(), any())
        verify(instanceRepository, never()).insertInstance(any())
    }
}
