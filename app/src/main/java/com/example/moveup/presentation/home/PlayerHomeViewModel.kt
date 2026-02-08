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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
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

    private val _isProfileLoading = MutableStateFlow(true)
    val isProfileLoading: StateFlow<Boolean> = _isProfileLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var userLocation: com.example.moveup.util.LocationCoordinates? = null

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // Start observing profile immediately to get location ASAP
            launch { observeUserProfile() }
            launch { fetchSettings() }
            // Fetch initial data (will likely use device location first if profile not ready)
            fetchNearbyMatches()
            fetchNearbyPlaygrounds()
        }
    }
    
    private suspend fun fetchSettings() {
        userRepository.getSettings().collect { result ->
            if (result is com.example.moveup.core.util.Resource.Success) {
                val settingsList = result.data?.data?.data ?: emptyList()
                val currencySetting = settingsList.find { it.key == "currency" }
                if (currencySetting != null) {
                    val currencyValue = currencySetting.value?.toString() ?: "EGP"
                    userPreferencesManager.saveCurrency(currencyValue)
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val jobs = listOf(
                launch { fetchNearbyMatches() },
                launch { fetchNearbyPlaygrounds() },
                launch { refreshUserProfile() }
            )
            jobs.joinAll()
            _isRefreshing.value = false
        }
    }

    private suspend fun refreshUserProfile() {
        val token = userPreferencesManager.authToken.first()
        if (!token.isNullOrEmpty()) {
            _isProfileLoading.value = true
            userRepository.getProfile("Bearer $token").collect { result ->
                if (result is com.example.moveup.core.util.Resource.Success) {
                    val user = result.data?.data?.user
                    _userProfileImage.value = user?.image
                    _userName.value = "${user?.firstName} ${user?.lastName}"
                    
                    // Update user location from profile
                    if (user?.latitude != null && user.longitude != null) {
                        try {
                            val lat = user.latitude.toDouble()
                            val lng = user.longitude.toDouble()
                            userLocation = com.example.moveup.util.LocationCoordinates(lat, lng)
                        } catch (e: Exception) {
                            // User has invalid coordinates
                        }
                    }
                }
                _isProfileLoading.value = false
            }
        } else {
            _isProfileLoading.value = false
        }
    }

    private suspend fun observeUserProfile() {
        userPreferencesManager.authToken.collect { token ->
            if (!token.isNullOrEmpty()) {
                _isProfileLoading.value = true
                userRepository.getProfile("Bearer $token").collect { result ->
                    if (result is com.example.moveup.core.util.Resource.Success) {
                        val user = result.data?.data?.user
                        _userProfileImage.value = user?.image
                        _userName.value = "${user?.firstName} ${user?.lastName}"
                        
                        // Update user location from profile
                        var newLocation: com.example.moveup.util.LocationCoordinates? = null
                        if (user?.latitude != null && user.longitude != null) {
                            try {
                                val lat = user.latitude.toDouble()
                                val lng = user.longitude.toDouble()
                                newLocation = com.example.moveup.util.LocationCoordinates(lat, lng)
                            } catch (e: Exception) {
                                // Ignore
                            }
                        }
                        
                        // If we found a user location and it's different or we didn't have one, refresh data
                        if (newLocation != null && newLocation != userLocation) {
                            userLocation = newLocation
                            // Refresh data with new location
                            fetchNearbyMatches()
                            fetchNearbyPlaygrounds()
                        }
                    }
                    _isProfileLoading.value = false
                }
            } else {
                _isProfileLoading.value = false
                userLocation = null // Reset if logged out
            }
        }
    }

    fun loadNearbyMatches() {
        viewModelScope.launch { fetchNearbyMatches() }
    }

    private suspend fun fetchNearbyMatches() {
        // Use user location if available, otherwise get device location
        val location = userLocation ?: if (locationHelper.hasLocationPermission()) {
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

    fun loadNearbyPlaygrounds() {
        viewModelScope.launch { fetchNearbyPlaygrounds() }
    }

    private suspend fun fetchNearbyPlaygrounds() {
        // Use user location if available, otherwise get device location
        val location = userLocation ?: if (locationHelper.hasLocationPermission()) {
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
