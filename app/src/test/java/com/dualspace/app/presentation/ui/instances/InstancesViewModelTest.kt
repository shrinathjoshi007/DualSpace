package com.dualspace.app.presentation.ui.instances

import androidx.lifecycle.SavedStateHandle
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.usecase.DeleteInstanceUseCase
import com.dualspace.app.domain.usecase.GetInstancesUseCase
import com.dualspace.app.domain.usecase.StartInstanceUseCase
import com.dualspace.app.domain.usecase.StopInstanceUseCase
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class InstancesViewModelTest {

    private lateinit var getInstancesUseCase: GetInstancesUseCase
    private lateinit var startInstanceUseCase: StartInstanceUseCase
    private lateinit var stopInstanceUseCase: StopInstanceUseCase
    private lateinit var deleteInstanceUseCase: DeleteInstanceUseCase
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: InstancesViewModel

    @Before
    fun setup() {
        getInstancesUseCase = mock()
        startInstanceUseCase = mock()
        stopInstanceUseCase = mock()
        deleteInstanceUseCase = mock()
        savedStateHandle = SavedStateHandle()
        viewModel = InstancesViewModel(
            getInstancesUseCase,
            startInstanceUseCase,
            stopInstanceUseCase,
            deleteInstanceUseCase,
            savedStateHandle
        )
    }

    @Test
    fun `loadInstances should update instances state`() = runTest {
        val packageName = "com.test.app"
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
        whenever(getInstancesUseCase(packageName)).thenReturn(flowOf(instances))
        viewModel.loadInstances(packageName)
        kotlinx.coroutines.delay(100)
        val result = viewModel.instances.value
        assertEquals(1, result.size)
        assertEquals(instances, result)
    }

    @Test
    fun `startInstance should emit success result`() = runTest {
        val instanceId = "instance-1"
        whenever(startInstanceUseCase(instanceId)).thenReturn(Result.success(Unit))
        viewModel.startInstance(instanceId)
        kotlinx.coroutines.delay(100)
        val result = viewModel.operationResult.value
        assertNotNull(result)
        assertTrue(result is OperationResult.Success)
    }
}
