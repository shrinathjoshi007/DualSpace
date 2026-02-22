package com.dualspace.app.domain.usecase

import com.dualspace.app.core.runtime.InstanceLifecycleManager
import com.dualspace.app.core.util.Logger
import javax.inject.Inject

class StopInstanceUseCase @Inject constructor(
    private val instanceLifecycleManager: InstanceLifecycleManager
) {
    suspend operator fun invoke(instanceId: String): Result<Unit> {
        Logger.d("StopInstanceUseCase: Stopping instance $instanceId")
        return instanceLifecycleManager.stopInstance(instanceId)
    }
}
