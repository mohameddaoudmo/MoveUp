package com.example.moveup.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.domain.model.Match
import com.example.moveup.domain.model.Playground
import com.example.moveup.domain.repository.MatchRepository
import com.example.moveup.domain.repository.PlaygroundRepository
import com.example.moveup.domain.repository.Result
import com.example.moveup.util.GlobalErrorManager
import com.example.moveup.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

@HiltViewModel
class PlayerHomeViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val playgroundRepository: PlaygroundRepository,
    private val userRepository: com.example.moveup.domain.repository.UserRepository,
    private val userPreferencesManager: com.example.moveup.data.local.UserPreferencesManager,
    private val locationHelper: LocationHelper,
    private val globalErrorManager: GlobalErrorManager
) : ViewModel() {

    private val _nearbyMatchesState = MutableStateFlow<UiState<List<Match>>>(UiState.Loading)
    val nearbyMatchesState: StateFlow<UiState<List<Match>>> = _nearbyMatchesState.asStateFlow()

    private val _nearbyPlaygroundsState = MutableStateFlow<UiState<List<Playground>>>(UiState.Loading)
    val nearbyPlaygroundsState: StateFlow<UiState<List<Playground>>> = _nearbyPlaygroundsState.asStateFlow()

    private val _userProfileImage = MutableStateFlow<String?>(null)
    val userProfileImage: StateFlow<String?> = _userProfileImage.asStateFlow()

    private val _userName = MutableStateFlow<String?>(null)
    val userName: StateFlow<String?> = _userName.asStateFlow()

    private val _isProfileLoading = MutableStateFlow(false)
    val isProfileLoading: StateFlow<Boolean> = _isProfileLoading.asStateFlow()

    init {
        loadNearbyMatches()
        loadNearbyPlaygrounds()
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            userPreferencesManager.authToken.collect { token ->
                if (!token.isNullOrEmpty()) {
                    _isProfileLoading.value = true
                    userRepository.getProfile("Bearer $token").collect { result ->
                        if (result is com.example.moveup.core.util.Resource.Success) {
                            val user = result.data?.data?.user
                            _userProfileImage.value = user?.image
                            _userName.value = "${user?.firstName} ${user?.lastName}"
                        }
                        _isProfileLoading.value = false
                    }
                } else {
                    _isProfileLoading.value = false
                }
            }
        }
    }

    fun loadNearbyMatches() {
        viewModelScope.launch {
            // Get real location or fallback to default
            val location = if (locationHelper.hasLocationPermission()) {
                locationHelper.getCurrentLocation() ?: locationHelper.getDefaultLocation()
            } else {
                locationHelper.getDefaultLocation()
            }

            matchRepository.getNearbyMatches(location.latitude, location.longitude, limit = 5)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> {
                            _nearbyMatchesState.value = UiState.Loading
                        }
                        is Result.Success -> {
                            android.util.Log.d("PlayerHomeVM", "Received matches: ${result.data.size}")
                            result.data.forEach { android.util.Log.d("PlayerHomeVM", "View Match: ${it.id}") }
                            _nearbyMatchesState.value = UiState.Success(result.data)
                        }
                        is Result.Error -> {
                            val msg = result.exception.message ?: "Unknown error occurred"
                            android.util.Log.e("PlayerHomeVM", "Error loading matches: $msg")
                            _nearbyMatchesState.value = UiState.Error(msg)
                            globalErrorManager.showApiError { loadNearbyMatches() }
                        }
                    }
                }
        }
    }

    fun loadNearbyPlaygrounds() {
        viewModelScope.launch {
            // Get real location or fallback to default
            val location = if (locationHelper.hasLocationPermission()) {
                locationHelper.getCurrentLocation() ?: locationHelper.getDefaultLocation()
            } else {
                locationHelper.getDefaultLocation()
            }

            playgroundRepository.getNearbyPlaygrounds(location.latitude, location.longitude, limit = 5)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> {
                            _nearbyPlaygroundsState.value = UiState.Loading
                        }
                        is Result.Success -> {
                            _nearbyPlaygroundsState.value = UiState.Success(result.data)
                        }
                        is Result.Error -> {
                            val msg = result.exception.message ?: "Unknown error occurred"
                            _nearbyPlaygroundsState.value = UiState.Error(msg)
                            globalErrorManager.showApiError { loadNearbyPlaygrounds() }
                        }
                    }
                }
        }
    }
}
