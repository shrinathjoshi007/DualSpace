package com.dualspace.app.data.repository

import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.local.database.DualSpaceDatabase
import com.dualspace.app.data.local.database.entity.InstanceEntity
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.repository.IInstanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InstanceRepository @Inject constructor(
    private val database: DualSpaceDatabase
) : IInstanceRepository {

    private fun InstanceEntity.toInstance(): Instance {
        return Instance(
            id = id,
            packageName = packageName,
            instanceName = instanceName,
            runtimeState = runtimeState,
            createdAt = createdAt,
            lastOpenedAt = lastOpenedAt,
            label = label,
            isInSecretZone = isInSecretZone
        )
    }

    private fun Instance.toEntity(): InstanceEntity {
        return InstanceEntity(
            id = id,
            packageName = packageName,
            instanceName = instanceName,
            runtimeState = runtimeState,
            createdAt = createdAt,
            lastOpenedAt = lastOpenedAt,
            label = label,
            isInSecretZone = isInSecretZone
        )
    }

    override fun getAllInstances(): Flow<List<Instance>> {
        return database.instanceDao().getAllInstances().map { entities ->
            entities.map { it.toInstance() }
        }
    }

    override fun getInstancesByPackage(packageName: String): Flow<List<Instance>> {
        return database.instanceDao().getInstancesByPackage(packageName).map { entities ->
            entities.map { it.toInstance() }
        }
    }

    override suspend fun getInstanceById(id: String): Instance? {
        return database.instanceDao().getInstanceById(id)?.toInstance()
    }

    override fun getInstancesByRuntimeState(runtimeState: RuntimeState): Flow<List<Instance>> {
        return database.instanceDao().getInstancesByRuntimeState(runtimeState).map { entities ->
            entities.map { it.toInstance() }
        }
    }

    override suspend fun getInstanceCountByRuntimeState(runtimeState: RuntimeState): Int {
        return database.instanceDao().getInstanceCountByRuntimeState(runtimeState)
    }

    override suspend fun getTotalInstanceCount(): Int {
        return database.instanceDao().getTotalInstanceCount()
    }

    override suspend fun getActiveAppCount(): Int {
        return database.instanceDao().getActiveAppCount()
    }

    override suspend fun insertInstance(instance: Instance) {
        Logger.d("InstanceRepository: Inserting instance ${instance.id}")
        try {
            database.instanceDao().insertInstance(instance.toEntity())
            Logger.d("InstanceRepository: Instance ${instance.id} inserted successfully")
        } catch (e: Exception) {
            Logger.e(e, "InstanceRepository: Error inserting instance ${instance.id}")
            throw e
        }
    }

    override suspend fun updateInstance(instance: Instance) {
        Logger.d("InstanceRepository: Updating instance ${instance.id}")
        try {
            database.instanceDao().updateInstance(instance.toEntity())
            Logger.d("InstanceRepository: Instance ${instance.id} updated successfully")
        } catch (e: Exception) {
            Logger.e(e, "InstanceRepository: Error updating instance ${instance.id}")
            throw e
        }
    }

    override suspend fun deleteInstance(instance: Instance) {
        Logger.d("InstanceRepository: Deleting instance ${instance.id}")
        try {
            database.instanceDao().deleteInstance(instance.toEntity())
            Logger.d("InstanceRepository: Instance ${instance.id} deleted successfully")
        } catch (e: Exception) {
            Logger.e(e, "InstanceRepository: Error deleting instance ${instance.id}")
            throw e
        }
    }

    override suspend fun updateRuntimeState(id: String, runtimeState: RuntimeState) {
        Logger.d("InstanceRepository: Updating runtime state for instance $id to $runtimeState")
        try {
            database.instanceDao().updateRuntimeState(id, runtimeState)
        } catch (e: Exception) {
            Logger.e(e, "InstanceRepository: Error updating runtime state for instance $id")
            throw e
        }
    }

    override suspend fun updateLastOpenedAt(id: String, timestamp: Long) {
        Logger.d("InstanceRepository: Updating last opened timestamp for instance $id")
        try {
            database.instanceDao().updateLastOpenedAt(id, timestamp)
        } catch (e: Exception) {
            Logger.e(e, "InstanceRepository: Error updating last opened timestamp for instance $id")
            throw e
        }
    }

    override suspend fun updateLabel(id: String, label: String?) {
        Logger.d("InstanceRepository: Updating label for instance $id to $label")
        try {
            database.instanceDao().updateLabel(id, label)
        } catch (e: Exception) {
            Logger.e(e, "InstanceRepository: Error updating label for instance $id")
            throw e
        }
    }

    override suspend fun updateSecretZone(id: String, inSecretZone: Boolean) {
        Logger.d("InstanceRepository: Updating secret zone for instance $id to $inSecretZone")
        try {
            database.instanceDao().updateSecretZone(id, inSecretZone)
        } catch (e: Exception) {
            Logger.e(e, "InstanceRepository: Error updating secret zone for instance $id")
            throw e
        }
    }
}
