package com.dualspace.app.presentation.ui.home

import com.dualspace.app.data.local.preferences.PreferencesManager
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.repository.IAppRepository
import com.dualspace.app.domain.repository.IInstanceRepository
import com.dualspace.app.domain.usecase.DeleteInstanceUseCase
import com.dualspace.app.domain.usecase.StartInstanceUseCase
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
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
class HomeViewModelTest {

    private lateinit var instanceRepository: IInstanceRepository
    private lateinit var appRepository: IAppRepository
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var startInstanceUseCase: StartInstanceUseCase
    private lateinit var deleteInstanceUseCase: DeleteInstanceUseCase
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        instanceRepository = mock()
        appRepository = mock()
        preferencesManager = mock()
        startInstanceUseCase = mock()
        deleteInstanceUseCase = mock()
        whenever(preferencesManager.hasBatteryOemWarningBeenShown()).thenReturn(true)
        viewModel = HomeViewModel(
            instanceRepository,
            appRepository,
            preferencesManager,
            startInstanceUseCase,
            deleteInstanceUseCase
        )
    }

    @Test
    fun `loadDashboard should emit Success state with correct data`() = runTest {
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
                packageName = "com.app1",
                instanceName = "Instance 2",
                runtimeState = RuntimeState.STOPPED,
                createdAt = System.currentTimeMillis(),
                lastOpenedAt = null,
                label = null
            ),
            Instance(
                id = "3",
                packageName = "com.app2",
                instanceName = "Instance 3",
                runtimeState = RuntimeState.RUNNING,
                createdAt = System.currentTimeMillis(),
                lastOpenedAt = null,
                label = null
            )
        )
        whenever(instanceRepository.getAllInstances()).thenReturn(flowOf(instances))
        whenever(appRepository.getAppInfo(any())).thenReturn(null)
        viewModel.handleEvent(HomeUiEvent.LoadDashboard)
        kotlinx.coroutines.delay(100)
        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Success)
        val successState = state as HomeUiState.Success
        assertEquals(2, successState.activeApps)
        assertEquals(3, successState.totalInstances)
        assertEquals(3, successState.cloneList.size)
    }

    @Test
    fun `handleEvent AddDualApp should emit NavigateToAddClone effect`() = runTest {
        whenever(instanceRepository.getAllInstances()).thenReturn(flowOf(emptyList()))
        val effects = mutableListOf<HomeUiEffect>()
        val collectJob = launch {
            viewModel.uiEffect.collect { effects.add(it) }
        }
        testScheduler.advanceUntilIdle()
        viewModel.handleEvent(HomeUiEvent.AddDualApp)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).runToEndOfTasks()
        testScheduler.advanceUntilIdle()
        collectJob.cancel()
        assertTrue("Expected at least one effect, got: $effects", effects.isNotEmpty())
        assertTrue(effects.first() is HomeUiEffect.NavigateToAddClone)
    }
}
