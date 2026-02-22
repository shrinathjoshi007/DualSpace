package com.dualspace.app.presentation.ui.home

import com.dualspace.app.data.model.Instance

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(
        val activeApps: Int,
        val totalInstances: Int,
        val cloneList: List<CloneListItem>
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

/** Single clone (instance) with display name for Main list. */
data class CloneListItem(
    val instance: Instance,
    val appName: String
)

/** @deprecated Use cloneList in Success; kept for adapter compatibility during migration. */
data class AppWithInstances(
    val packageName: String,
    val appName: String,
    val iconPath: String?,
    val instanceCount: Int,
    val instances: List<Instance>
)
