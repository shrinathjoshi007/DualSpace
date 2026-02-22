package com.dualspace.app.domain.usecase

import com.dualspace.app.core.clone.CloneabilityChecker
import com.dualspace.app.core.clone.CloneEngine
import com.dualspace.app.core.clone.InstanceLimitPolicy
import com.dualspace.app.core.util.AppCloner
import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.model.Instance
import com.dualspace.app.domain.repository.IInstanceRepository
import javax.inject.Inject

class CreateInstanceUseCase @Inject constructor(
    private val appCloner: AppCloner,
    private val instanceRepository: IInstanceRepository,
    private val cloneabilityChecker: CloneabilityChecker,
    private val instanceLimitPolicy: InstanceLimitPolicy,
    private val cloneEngine: CloneEngine
) {
    suspend operator fun invoke(
        packageName: String,
        instanceName: String,
        allowNotifications: Boolean,
        keepInBackground: Boolean
    ): Result<Instance> {
        Logger.d("CreateInstanceUseCase: Creating instance for $packageName with name $instanceName")
        if (!cloneabilityChecker.canClone(packageName)) {
            return Result.failure(Exception("This app cannot be cloned for security reasons"))
        }
        if (!instanceLimitPolicy.canCreateClone(packageName)) {
            return Result.failure(Exception("Clone limit reached. Upgrade for more clones."))
        }
        return try {
            val result = appCloner.cloneApp(
                packageName = packageName,
                instanceName = instanceName,
                allowNotifications = allowNotifications,
                keepInBackground = keepInBackground
            )
            if (result.isSuccess) {
                val instance = result.getOrNull()
                if (instance != null) {
                    Logger.d("CreateInstanceUseCase: Instance created successfully, inserting into repository")
                    instanceRepository.insertInstance(instance)
                    cloneEngine.createEnvironment(instance)
                }
            } else {
                result.exceptionOrNull()?.let { exception ->
                    Logger.e(exception, "CreateInstanceUseCase: Failed to create instance")
                }
            }
            result
        } catch (e: Exception) {
            Logger.e(e, "CreateInstanceUseCase: Exception during instance creation")
            Result.failure(e)
        }
    }
}
