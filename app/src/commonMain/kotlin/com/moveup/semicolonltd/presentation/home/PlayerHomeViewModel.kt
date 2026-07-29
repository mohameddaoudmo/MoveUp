package com.moveup.semicolonltd.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.domain.use_case.home.GetHomeDataUseCase
import com.moveup.semicolonltd.util.GlobalErrorManager
import com.moveup.semicolonltd.util.LocationHelper
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import org.koin.android.annotation.KoinViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

@KoinViewModel
class PlayerHomeViewModel constructor(
    private val getHomeDataUseCase: GetHomeDataUseCase,
    private val locationHelper: LocationHelper,
    private val globalErrorManager: GlobalErrorManager,
    private val userPreferencesManager: UserPreferencesManager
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

    private val _upcomingMatch = MutableStateFlow<Match?>(null)
    val upcomingMatch: StateFlow<Match?> = _upcomingMatch.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isProfileLoading.value = true
            _nearbyMatchesState.value = UiState.Loading
            _nearbyPlaygroundsState.value = UiState.Loading
            
            getHomeDataUseCase().collect { result ->
                processResult(result)
            }
        }
    }
    
    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                // Collect only the first non-loading result to ensure we update and stop refreshing
                val result = getHomeDataUseCase().first { it !is Resource.Loading }
                processResult(result)
            } catch (e: Exception) {
                // Handle potential errors if first() fails (unlikely unless flow is empty)
                processResult(Resource.Error(e.message ?: "Refresh failed"))
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private fun processResult(result: Resource<com.moveup.semicolonltd.domain.model.HomeData>) {
        when (result) {
            is Resource.Loading -> {
               // Loading state already set ideally, or handled via specific flows if needed
               // For refresh, we might not want to show full loading screens, but the swipe refreshing indicator handles it.
               if (!_isRefreshing.value) {
                   _isProfileLoading.value = true
               }
            }
            is Resource.Success -> {
                val data = result.data
                
                // Update Profile
                val user = data?.userProfile
                _userProfileImage.value = user?.image
                _userName.value = user?.name ?: user?.nickName // fallback to nickname if name is empty, though name should be constructed
                _isProfileLoading.value = false
                
                // Update Matches
                if (data?.nearbyMatches != null) {
                    _nearbyMatchesState.value = UiState.Success(data.nearbyMatches)
                } else {
                    _nearbyMatchesState.value = UiState.Error("Failed to load matches")
                }
                
                // Update Playgrounds
                if (data?.nearbyPlaygrounds != null) {
                    _nearbyPlaygroundsState.value = UiState.Success(data.nearbyPlaygrounds)
                } else {
                    _nearbyPlaygroundsState.value = UiState.Error("Failed to load playgrounds")
                }
                
                // Update Upcoming
                _upcomingMatch.value = data?.upcomingMatch
            }
            is Resource.Error -> {
                _isProfileLoading.value = false
                val msg = result.message ?: "Unknown error occurred"
                
                if (msg.contains("Session expired", ignoreCase = true) || msg.contains("Unauthorized", ignoreCase = true) || msg.contains("401", ignoreCase = true)) {
                    viewModelScope.launch {
                        userPreferencesManager.clearAuthToken()
                        _sessionExpired.value = true
                    }
                } else {
                    // Propagate error to all relevant states so UI shows error / retry
                    _nearbyMatchesState.value = UiState.Error(msg)
                    _nearbyPlaygroundsState.value = UiState.Error(msg)
                    globalErrorManager.showApiError { loadData() }
                }
            }
        }
    }

    // Ret keeping these public methods if UI calls them for retry, but they just call loadData now
    fun loadNearbyMatches() {
        loadData()
    }

    fun loadNearbyPlaygrounds() {
        loadData()
    }
    
    fun loadUpcomingMatch() {
        loadData()
    }
}
