package com.dualspace.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.dualspace.app.data.model.RuntimeState

@Entity(
    tableName = "instances",
    indices = [
        androidx.room.Index(value = ["packageName"]),
        androidx.room.Index(value = ["runtimeState"]),
        androidx.room.Index(value = ["packageName", "runtimeState"])
    ]
)
@TypeConverters(RuntimeStateConverter::class)
data class InstanceEntity(
    @PrimaryKey val id: String,
    val packageName: String,
    val instanceName: String,
    val runtimeState: RuntimeState,
    val createdAt: Long,
    val lastOpenedAt: Long?,
    val label: String? = null,
    val isInSecretZone: Boolean = false
)

class RuntimeStateConverter {
    @TypeConverter
    fun fromRuntimeState(state: RuntimeState): String = state.name

    @TypeConverter
    fun toRuntimeState(value: String): RuntimeState {
        return try {
            RuntimeState.valueOf(value)
        } catch (e: IllegalArgumentException) {
            RuntimeState.STOPPED
        }
    }
}
