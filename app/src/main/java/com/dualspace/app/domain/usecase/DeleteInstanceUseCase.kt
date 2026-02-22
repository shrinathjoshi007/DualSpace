package com.dualspace.app.domain.usecase

import com.dualspace.app.core.runtime.InstanceLifecycleManager
import com.dualspace.app.core.util.Logger
import javax.inject.Inject

class DeleteInstanceUseCase @Inject constructor(
    private val instanceLifecycleManager: InstanceLifecycleManager
) {
    suspend operator fun invoke(instanceId: String): Result<Unit> {
        Logger.d("DeleteInstanceUseCase: Deleting instance $instanceId")
        return instanceLifecycleManager.deleteInstance(instanceId)
    }
}
