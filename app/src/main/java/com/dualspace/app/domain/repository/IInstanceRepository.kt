package com.dualspace.app.domain.repository

import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import kotlinx.coroutines.flow.Flow

interface IInstanceRepository {
    fun getAllInstances(): Flow<List<Instance>>
    fun getInstancesByPackage(packageName: String): Flow<List<Instance>>
    suspend fun getInstanceById(id: String): Instance?
    fun getInstancesByRuntimeState(runtimeState: RuntimeState): Flow<List<Instance>>
    suspend fun getInstanceCountByRuntimeState(runtimeState: RuntimeState): Int
    suspend fun getTotalInstanceCount(): Int
    suspend fun getActiveAppCount(): Int
    suspend fun insertInstance(instance: Instance)
    suspend fun updateInstance(instance: Instance)
    suspend fun deleteInstance(instance: Instance)
    suspend fun updateRuntimeState(id: String, runtimeState: RuntimeState)
    suspend fun updateLastOpenedAt(id: String, timestamp: Long)
    suspend fun updateLabel(id: String, label: String?)
    suspend fun updateSecretZone(id: String, inSecretZone: Boolean)
}
