package com.dualspace.app.presentation.ui.createinstance

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.core.util.Logger
import com.dualspace.app.domain.usecase.CreateInstanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateInstanceViewModel @Inject constructor(
    private val createInstanceUseCase: CreateInstanceUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    companion object {
        private const val KEY_PACKAGE_NAME = "package_name"
    }
    
    val packageName: String? = savedStateHandle.get<String>(KEY_PACKAGE_NAME)

    private val _uiState = MutableStateFlow<CreateInstanceUiState>(CreateInstanceUiState.Idle)
    val uiState: StateFlow<CreateInstanceUiState> = _uiState

    fun createInstance(
        packageName: String,
        instanceName: String,
        allowNotifications: Boolean,
        keepInBackground: Boolean
    ) {
        Logger.d("CreateInstanceViewModel: Creating instance for $packageName with name $instanceName")
        viewModelScope.launch {
            _uiState.value = CreateInstanceUiState.Loading
            val result = createInstanceUseCase(
                packageName = packageName,
                instanceName = instanceName,
                allowNotifications = allowNotifications,
                keepInBackground = keepInBackground
            )
            _uiState.value = if (result.isSuccess) {
                val instanceId = result.getOrNull()?.id ?: ""
                Logger.d("CreateInstanceViewModel: Instance created successfully with ID $instanceId")
                CreateInstanceUiState.Success(instanceId)
            } else {
                val errorMessage = result.exceptionOrNull()?.message ?: "Unknown error"
                Logger.e("CreateInstanceViewModel: Failed to create instance: $errorMessage")
                CreateInstanceUiState.Error(errorMessage)
            }
        }
    }
}

sealed class CreateInstanceUiState {
    data object Idle : CreateInstanceUiState()
    data object Loading : CreateInstanceUiState()
    data class Success(val instanceId: String) : CreateInstanceUiState()
    data class Error(val message: String) : CreateInstanceUiState()
}
