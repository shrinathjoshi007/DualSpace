package com.dualspace.app.domain.usecase

import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.data.model.SupportLevel
import com.dualspace.app.domain.repository.IAppRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

class GetInstalledAppsUseCaseTest {

    private lateinit var appRepository: IAppRepository
    private lateinit var getInstalledAppsUseCase: GetInstalledAppsUseCase

    @Before
    fun setup() {
        appRepository = mock()
        getInstalledAppsUseCase = GetInstalledAppsUseCase(appRepository)
    }

    @Test
    fun `invoke should return list of installed apps`() = runTest {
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

        whenever(appRepository.getInstalledApps()).thenReturn(apps)

        // Act
        val result = getInstalledAppsUseCase()

        // Assert
        assertEquals(2, result.size)
        assertEquals(apps, result)
        verify(appRepository).getInstalledApps()
    }
}
