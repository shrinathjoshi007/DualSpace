package com.dualspace.app.data.model

/** A cloned app instance. Per-instance storage; Phase 2 launches in container for isolated data. */
data class Instance(
    val id: String,
    val packageName: String,
    val instanceName: String,
    val runtimeState: RuntimeState,
    val createdAt: Long,
    val lastOpenedAt: Long?,
    val label: String? = null,
    val isInSecretZone: Boolean = false
)
