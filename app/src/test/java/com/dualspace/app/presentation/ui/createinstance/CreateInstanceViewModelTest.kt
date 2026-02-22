package com.dualspace.app.presentation.ui.createinstance

import androidx.lifecycle.SavedStateHandle
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.usecase.CreateInstanceUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class CreateInstanceViewModelTest {

    private lateinit var createInstanceUseCase: CreateInstanceUseCase
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: CreateInstanceViewModel

    @Before
    fun setup() {
        createInstanceUseCase = mock()
        savedStateHandle = SavedStateHandle()
        viewModel = CreateInstanceViewModel(createInstanceUseCase, savedStateHandle)
    }

    @Test
    fun `createInstance should emit Success state on success`() = runTest {
        val instance = Instance(
            id = "instance-1",
            packageName = "com.test.app",
            instanceName = "Test",
            runtimeState = RuntimeState.STOPPED,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        whenever(createInstanceUseCase(any(), any(), any(), any()))
            .thenReturn(Result.success(instance))
        viewModel.createInstance("com.test.app", "Test", true, true)
        kotlinx.coroutines.delay(100)
        val state = viewModel.uiState.value
        assertTrue(state is CreateInstanceUiState.Success)
        assertEquals("instance-1", (state as CreateInstanceUiState.Success).instanceId)
    }

    @Test
    fun `createInstance should emit Error state on failure`() = runTest {
        val error = Exception("Failed to create instance")
        whenever(createInstanceUseCase(any(), any(), any(), any()))
            .thenReturn(Result.failure(error))
        viewModel.createInstance("com.test.app", "Test", true, true)
        kotlinx.coroutines.delay(100)
        val state = viewModel.uiState.value
        assertTrue(state is CreateInstanceUiState.Error)
        assertEquals(error.message, (state as CreateInstanceUiState.Error).message)
    }
}
