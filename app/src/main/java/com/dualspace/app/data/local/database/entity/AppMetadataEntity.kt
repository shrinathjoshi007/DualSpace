package com.dualspace.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.dualspace.app.data.model.SupportLevel

@Entity(tableName = "app_metadata")
@TypeConverters(SupportLevelConverter::class)
data class AppMetadataEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val iconPath: String?,
    val supportLevel: SupportLevel,
    val instanceCount: Int
)

class SupportLevelConverter {
    @TypeConverter
    fun fromLevel(level: SupportLevel): String {
        return level.name
    }

    @TypeConverter
    fun toLevel(level: String): SupportLevel {
        return SupportLevel.valueOf(level)
    }
}
