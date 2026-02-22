package com.dualspace.app.presentation.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.core.util.BatteryOptimizationHelper
import com.dualspace.app.data.local.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val oemName: String,
    val isBatteryOptimized: Boolean,
    val versionName: String,
    val versionCode: Int,
    val isLockEnabled: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val batteryOptimizationHelper: BatteryOptimizationHelper,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingsUiState?>(
        SettingsUiState(
            oemName = "",
            isBatteryOptimized = false,
            versionName = "",
            versionCode = 0,
            isLockEnabled = false
        )
    )
    val uiState: StateFlow<SettingsUiState?> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    fun loadSettings() {
        viewModelScope.launch {
            val oemName = batteryOptimizationHelper.getOEMName()
            val isOptimized = batteryOptimizationHelper.isBatteryOptimizationIgnored()
            _uiState.value = SettingsUiState(
                oemName = oemName,
                isBatteryOptimized = isOptimized,
                versionName = com.dualspace.app.BuildConfig.VERSION_NAME,
                versionCode = com.dualspace.app.BuildConfig.VERSION_CODE,
                isLockEnabled = preferencesManager.isLockEnabled()
            )
        }
    }

    fun setLockEnabled(enabled: Boolean) {
        preferencesManager.setLockEnabled(enabled)
        if (!enabled) preferencesManager.setPinHash(null)
        loadSettings()
    }
}
