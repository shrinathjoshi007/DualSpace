package com.dualspace.app.core.di

import android.content.Context
import com.dualspace.app.core.clone.CloneEngine
import com.dualspace.app.core.clone.LegacyCloneEngine
import com.dualspace.app.core.clone.VirtualizationCloneEngine
import com.dualspace.app.BuildConfig
import com.dualspace.app.core.util.BatteryOptimizationHelper
import com.dualspace.app.core.util.PermissionHelper
import com.dualspace.app.data.local.database.DualSpaceDatabase
import com.dualspace.app.data.local.preferences.PreferencesManager
import com.dualspace.app.data.repository.AppRepository
import com.dualspace.app.data.repository.InstanceRepository
import com.dualspace.app.domain.repository.IAppRepository
import com.dualspace.app.domain.repository.IInstanceRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DualSpaceDatabase {
        return DualSpaceDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager {
        return PreferencesManager(context)
    }

    @Provides
    @Singleton
    fun providePermissionHelper(@ApplicationContext context: Context): PermissionHelper {
        return PermissionHelper(context)
    }

    @Provides
    @Singleton
    fun provideBatteryOptimizationHelper(@ApplicationContext context: Context): BatteryOptimizationHelper {
        return BatteryOptimizationHelper(context)
    }

    @Provides
    @Singleton
    fun provideInstanceRepository(
        database: DualSpaceDatabase
    ): IInstanceRepository {
        return InstanceRepository(database)
    }

    @Provides
    @Singleton
    fun provideAppRepository(
        @ApplicationContext context: Context,
        database: DualSpaceDatabase
    ): IAppRepository {
        return AppRepository(context, database)
    }

    @Provides
    @Singleton
    fun provideCloneEngine(
        legacyCloneEngine: LegacyCloneEngine,
        virtualizationCloneEngine: VirtualizationCloneEngine
    ): CloneEngine = if (BuildConfig.USE_VIRTUALIZATION_ENGINE) virtualizationCloneEngine else legacyCloneEngine
}
