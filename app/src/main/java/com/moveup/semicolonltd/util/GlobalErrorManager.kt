package com.moveup.semicolonltd.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GlobalErrorManager @Inject constructor() {

    private val _state = MutableStateFlow<GlobalErrorState>(GlobalErrorState.None)
    val state: StateFlow<GlobalErrorState> = _state.asStateFlow()

    fun showConnectivityError() {
        // High priority: Connectivity error usually overrides others or is the root cause
        _state.value = GlobalErrorState.ConnectivityError
    }

    fun showApiError(retryAction: () -> Unit) {
        // Only show API error if we are not already showing a connectivity error
        if (_state.value !is GlobalErrorState.ConnectivityError) {
             _state.value = GlobalErrorState.ApiError(retryAction)
        }
    }

    fun clearError() {
        _state.value = GlobalErrorState.None
    }
}

sealed class GlobalErrorState {
    object None : GlobalErrorState()
    object ConnectivityError : GlobalErrorState()
    data class ApiError(val retryAction: () -> Unit) : GlobalErrorState()
}
