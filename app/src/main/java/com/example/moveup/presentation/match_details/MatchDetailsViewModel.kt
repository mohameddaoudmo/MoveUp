package com.example.moveup.presentation.match_details
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.domain.model.Match
import com.example.moveup.domain.repository.MatchRepository
import com.example.moveup.domain.repository.Result
import com.example.moveup.util.GlobalErrorManager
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
    private val globalErrorManager: GlobalErrorManager
) : ViewModel() {

    private val _matchDetailsState = MutableStateFlow<MatchDetailsUiState>(MatchDetailsUiState.Idle)
    val matchDetailsState: StateFlow<MatchDetailsUiState> = _matchDetailsState.asStateFlow()

    fun loadMatchDetails(matchId: String) {
        viewModelScope.launch {
            matchRepository.getMatchDetails(matchId).collect { result ->
                _matchDetailsState.value = when (result) {
                    is Result.Loading -> {
                        MatchDetailsUiState.Loading
                    }
                    is Result.Success -> {
                        MatchDetailsUiState.Success(result.data)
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
}
