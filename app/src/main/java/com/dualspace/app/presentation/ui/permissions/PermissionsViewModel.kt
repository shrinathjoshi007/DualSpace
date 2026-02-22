package com.dualspace.app.presentation.ui.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.core.util.PermissionHelper
import com.dualspace.app.data.local.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PermissionItem(
    val title: String,
    val description: String,
    val isGranted: Boolean
)

@HiltViewModel
class PermissionsViewModel @Inject constructor(
    private val permissionHelper: PermissionHelper,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _permissions = MutableStateFlow<List<PermissionItem>>(emptyList())
    val permissions: StateFlow<List<PermissionItem>> = _permissions.asStateFlow()

    private val _allPermissionsGranted = MutableStateFlow(false)
    val allPermissionsGranted: StateFlow<Boolean> = _allPermissionsGranted.asStateFlow()

    init {
        loadPermissionStatus()
    }

    private fun loadPermissionStatus() {
        viewModelScope.launch {
            val permissionList = listOf(
                PermissionItem(
                    title = "Notifications",
                    description = "Allow notifications when an instance is active (optional).",
                    isGranted = permissionHelper.hasNotificationPermission()
                )
            )
            _permissions.value = permissionList
            _allPermissionsGranted.value = permissionHelper.hasAllRequiredPermissions()
        }
    }

    fun onPermissionGranted() {
        viewModelScope.launch {
            preferencesManager.setPermissionsGranted(true)
            loadPermissionStatus()
        }
    }
}
