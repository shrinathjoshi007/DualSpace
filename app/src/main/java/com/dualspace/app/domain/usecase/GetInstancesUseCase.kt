package com.dualspace.app.domain.usecase

import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.model.Instance
import com.dualspace.app.domain.repository.IInstanceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetInstancesUseCase @Inject constructor(
    private val instanceRepository: IInstanceRepository
) {
    operator fun invoke(): Flow<List<Instance>> {
        Logger.d("GetInstancesUseCase: Getting all instances")
        return instanceRepository.getAllInstances()
    }

    operator fun invoke(packageName: String): Flow<List<Instance>> {
        Logger.d("GetInstancesUseCase: Getting instances for package $packageName")
        return instanceRepository.getInstancesByPackage(packageName)
    }
}
