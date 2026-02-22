package com.dualspace.app.domain.usecase

import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.repository.IInstanceRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class GetInstancesUseCaseTest {

    private lateinit var instanceRepository: IInstanceRepository
    private lateinit var getInstancesUseCase: GetInstancesUseCase

    @Before
    fun setup() {
        instanceRepository = mock()
        getInstancesUseCase = GetInstancesUseCase(instanceRepository)
    }

    @Test
    fun `invoke should return all instances`() = runTest {
        val instances = listOf(
            Instance(
                id = "1",
                packageName = "com.app1",
                instanceName = "Instance 1",
                runtimeState = RuntimeState.RUNNING,
                createdAt = System.currentTimeMillis(),
                lastOpenedAt = null,
                label = null
            ),
            Instance(
                id = "2",
                packageName = "com.app2",
                instanceName = "Instance 2",
                runtimeState = RuntimeState.STOPPED,
                createdAt = System.currentTimeMillis(),
                lastOpenedAt = null,
                label = null
            )
        )
        whenever(instanceRepository.getAllInstances()).thenReturn(flowOf(instances))
        val result = getInstancesUseCase().first()
        assertEquals(2, result.size)
        assertEquals(instances, result)
    }

    @Test
    fun `invoke with packageName should return filtered instances`() = runTest {
        val packageName = "com.app1"
        val instances = listOf(
            Instance(
                id = "1",
                packageName = packageName,
                instanceName = "Instance 1",
                runtimeState = RuntimeState.RUNNING,
                createdAt = System.currentTimeMillis(),
                lastOpenedAt = null,
                label = null
            )
        )
        whenever(instanceRepository.getInstancesByPackage(packageName))
            .thenReturn(flowOf(instances))
        val result = getInstancesUseCase(packageName).first()
        assertEquals(1, result.size)
        assertEquals(packageName, result.first().packageName)
    }
}
