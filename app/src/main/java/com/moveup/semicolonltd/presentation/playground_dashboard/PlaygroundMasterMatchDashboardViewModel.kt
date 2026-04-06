package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.model.PlaygroundSpecificDashboard
import com.moveup.semicolonltd.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaygroundMasterMatchDashboardViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferencesManager: UserPreferencesManager,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(PlaygroundMasterMatchDashboardState())
    val state: StateFlow<PlaygroundMasterMatchDashboardState> = _state

    private val _userName = MutableStateFlow("Manager")
    val userName: StateFlow<String> = _userName

    init {
        viewModelScope.launch {
            _userName.value = userPreferencesManager.firstName.first() ?: "Manager"
        }
    }

    fun loadData(playgroundId: String, tab: String = "upcoming") {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                currentTab = tab,
                playgroundId = playgroundId
            )
            
            userRepository.getPlaygroundSpecificDashboard(playgroundId, tab).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _state.value = _state.value.copy(isLoading = true, error = null)
                    }
                    is Resource.Success -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            data = result.data,
                            error = null
                        )
                    }
                    is Resource.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message ?: "Failed to load dashboard."
                        )
                    }
                }
            }
        }
    }

    fun setTab(index: Int) {
        val tabString = if (index == 0) "upcoming" else "history"
        val pId = _state.value.playgroundId
        if (pId != null) {
            loadData(pId, tabString)
        }
    }
}

data class PlaygroundMasterMatchDashboardState(
    val isLoading: Boolean = false,
    val playgroundId: String? = null,
    val currentTab: String = "upcoming", // "upcoming" or "history"
    val data: PlaygroundSpecificDashboard? = null,
    val error: String? = null
)
