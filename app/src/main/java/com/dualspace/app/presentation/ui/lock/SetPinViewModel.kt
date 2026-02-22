package com.dualspace.app.presentation.ui.lock

import androidx.lifecycle.ViewModel
import com.dualspace.app.core.util.PinHasher
import com.dualspace.app.data.local.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SetPinViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun savePin(pin: String, confirm: String): Boolean {
        _errorMessage.value = when {
            pin.length < 4 -> "PIN must be at least 4 digits"
            pin != confirm -> "PINs do not match"
            else -> {
                preferencesManager.setPinHash(PinHasher.hash(pin))
                preferencesManager.setLockEnabled(true)
                null
            }
        }
        return _errorMessage.value == null
    }
}
