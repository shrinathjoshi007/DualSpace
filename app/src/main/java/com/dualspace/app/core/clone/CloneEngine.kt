package com.dualspace.app.core.clone

import com.dualspace.app.data.model.Instance

/**
 * Phase 2: Engine for creating and launching clones (option A: virtualization).
 * Stub implementation uses current launch; real implementation will run app in container with path redirection.
 */
interface CloneEngine {

    /**
     * Ensures the per-instance environment (storage layout) exists. Idempotent.
     */
    suspend fun createEnvironment(instance: Instance): Result<Unit>

    /**
     * Launches the target app for this clone. Stub: system launch; Phase 2: launch in container.
     */
    suspend fun launchInContainer(instanceId: String): Result<Unit>

    /**
     * Destroys the environment (e.g. deletes instance storage). Call before removing from DB.
     */
    suspend fun destroyEnvironment(instanceId: String): Result<Unit>
}
