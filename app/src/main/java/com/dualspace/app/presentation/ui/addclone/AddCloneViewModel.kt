package com.dualspace.app.presentation.ui.addclone

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.core.clone.CloneabilityChecker
import com.dualspace.app.core.clone.InstanceLimitPolicy
import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.domain.usecase.CreateInstanceUseCase
import com.dualspace.app.domain.usecase.GetInstalledAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddCloneAppItem(
    val appInfo: AppInfo,
    val canClone: Boolean,
    val remainingSlots: Int
)

sealed class AddCloneError {
    data object EmptyName : AddCloneError()
    data object LimitReached : AddCloneError()
    data class CreateFailed(val message: String) : AddCloneError()
}

sealed class AddCloneUiState {
    data object Idle : AddCloneUiState()
    data object Loading : AddCloneUiState()
    data object CreateSuccess : AddCloneUiState()
    data class Error(val error: AddCloneError) : AddCloneUiState()
}

@HiltViewModel
class AddCloneViewModel @Inject constructor(
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase,
    private val createInstanceUseCase: CreateInstanceUseCase,
    private val cloneabilityChecker: CloneabilityChecker,
    private val instanceLimitPolicy: InstanceLimitPolicy
) : ViewModel() {

    private val _apps = MutableStateFlow<List<AddCloneAppItem>>(emptyList())
    val apps: StateFlow<List<AddCloneAppItem>> = _apps.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedPackage = MutableStateFlow<String?>(null)
    val selectedPackage: StateFlow<String?> = _selectedPackage.asStateFlow()

    private val _instanceName = MutableStateFlow("")
    val instanceName: StateFlow<String> = _instanceName.asStateFlow()

    private val _uiState = MutableStateFlow<AddCloneUiState>(AddCloneUiState.Idle)
    val uiState: StateFlow<AddCloneUiState> = _uiState.asStateFlow()

    fun loadApps() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val appList = getInstalledAppsUseCase()
                val items = appList.map { app ->
                    val canClone = cloneabilityChecker.canClone(app.packageName)
                    val slots = if (canClone) instanceLimitPolicy.remainingSlotsForPackage(app.packageName) else 0
                    AddCloneAppItem(appInfo = app, canClone = canClone, remainingSlots = slots)
                }
                _apps.value = items
            } catch (e: Exception) {
                Logger.e(e, "AddCloneViewModel: Error loading apps")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectApp(packageName: String?) {
        _selectedPackage.value = packageName
        _instanceName.value = ""
    }

    fun setInstanceName(name: String) {
        _instanceName.value = name
    }

    fun createClone() {
        val pkg = _selectedPackage.value ?: return
        val name = _instanceName.value.trim()
        if (name.isEmpty()) {
            _uiState.value = AddCloneUiState.Error(AddCloneError.EmptyName)
            return
        }
        viewModelScope.launch {
            _uiState.value = AddCloneUiState.Loading
            val result = createInstanceUseCase(
                packageName = pkg,
                instanceName = name,
                allowNotifications = true,
                keepInBackground = false
            )
            _uiState.value = if (result.isSuccess) {
                AddCloneUiState.CreateSuccess
            } else {
                val msg = result.exceptionOrNull()?.message
                AddCloneUiState.Error(
                    if (msg?.contains("limit", ignoreCase = true) == true) AddCloneError.LimitReached
                    else AddCloneError.CreateFailed(msg ?: "Failed to create clone")
                )
            }
        }
    }
}
