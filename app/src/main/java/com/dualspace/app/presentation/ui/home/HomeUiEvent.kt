package com.dualspace.app.presentation.ui.home

sealed class HomeUiEvent {
    data object LoadDashboard : HomeUiEvent()
    data object AddDualApp : HomeUiEvent()
}
