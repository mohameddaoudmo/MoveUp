package com.moveup.semicolonltd.presentation.match_details
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.repository.MatchRepository
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.util.GlobalErrorManager
import dagger.hilt.android.lifecycle.HiltViewModel

sealed class MatchDetailsUiState {
    object Idle : MatchDetailsUiState()
    object Loading : MatchDetailsUiState()
    data class Success(val match: Match) : MatchDetailsUiState()
    data class Error(val message: String) : MatchDetailsUiState()
}
@HiltViewModel
class MatchDetailsViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val userRepository: com.moveup.semicolonltd.domain.repository.UserRepository,
    private val globalErrorManager: GlobalErrorManager
) : ViewModel() {

    private val _matchDetailsState = MutableStateFlow<MatchDetailsUiState>(MatchDetailsUiState.Idle)
    val matchDetailsState: StateFlow<MatchDetailsUiState> = _matchDetailsState.asStateFlow()

    fun loadMatchDetails(matchId: String) {
        viewModelScope.launch {
            matchRepository.getMatchById(matchId).collect { result ->
                _matchDetailsState.value = when (result) {
                    is Result.Loading -> {
                        MatchDetailsUiState.Loading
                    }
                    is Result.Success -> {
                        val match = result.data
                        fetchRatings(match)
                        MatchDetailsUiState.Success(match)
                    }
                    is Result.Error -> {
                        globalErrorManager.showApiError { loadMatchDetails(matchId) }
                        MatchDetailsUiState.Error(
                            result.exception.message ?: "Failed to load match details"
                        )
                    }
                }
            }
        }
    }

    private fun fetchRatings(match: Match) {
        viewModelScope.launch {
            // Fetch ratings for players
            val updatedPlayers = match.players.map { player ->
                async {
                    var newRating = player.averageRating
                    userRepository.getAverageRatingById(player.id).collect { resource ->
                        if (resource is Resource.Success) {
                            // Parse string "4.5" to Double
                            newRating = resource.data?.data?.toDoubleOrNull() ?: player.averageRating
                        }
                    }
                    player.copy(averageRating = newRating)
                }
            }.awaitAll()

            // Update state with new ratings
            _matchDetailsState.update { currentState ->
                if (currentState is MatchDetailsUiState.Success && currentState.match.id == match.id) {
                    currentState.copy(match = currentState.match.copy(players = updatedPlayers))
                } else {
                    currentState
                }
            }
        }
    }
}
