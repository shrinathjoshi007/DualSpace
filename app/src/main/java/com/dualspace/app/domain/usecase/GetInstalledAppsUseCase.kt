package com.dualspace.app.domain.usecase

import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.domain.repository.IAppRepository
import javax.inject.Inject

class GetInstalledAppsUseCase @Inject constructor(
    private val appRepository: IAppRepository
) {
    suspend operator fun invoke(): List<AppInfo> {
        Logger.d("GetInstalledAppsUseCase: Getting installed apps")
        return try {
            val apps = appRepository.getInstalledApps()
            Logger.d("GetInstalledAppsUseCase: Found ${apps.size} installed apps")
            apps
        } catch (e: Exception) {
            Logger.e(e, "GetInstalledAppsUseCase: Error getting installed apps")
            throw e
        }
    }
}
