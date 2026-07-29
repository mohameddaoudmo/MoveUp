package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import org.koin.android.annotation.KoinViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@KoinViewModel
class PlaygroundDashboardViewModel constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val getOrganizerDashboardUseCase: com.moveup.semicolonltd.domain.use_case.dashboard.GetOrganizerDashboardUseCase
) : ViewModel() {

    private val _userName = MutableStateFlow("Manager")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _dashboardState = MutableStateFlow<com.moveup.semicolonltd.core.util.Resource<com.moveup.semicolonltd.domain.model.OrganizerDashboard>>(com.moveup.semicolonltd.core.util.Resource.Loading())
    val dashboardState: StateFlow<com.moveup.semicolonltd.core.util.Resource<com.moveup.semicolonltd.domain.model.OrganizerDashboard>> = _dashboardState.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val token = userPreferencesManager.authToken.first() ?: ""
            _userName.value = userPreferencesManager.firstName.first() ?: "Manager"
            
            if (token.isNotEmpty()) {
                getOrganizerDashboardUseCase(token).collect { result ->
                    _dashboardState.value = result
                    if (result is com.moveup.semicolonltd.core.util.Resource.Error) {
                        val msg = result.message ?: ""
                        if (msg.contains("Session expired", ignoreCase = true) || msg.contains("Unauthorized", ignoreCase = true) || msg.contains("401", ignoreCase = true)) {
                            userPreferencesManager.clearAuthToken()
                            _sessionExpired.value = true
                        }
                    }
                }
            } else {
                _dashboardState.value = com.moveup.semicolonltd.core.util.Resource.Error("Unauthorized")
                _sessionExpired.value = true
            }
        }
    }
}
