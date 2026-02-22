package com.dualspace.app.presentation.ui.appselection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.domain.usecase.GetInstalledAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppSelectionViewModel @Inject constructor(
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase
) : ViewModel() {

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadApps() {
        Logger.d("AppSelectionViewModel: Loading installed apps")
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val apps = getInstalledAppsUseCase()
                _apps.value = apps
                Logger.d("AppSelectionViewModel: Loaded ${apps.size} apps")
            } catch (e: Exception) {
                Logger.e(e, "AppSelectionViewModel: Error loading apps")
                _error.value = e.message ?: "Failed to load apps"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
