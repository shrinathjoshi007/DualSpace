package com.dualspace.app.presentation.ui.instances

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.core.util.Logger
import com.dualspace.app.data.model.Instance
import com.dualspace.app.domain.usecase.DeleteInstanceUseCase
import com.dualspace.app.domain.usecase.GetInstancesUseCase
import com.dualspace.app.domain.usecase.StartInstanceUseCase
import com.dualspace.app.domain.usecase.StopInstanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InstancesViewModel @Inject constructor(
    private val getInstancesUseCase: GetInstancesUseCase,
    private val startInstanceUseCase: StartInstanceUseCase,
    private val stopInstanceUseCase: StopInstanceUseCase,
    private val deleteInstanceUseCase: DeleteInstanceUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    companion object {
        private const val KEY_PACKAGE_NAME = "package_name"
    }
    
    val packageName: String? = savedStateHandle.get<String>(KEY_PACKAGE_NAME)

    private val _instances = MutableStateFlow<List<Instance>>(emptyList())
    val instances: StateFlow<List<Instance>> = _instances

    private val _operationResult = MutableStateFlow<OperationResult?>(null)
    val operationResult: StateFlow<OperationResult?> = _operationResult

    private var instancesCollectJob: Job? = null

    fun loadInstances(packageName: String) {
        Logger.d("InstancesViewModel: Loading instances for package $packageName")
        instancesCollectJob?.cancel()
        instancesCollectJob = viewModelScope.launch {
            getInstancesUseCase(packageName).collect { instanceList ->
                Logger.d("InstancesViewModel: Loaded ${instanceList.size} instances")
                _instances.value = instanceList
            }
        }
    }

    fun startInstance(instanceId: String) {
        Logger.d("InstancesViewModel: Starting instance $instanceId")
        viewModelScope.launch {
            val result = startInstanceUseCase(instanceId)
            _operationResult.value = if (result.isSuccess) {
                Logger.d("InstancesViewModel: Instance $instanceId started successfully")
                OperationResult.Success("Instance started successfully")
            } else {
                val error = result.exceptionOrNull()?.message ?: "Failed to start instance"
                Logger.e("InstancesViewModel: Failed to start instance $instanceId: $error")
                OperationResult.Error(error, openOriginalPackageName = packageName)
            }
        }
    }

    fun stopInstance(instanceId: String) {
        Logger.d("InstancesViewModel: Stopping instance $instanceId")
        viewModelScope.launch {
            val result = stopInstanceUseCase(instanceId)
            _operationResult.value = if (result.isSuccess) {
                Logger.d("InstancesViewModel: Instance $instanceId stopped successfully")
                OperationResult.Success("Instance stopped successfully")
            } else {
                val error = result.exceptionOrNull()?.message ?: "Failed to stop instance"
                Logger.e("InstancesViewModel: Failed to stop instance $instanceId: $error")
                OperationResult.Error(error)
            }
        }
    }

    fun deleteInstance(instanceId: String) {
        Logger.d("InstancesViewModel: Deleting instance $instanceId")
        viewModelScope.launch {
            val result = deleteInstanceUseCase(instanceId)
            _operationResult.value = if (result.isSuccess) {
                Logger.d("InstancesViewModel: Instance $instanceId deleted successfully")
                OperationResult.Success("Instance deleted successfully")
            } else {
                val error = result.exceptionOrNull()?.message ?: "Failed to delete instance"
                Logger.e("InstancesViewModel: Failed to delete instance $instanceId: $error")
                OperationResult.Error(error)
            }
        }
    }

    fun clearOperationResult() {
        _operationResult.value = null
    }
}

sealed class OperationResult {
    data class Success(val message: String) : OperationResult()
    data class Error(val message: String, val openOriginalPackageName: String? = null) : OperationResult()
}
