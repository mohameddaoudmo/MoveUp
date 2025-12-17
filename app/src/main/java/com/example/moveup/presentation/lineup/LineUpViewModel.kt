package com.example.moveup.presentation.lineup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.moveup.domain.model.Match
import com.example.moveup.domain.repository.MatchRepository
import com.example.moveup.domain.repository.Result

sealed class LineUpUiState {
    object Idle : LineUpUiState()
    object Loading : LineUpUiState()
    data class Success(val match: Match) : LineUpUiState()
    data class Error(val message: String) : LineUpUiState()
}

@HiltViewModel
class LineUpViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val matchRepository: MatchRepository
) : ViewModel() {

    private val _selectedSport = MutableStateFlow<String?>(null)
    val selectedSport: StateFlow<String?> = _selectedSport.asStateFlow()

    private val _lineUpState = MutableStateFlow<LineUpUiState>(LineUpUiState.Idle)
    val lineUpState: StateFlow<LineUpUiState> = _lineUpState.asStateFlow()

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
            matchRepository.getMatchDetails(matchId).collect { result ->
                _lineUpState.value = when (result) {
                    is Result.Loading -> LineUpUiState.Loading
                    is Result.Success -> LineUpUiState.Success(result.data)
                    is Result.Error -> LineUpUiState.Error(result.exception.message ?: "Failed to load lineup")
                }
            }
        }
    }
}
