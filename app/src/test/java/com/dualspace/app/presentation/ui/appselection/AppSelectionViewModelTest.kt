package com.dualspace.app.presentation.ui.appselection

import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.data.model.SupportLevel
import com.dualspace.app.domain.usecase.GetInstalledAppsUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AppSelectionViewModelTest {

    private lateinit var getInstalledAppsUseCase: GetInstalledAppsUseCase
    private lateinit var viewModel: AppSelectionViewModel

    @Before
    fun setup() {
        getInstalledAppsUseCase = mock()
        viewModel = AppSelectionViewModel(getInstalledAppsUseCase)
    }

    @Test
    fun `loadApps should update apps state`() = runTest {
        // Arrange
        val apps = listOf(
            AppInfo(
                packageName = "com.app1",
                appName = "App 1",
                iconPath = null,
                supportLevel = SupportLevel.SUPPORTED,
                instanceCount = 0
            ),
            AppInfo(
                packageName = "com.app2",
                appName = "App 2",
                iconPath = null,
                supportLevel = SupportLevel.LIMITED,
                instanceCount = 0
            )
        )

        whenever(getInstalledAppsUseCase()).thenReturn(apps)

        // Act
        viewModel.loadApps()
        
        kotlinx.coroutines.delay(100)
        
        val result = viewModel.apps.value

        // Assert
        assertEquals(2, result.size)
        assertEquals(apps, result)
    }

    @Test
    fun `loadApps should handle errors`() = runTest {
        // Arrange
        val error = Exception("Failed to load apps")
        whenever(getInstalledAppsUseCase()).thenAnswer { throw error }

        // Act
        viewModel.loadApps()
        
        kotlinx.coroutines.delay(300)
        
        val errorState = viewModel.error.value

        // Assert
        assertNotNull(errorState)
        assertTrue(errorState?.contains("Failed") == true)
    }
}
