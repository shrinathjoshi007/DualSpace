package com.dualspace.app.presentation.ui.paywall

import androidx.lifecycle.ViewModel
import com.dualspace.app.data.local.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    fun setPremium() {
        preferencesManager.setPremium(true)
    }
}
