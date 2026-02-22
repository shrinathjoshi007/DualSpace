package com.dualspace.app.presentation.ui.instancecreated

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.domain.usecase.StartInstanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class InstanceCreatedUiState {
    object Idle : InstanceCreatedUiState()
    object Launching : InstanceCreatedUiState()
    data class Success(val instanceId: String) : InstanceCreatedUiState()
    data class Error(val message: String) : InstanceCreatedUiState()
}

@HiltViewModel
class InstanceCreatedViewModel @Inject constructor(
    private val startInstanceUseCase: StartInstanceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<InstanceCreatedUiState>(InstanceCreatedUiState.Idle)
    val uiState: StateFlow<InstanceCreatedUiState> = _uiState.asStateFlow()

    fun launchInstance(instanceId: String) {
        viewModelScope.launch {
            _uiState.value = InstanceCreatedUiState.Launching
            val result = startInstanceUseCase(instanceId)
            _uiState.value = if (result.isSuccess) {
                InstanceCreatedUiState.Success(instanceId)
            } else {
                InstanceCreatedUiState.Error(
                    result.exceptionOrNull()?.message ?: "Failed to launch instance"
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = InstanceCreatedUiState.Idle
    }
}
