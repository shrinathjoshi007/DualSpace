package com.dualspace.app.presentation.ui.error

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.R
import com.dualspace.app.core.util.BatteryOptimizationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ErrorInfo(
    val title: String,
    val message: String,
    val errorType: ErrorType
)

enum class ErrorType {
    BATTERY_OPTIMIZATION,
    PERMISSION_DENIED,
    WORK_PROFILE_ERROR,
    UNKNOWN
}

@HiltViewModel
class ErrorViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val batteryOptimizationHelper: BatteryOptimizationHelper
) : ViewModel() {

    private val _errorInfo = MutableStateFlow<ErrorInfo?>(null)
    val errorInfo: StateFlow<ErrorInfo?> = _errorInfo.asStateFlow()

    private val _isBatteryOptimized = MutableStateFlow(false)
    val isBatteryOptimized: StateFlow<Boolean> = _isBatteryOptimized.asStateFlow()

    init {
        loadErrorInfo()
    }

    private fun loadErrorInfo() {
        viewModelScope.launch {
            val isOptimized = batteryOptimizationHelper.isBatteryOptimizationIgnored()
            _isBatteryOptimized.value = !isOptimized
            
            if (!isOptimized) {
                _errorInfo.value = ErrorInfo(
                    title = context.getString(R.string.error_title),
                    message = context.getString(R.string.error_desc),
                    errorType = ErrorType.BATTERY_OPTIMIZATION
                )
            }
        }
    }

    fun openBatteryOptimizationSettings() {
        batteryOptimizationHelper.openBatteryOptimizationSettings()
    }
}
