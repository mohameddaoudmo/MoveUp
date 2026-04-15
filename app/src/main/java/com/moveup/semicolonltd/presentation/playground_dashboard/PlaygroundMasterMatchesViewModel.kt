package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.repository.UserRepository
import com.moveup.semicolonltd.data.remote.dto.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlaygroundMasterMatchesState(
    val isLoading: Boolean = false,
    val matches: List<Match> = emptyList(),
    val currentPage: Int = 1,
    val isLastPage: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
)

@HiltViewModel
class PlaygroundMasterMatchesViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val matchRepository: com.moveup.semicolonltd.domain.repository.MatchRepository,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(PlaygroundMasterMatchesState())
    val state: StateFlow<PlaygroundMasterMatchesState> = _state

    private var searchJob: Job? = null

    init {
        loadMatches()
    }

    fun onSearchQueryChanged(query: String) {
        if (_state.value.searchQuery == query) return
        _state.value = _state.value.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500) // Debounce search
            loadMatches(isNextPage = false)
        }
    }

    fun loadNextPage() {
        if (!_state.value.isLoading && !_state.value.isLastPage) {
            loadMatches(isNextPage = true)
        }
    }

    fun loadMatches(isNextPage: Boolean = false) {
        // Prevent concurrent loads and redundant paging
        if (_state.value.isLoading) return
        if (isNextPage && _state.value.isLastPage) return
        
        // Use a flag to track if this specific load should be treated as a paging request
        val nextPage = if (isNextPage) _state.value.currentPage + 1 else 1
        
        // Immediately update state synchronously to prevent multiple launches
        _state.value = _state.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val currentQuery = _state.value.searchQuery

            val userIdString = userPreferencesManager.userId.firstOrNull()
            val organizerId = userIdString?.toIntOrNull()

            if (organizerId == null) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "User not found or unauthenticated."
                )
                return@launch
            }

            userRepository.getOrganizerMatches(
                organizerId = organizerId,
                limit = 3,
                page = nextPage,
                name = if (currentQuery.isBlank()) null else currentQuery
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        // Already set isLoading to true
                    }
                    is Resource.Success -> {
                        val matchesDto = result.data?.data?.data ?: emptyList()
                        val matches = matchesDto.map { it.toDomain() }
                        // The API returns the data we need to check if there are more
                        // If it's a new search, we reset the list. If it's paging, we append.
                        
                        _state.value = _state.value.copy(
                            isLoading = false,
                            matches = if (isNextPage) _state.value.matches + matches else matches,
                            currentPage = nextPage,
                            isLastPage = matches.isEmpty() || matches.size < 3,
                            error = null
                        )
                    }
                    is Resource.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message ?: "Failed to load matches."
                        )
                    }
                }
            }
        }
    }

    fun cancelMatch(matchId: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            matchRepository.cancelMatch(matchId).collect { result ->
                when (result) {
                    is com.moveup.semicolonltd.domain.repository.Result.Success -> {
                        // Refresh the list after successful cancellation
                        loadMatches(isNextPage = false)
                    }
                    is com.moveup.semicolonltd.domain.repository.Result.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.exception.message ?: "Failed to cancel match"
                        )
                    }
                    is com.moveup.semicolonltd.domain.repository.Result.Loading -> {
                        // Loading handled by copy above
                    }
                }
            }
        }
    }
}
