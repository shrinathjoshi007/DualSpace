package com.dualspace.app.core.util

import com.dualspace.app.domain.repository.IInstanceRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PackageReplacedEntryPoint {
    fun instanceRepository(): IInstanceRepository
}
