package com.dualspace.app.presentation.ui.home

sealed class HomeUiEffect {
    data object NavigateToAddClone : HomeUiEffect()
    data class ShowMessage(val message: String) : HomeUiEffect()
    /** Shown when opening a clone failed; [openOriginalPackageName] enables "Open original app" action. */
    data class ShowLaunchFailed(val message: String, val openOriginalPackageName: String?) : HomeUiEffect()
    data object ShowBatteryOemWarning : HomeUiEffect()
}
