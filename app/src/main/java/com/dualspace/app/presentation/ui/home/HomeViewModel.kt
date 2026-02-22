package com.dualspace.app.presentation.ui.home

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.core.util.Logger
import com.dualspace.app.domain.repository.IInstanceRepository
import com.dualspace.app.domain.usecase.DeleteInstanceUseCase
import com.dualspace.app.domain.usecase.StartInstanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val instanceRepository: IInstanceRepository,
    private val appRepository: com.dualspace.app.domain.repository.IAppRepository,
    private val preferencesManager: com.dualspace.app.data.local.preferences.PreferencesManager,
    private val startInstanceUseCase: StartInstanceUseCase,
    private val deleteInstanceUseCase: DeleteInstanceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<HomeUiEffect>()
    val uiEffect: SharedFlow<HomeUiEffect> = _uiEffect.asSharedFlow()

    fun handleEvent(event: HomeUiEvent) {
        Logger.d("HomeViewModel: Handling event ${event::class.simpleName}")
        viewModelScope.launch {
            when (event) {
                is HomeUiEvent.LoadDashboard -> loadDashboard()
                is HomeUiEvent.AddDualApp -> {
                    Logger.d("HomeViewModel: Navigate to Add Clone")
                    _uiEffect.emit(HomeUiEffect.NavigateToAddClone)
                }
            }
        }
    }

    fun startClone(instanceId: String) {
        viewModelScope.launch {
            val result = startInstanceUseCase(instanceId)
            if (result.isSuccess) {
                _uiEffect.emit(HomeUiEffect.ShowMessage("Clone started"))
            } else {
                val message = result.exceptionOrNull()?.message ?: "Failed to start"
                val instance = instanceRepository.getInstanceById(instanceId)
                _uiEffect.emit(HomeUiEffect.ShowLaunchFailed(message, instance?.packageName))
            }
        }
    }

    fun deleteClone(instanceId: String) {
        viewModelScope.launch {
            val result = deleteInstanceUseCase(instanceId)
            if (result.isSuccess) {
                loadDashboard()
                _uiEffect.emit(HomeUiEffect.ShowMessage("Clone deleted"))
            } else {
                _uiEffect.emit(HomeUiEffect.ShowMessage(result.exceptionOrNull()?.message ?: "Failed to delete"))
            }
        }
    }

    fun setInstanceLabel(instanceId: String, label: String?) {
        viewModelScope.launch {
            try {
                instanceRepository.updateLabel(instanceId, label)
                loadDashboard()
                _uiEffect.emit(HomeUiEffect.ShowMessage(if (label.isNullOrBlank()) "Label cleared" else "Label set"))
            } catch (e: Exception) {
                _uiEffect.emit(HomeUiEffect.ShowMessage(e.message ?: "Failed to set label"))
            }
        }
    }

    private val _secretZoneUnlocked = MutableStateFlow(false)
    val secretZoneUnlocked: StateFlow<Boolean> = _secretZoneUnlocked.asStateFlow()

    fun unlockSecretZone() {
        _secretZoneUnlocked.value = true
    }

    fun setInstanceSecretZone(instanceId: String, inSecretZone: Boolean) {
        viewModelScope.launch {
            try {
                instanceRepository.updateSecretZone(instanceId, inSecretZone)
                loadDashboard()
                _uiEffect.emit(HomeUiEffect.ShowMessage(if (inSecretZone) "Added to Secret Zone" else "Removed from Secret Zone"))
            } catch (e: Exception) {
                _uiEffect.emit(HomeUiEffect.ShowMessage(e.message ?: "Failed"))
            }
        }
    }

    private suspend fun loadDashboard() {
        Logger.d("HomeViewModel: Loading dashboard")
        _uiState.value = HomeUiState.Loading
        try {
            var allInstances = instanceRepository.getAllInstances().first()
            if (!_secretZoneUnlocked.value) {
                allInstances = allInstances.filter { !it.isInSecretZone }
            }
            val activeApps = allInstances.map { it.packageName }.distinct().size
            val totalInstances = allInstances.size
            val sorted = allInstances.sortedWith(
                compareBy<com.dualspace.app.data.model.Instance>(
                    { it.label?.takeIf { l -> l.isNotBlank() } ?: "\uFFFF" },
                    { it.packageName },
                    { it.instanceName }
                )
            )
            val cloneList = sorted.map { instance ->
                val appName = try {
                    appRepository.getAppInfo(instance.packageName)?.appName ?: instance.packageName
                } catch (e: Exception) {
                    instance.packageName
                }
                CloneListItem(instance = instance, appName = appName)
            }

            _uiState.value = HomeUiState.Success(
                activeApps = activeApps,
                totalInstances = totalInstances,
                cloneList = cloneList
            )
            if (!preferencesManager.hasBatteryOemWarningBeenShown()) {
                preferencesManager.setBatteryOemWarningShown()
                _uiEffect.emit(HomeUiEffect.ShowBatteryOemWarning)
            }
            Logger.d("HomeViewModel: Dashboard loaded successfully")
        } catch (e: Exception) {
            Logger.e(e, "HomeViewModel: Error loading dashboard")
            _uiState.value = HomeUiState.Error(e.message ?: "Unknown error")
        }
    }

    fun getDeviceInfo(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL} - Android ${Build.VERSION.RELEASE}"
    }
}
