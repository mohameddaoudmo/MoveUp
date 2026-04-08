package com.moveup.semicolonltd.presentation.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.data.remote.dto.toDomain
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MatchesUiState(
    val isLoading: Boolean = false,
    val upcomingMatches: List<Match> = emptyList(),
    val playedMatches: List<Match> = emptyList(),
    val organizedMatches: List<Match> = emptyList(),
    val error: String? = null,
    val currency: String = "EGP"
)

@HiltViewModel
class MatchesViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchesUiState())
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadMatches()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            loadMatches()
            _isRefreshing.value = false
        }
    }

    private fun loadMatches() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // Observe Currency
            launch {
                userPreferencesManager.currency.collect { currency ->
                    _uiState.update { it.copy(currency = currency ?: "EGP") }
                }
            }

            val token = userPreferencesManager.authToken.first()
            if (token != null) {
                // We need the user ID to fetch matches. 
                // Creating a separate call flow to get Profile first, then matches.
                // Ideally we should cache the user ID, but for now we fetch profile again or rely on it being fast.
                userRepository.getProfile("Bearer $token").collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            val user = result.data?.data?.user?.toDomain()
                            if (user != null) {
                                // Fetch Upcoming Matches
                                val upcomingJob = launch {
                                    userRepository.getUpcomingMatches(user.id).collect { matchResult ->
                                        if (matchResult is Resource.Success) {
                                            val matches = matchResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                            _uiState.update { it.copy(upcomingMatches = matches) }
                                        }
                                    }
                                }

                                // Fetch Played Matches
                                val playedJob = launch {
                                    userRepository.getPlayedMatches(user.id).collect { matchResult ->
                                        if (matchResult is Resource.Success) {
                                            val matches = matchResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                            _uiState.update { it.copy(playedMatches = matches) }
                                        }
                                    }
                                }

                                // Fetch Organized Matches
                                val organizedJob = launch {
                                    userRepository.getOrganizerMatches(user.id).collect { matchResult ->
                                        if (matchResult is Resource.Success) {
                                            val matches = matchResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                            _uiState.update { it.copy(organizedMatches = matches) }
                                        }
                                    }
                                }
                                
                                // Wait for all requests to complete
                                kotlinx.coroutines.joinAll(upcomingJob, playedJob, organizedJob)
                                _uiState.update { it.copy(isLoading = false) }
                            } else {
                                _uiState.update { it.copy(isLoading = false, error = "User not found") }
                            }
                        }
                        is Resource.Error -> {
                            _uiState.update { it.copy(isLoading = false, error = result.message) }
                        }
                        is Resource.Loading -> {
                            // Keep loading state true
                        }
                    }
                }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "User not logged in") }
            }
        }
    }
}
