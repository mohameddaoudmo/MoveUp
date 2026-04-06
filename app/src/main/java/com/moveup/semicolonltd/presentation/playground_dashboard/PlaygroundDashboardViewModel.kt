package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaygroundDashboardViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val getOrganizerDashboardUseCase: com.moveup.semicolonltd.domain.use_case.dashboard.GetOrganizerDashboardUseCase
) : ViewModel() {

    private val _userName = MutableStateFlow("Manager")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _dashboardState = MutableStateFlow<com.moveup.semicolonltd.core.util.Resource<com.moveup.semicolonltd.domain.model.OrganizerDashboard>>(com.moveup.semicolonltd.core.util.Resource.Loading())
    val dashboardState: StateFlow<com.moveup.semicolonltd.core.util.Resource<com.moveup.semicolonltd.domain.model.OrganizerDashboard>> = _dashboardState.asStateFlow()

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
                }
            } else {
                _dashboardState.value = com.moveup.semicolonltd.core.util.Resource.Error("Unauthorized")
            }
        }
    }
}
