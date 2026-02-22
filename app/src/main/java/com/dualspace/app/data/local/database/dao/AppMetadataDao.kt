package com.dualspace.app.data.local.database.dao

import androidx.room.*
import com.dualspace.app.data.local.database.entity.AppMetadataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppMetadataDao {
    @Query("SELECT * FROM app_metadata ORDER BY appName ASC")
    fun getAllAppMetadata(): Flow<List<AppMetadataEntity>>

    @Query("SELECT * FROM app_metadata WHERE packageName = :packageName")
    suspend fun getAppMetadata(packageName: String): AppMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppMetadata(metadata: AppMetadataEntity)

    @Update
    suspend fun updateAppMetadata(metadata: AppMetadataEntity)

    @Query("UPDATE app_metadata SET instanceCount = :count WHERE packageName = :packageName")
    suspend fun updateInstanceCount(packageName: String, count: Int)

    @Delete
    suspend fun deleteAppMetadata(metadata: AppMetadataEntity)
}
