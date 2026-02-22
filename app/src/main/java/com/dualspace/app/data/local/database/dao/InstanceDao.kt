package com.dualspace.app.data.local.database.dao

import androidx.room.*
import com.dualspace.app.data.local.database.entity.InstanceEntity
import com.dualspace.app.data.model.RuntimeState
import kotlinx.coroutines.flow.Flow

@Dao
interface InstanceDao {
    @Query("SELECT * FROM instances ORDER BY createdAt DESC")
    fun getAllInstances(): Flow<List<InstanceEntity>>

    @Query("SELECT * FROM instances WHERE packageName = :packageName ORDER BY createdAt DESC")
    fun getInstancesByPackage(packageName: String): Flow<List<InstanceEntity>>

    @Query("SELECT * FROM instances WHERE id = :id")
    suspend fun getInstanceById(id: String): InstanceEntity?

    @Query("SELECT * FROM instances WHERE runtimeState = :runtimeState")
    fun getInstancesByRuntimeState(runtimeState: RuntimeState): Flow<List<InstanceEntity>>

    @Query("SELECT COUNT(*) FROM instances WHERE runtimeState = :runtimeState")
    suspend fun getInstanceCountByRuntimeState(runtimeState: RuntimeState): Int

    @Query("SELECT COUNT(*) FROM instances")
    suspend fun getTotalInstanceCount(): Int

    @Query("SELECT COUNT(DISTINCT packageName) FROM instances")
    suspend fun getActiveAppCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstance(instance: InstanceEntity)

    @Update
    suspend fun updateInstance(instance: InstanceEntity)

    @Delete
    suspend fun deleteInstance(instance: InstanceEntity)

    @Query("DELETE FROM instances WHERE id = :id")
    suspend fun deleteInstanceById(id: String)

    @Query("UPDATE instances SET runtimeState = :runtimeState WHERE id = :id")
    suspend fun updateRuntimeState(id: String, runtimeState: RuntimeState)

    @Query("UPDATE instances SET lastOpenedAt = :timestamp WHERE id = :id")
    suspend fun updateLastOpenedAt(id: String, timestamp: Long)

    @Query("UPDATE instances SET label = :label WHERE id = :id")
    suspend fun updateLabel(id: String, label: String?)

    @Query("UPDATE instances SET isInSecretZone = :inSecretZone WHERE id = :id")
    suspend fun updateSecretZone(id: String, inSecretZone: Boolean)
}
