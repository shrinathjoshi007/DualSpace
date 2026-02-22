package com.dualspace.app.presentation.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualspace.app.core.util.PinHasher
import com.dualspace.app.data.local.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LockViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun verifyPin(pin: String): Boolean {
        val hash = preferencesManager.getPinHash() ?: run {
            _errorMessage.value = "PIN not set"
            return false
        }
        return if (PinHasher.verify(pin, hash)) {
            _errorMessage.value = null
            true
        } else {
            _errorMessage.value = "Wrong PIN"
            false
        }
    }
}
