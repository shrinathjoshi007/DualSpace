package com.dualspace.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dualspace.app.core.constant.Constants
import com.dualspace.app.data.local.database.dao.AppMetadataDao
import com.dualspace.app.data.local.database.dao.InstanceDao
import com.dualspace.app.data.local.database.entity.AppMetadataEntity
import com.dualspace.app.data.local.database.entity.InstanceEntity

@Database(
    entities = [InstanceEntity::class, AppMetadataEntity::class],
    version = 4,
    exportSchema = false
)
abstract class DualSpaceDatabase : RoomDatabase() {
    abstract fun instanceDao(): InstanceDao
    abstract fun appMetadataDao(): AppMetadataDao

    companion object {
        @Volatile
        private var INSTANCE: DualSpaceDatabase? = null

        fun getDatabase(context: Context): DualSpaceDatabase {
            val current = INSTANCE
            if (current != null) return current
            return synchronized(this) {
                val instance = INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DualSpaceDatabase::class.java,
                    Constants.DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
                instance
            }
        }
    }
}
