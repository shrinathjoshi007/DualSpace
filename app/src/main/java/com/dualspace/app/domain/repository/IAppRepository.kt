package com.dualspace.app.domain.repository

import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.data.model.SupportLevel
import kotlinx.coroutines.flow.Flow

interface IAppRepository {
    suspend fun getInstalledApps(): List<AppInfo>
    suspend fun getAppInfo(packageName: String): AppInfo?
    suspend fun checkAppSupport(packageName: String): SupportLevel
    suspend fun updateAppMetadata(appInfo: AppInfo)
    suspend fun getAppMetadata(packageName: String): AppInfo?
    fun getAllAppMetadata(): Flow<List<AppInfo>>
}
