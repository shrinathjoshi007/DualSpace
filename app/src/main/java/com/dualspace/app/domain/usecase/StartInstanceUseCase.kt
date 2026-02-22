package com.dualspace.app.domain.usecase

import com.dualspace.app.core.runtime.InstanceLifecycleManager
import com.dualspace.app.core.util.Logger
import javax.inject.Inject

class StartInstanceUseCase @Inject constructor(
    private val instanceLifecycleManager: InstanceLifecycleManager
) {
    suspend operator fun invoke(instanceId: String): Result<Unit> {
        Logger.d("StartInstanceUseCase: Starting instance $instanceId")
        return instanceLifecycleManager.openInstance(instanceId)
    }
}
