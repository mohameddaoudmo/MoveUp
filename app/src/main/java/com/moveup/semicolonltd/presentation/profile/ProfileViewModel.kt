package com.moveup.semicolonltd.presentation.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.data.remote.dto.toDomain
import com.moveup.semicolonltd.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferencesManager: UserPreferencesManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    // Extract userId from navigation arguments (null means current user)
    private val userId: Int? = savedStateHandle.get<String>("userId")?.toIntOrNull()

    init {
        loadProfile(userId)
    }

    private fun loadProfile(userId: Int?) {
        viewModelScope.launch {
            // Observe Currency
            launch {
                userPreferencesManager.currency.collect { currency ->
                    _uiState.update { it.copy(currency = currency ?: "EGP") }
                }
            }

            if (userId != null) {
                // Viewing another player's profile - use profile_by_id endpoints
                // Fetch Profile by ID
                launch {
                    userRepository.getProfileById(userId).collect { result ->
                        when (result) {
                            is Resource.Loading -> {
                                _uiState.update { it.copy(isLoading = true, error = null) }
                            }
                            is Resource.Success -> {
                                val user = result.data?.data?.toDomain()
                                _uiState.update { 
                                    it.copy(
                                        isLoading = false,
                                        user = user,
                                        error = null
                                    )
                                }
                                
                                // Fetch Reviews
                                if (user != null) {
                                    launch {
                                        userRepository.getUserReviews(user.id).collect { reviewResult ->
                                            if (reviewResult is Resource.Success) {
                                                val reviews = reviewResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                                _uiState.update { it.copy(reviews = reviews) }
                                            }
                                        }
                                    }
                                    
                                    // Fetch Upcoming Matches
                                    launch {
                                        userRepository.getUpcomingMatches(user.id).collect { matchResult ->
                                            if (matchResult is Resource.Success) {
                                                val matches = matchResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                                _uiState.update { it.copy(upcomingMatches = matches) }
                                            }
                                        }
                                    }

                                    // Fetch Played Matches
                                    launch {
                                        userRepository.getPlayedMatches(user.id).collect { matchResult ->
                                            if (matchResult is Resource.Success) {
                                                val matches = matchResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                                _uiState.update { it.copy(playedMatches = matches) }
                                            }
                                        }
                                    }
                                }
                            }
                            is Resource.Error -> {
                                _uiState.update { 
                                    it.copy(
                                        isLoading = false,
                                        error = result.message ?: "An unexpected error occurred"
                                    )
                                }
                            }
                        }
                    }
                }

                // Fetch Average Rating by ID
                launch {
                    userRepository.getAverageRatingById(userId).collect { result ->
                        if (result is Resource.Success) {
                            _uiState.update { 
                                it.copy(averageRating = result.data?.data)
                            }
                        }
                    }
                }
            } else {
                // Viewing own profile - use current user endpoints
                val token = userPreferencesManager.authToken.first()
                if (token != null) {
                    // Fetch Profile
                    launch {
                        userRepository.getProfile("Bearer $token").collect { result ->
                            when (result) {
                                is Resource.Loading -> {
                                    _uiState.update { it.copy(isLoading = true, error = null) }
                                }
                                is Resource.Success -> {
                                    val user = result.data?.data?.user?.toDomain()
                                    _uiState.update { 
                                        it.copy(
                                            isLoading = false,
                                            user = user,
                                            error = null
                                        )
                                    }
                                    
                                    // Fetch Reviews
                                    if (user != null) {
                                        launch {
                                            userRepository.getUserReviews(user.id).collect { reviewResult ->
                                                if (reviewResult is Resource.Success) {
                                                    val reviews = reviewResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                                    _uiState.update { it.copy(reviews = reviews) }
                                                }
                                            }
                                        }
                                        
                                        // Fetch Upcoming Matches
                                        launch {
                                            userRepository.getUpcomingMatches(user.id).collect { matchResult ->
                                                if (matchResult is Resource.Success) {
                                                    val matches = matchResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                                    _uiState.update { it.copy(upcomingMatches = matches) }
                                                }
                                            }
                                        }

                                        // Fetch Played Matches
                                        launch {
                                            userRepository.getPlayedMatches(user.id).collect { matchResult ->
                                                if (matchResult is Resource.Success) {
                                                    val matches = matchResult.data?.data?.data?.map { it.toDomain() } ?: emptyList()
                                                    _uiState.update { it.copy(playedMatches = matches) }
                                                }
                                            }
                                        }
                                    }
                                }
                                is Resource.Error -> {
                                    _uiState.update { 
                                        it.copy(
                                            isLoading = false,
                                            error = result.message ?: "An unexpected error occurred"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Fetch Average Rating
                    launch {
                        userRepository.getAverageRating("Bearer $token").collect { result ->
                            if (result is Resource.Success) {
                                _uiState.update { 
                                    it.copy(averageRating = result.data?.data)
                                }
                            }
                        }
                    }
                } else {
                    _uiState.update { it.copy(error = "User not logged in") }
                }
            }
        }
    }
}
