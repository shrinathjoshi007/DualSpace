package com.dualspace.app

import android.content.Context
import androidx.room.Room
import com.dualspace.app.core.constant.Constants
import com.dualspace.app.data.local.database.DualSpaceDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [com.dualspace.app.core.di.AppModule::class]
)
object TestHiltModule {

    @Provides
    @Singleton
    fun provideInMemoryDatabase(@ApplicationContext context: Context): DualSpaceDatabase {
        return Room.inMemoryDatabaseBuilder(
            context,
            DualSpaceDatabase::class.java
        ).allowMainThreadQueries().build()
    }
}
