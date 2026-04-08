package com.moveup.semicolonltd.presentation.lineup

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

import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.repository.MatchRepository
import com.moveup.semicolonltd.domain.repository.Result

sealed class LineUpUiState {
    object Idle : LineUpUiState()
    object Loading : LineUpUiState()
    data class Success(val match: Match) : LineUpUiState()
    data class Error(val message: String) : LineUpUiState()
}

sealed class JoinMatchState {
    object Idle : JoinMatchState()
    object Loading : JoinMatchState()
    data class Success(val message: String) : JoinMatchState()
    data class Error(val message: String) : JoinMatchState()
}

sealed class CancelMatchState {
    object Idle : CancelMatchState()
    object Loading : CancelMatchState()
    object Success : CancelMatchState()
    data class Error(val message: String) : CancelMatchState()
}

data class UserProfile(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val image: String?
)

@HiltViewModel
class LineUpViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val matchRepository: MatchRepository,
    private val apiService: com.moveup.semicolonltd.data.remote.api.ApiService
) : ViewModel() {

    private val _selectedSport = MutableStateFlow<String?>(null)
    val selectedSport: StateFlow<String?> = _selectedSport.asStateFlow()

    private val _lineUpState = MutableStateFlow<LineUpUiState>(LineUpUiState.Idle)
    val lineUpState: StateFlow<LineUpUiState> = _lineUpState.asStateFlow()
    
    private val _joinMatchState = MutableStateFlow<JoinMatchState>(JoinMatchState.Idle)
    val joinMatchState: StateFlow<JoinMatchState> = _joinMatchState.asStateFlow()
    
    private val _cancelMatchState = MutableStateFlow<CancelMatchState>(CancelMatchState.Idle)
    val cancelMatchState: StateFlow<CancelMatchState> = _cancelMatchState.asStateFlow()
    
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesManager.selectedSport.collect { sport ->
                _selectedSport.value = sport
            }
        }
    }

    fun loadLineup(matchId: String) {
        viewModelScope.launch {
            _lineUpState.value = LineUpUiState.Loading
            matchRepository.getMatchById(matchId).collect { result ->
                _lineUpState.value = when (result) {
                    is Result.Loading -> LineUpUiState.Loading
                    is Result.Success -> LineUpUiState.Success(result.data)
                    is Result.Error -> LineUpUiState.Error(result.exception.message ?: "Failed to load lineup")
                }
            }
        }
    }
    
    fun loadUserProfile() {
        viewModelScope.launch {
            try {
                // Fetch token first
                val token = userPreferencesManager.authToken.first()
                if (token != null) {
                    try {
                        val response = apiService.getProfile("Bearer $token")
                        if (response.status == 200) {
                            response.data?.user?.let { user ->
                                _userProfile.value = UserProfile(
                                    id = user.id,
                                    firstName = user.firstName ?: "",
                                    lastName = user.lastName ?: "",
                                    image = user.image
                                )
                            }
                        }
                    } catch (e: Exception) {
                        // API call failed
                    }
                }
            } catch (e: Exception) {
                // Token retrieval or other error
            }
        }
    }
    
    fun joinMatch(matchId: Int, teamSide: String) {
        viewModelScope.launch {
            _joinMatchState.value = JoinMatchState.Loading
            matchRepository.joinMatch(matchId, teamSide).collect { result ->
                _joinMatchState.value = when (result) {
                    is Result.Loading -> JoinMatchState.Loading
                    is Result.Success -> {
                        // Update lineup with new match data
                        _lineUpState.value = LineUpUiState.Success(result.data)
                        JoinMatchState.Success("Successfully joined the match!")
                    }
                    is Result.Error -> JoinMatchState.Error(result.exception.message ?: "Failed to join match")
                }
            }
        }
    }
    
    fun resetJoinState() {
        _joinMatchState.value = JoinMatchState.Idle
    }
    
    fun cancelMatch(matchId: Int) {
        viewModelScope.launch {
            _cancelMatchState.value = CancelMatchState.Loading
            matchRepository.cancelMatch(matchId).collect { result ->
                _cancelMatchState.value = when (result) {
                    is Result.Loading -> CancelMatchState.Loading
                    is Result.Success -> CancelMatchState.Success
                    is Result.Error -> CancelMatchState.Error(result.exception.message ?: "Failed to cancel match")
                }
            }
        }
    }
    
    fun resetCancelState() {
        _cancelMatchState.value = CancelMatchState.Idle
    }
}
