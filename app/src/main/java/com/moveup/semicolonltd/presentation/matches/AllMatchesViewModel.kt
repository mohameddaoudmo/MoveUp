package com.moveup.semicolonltd.presentation.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.PaginatedMatches
import com.moveup.semicolonltd.domain.model.Pagination
import com.moveup.semicolonltd.domain.repository.MatchFilters
import com.moveup.semicolonltd.domain.repository.MatchRepository
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.presentation.home.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AllMatchesViewModel @Inject constructor(
    private val matchRepository: MatchRepository
) : ViewModel() {

    private val _matchesState = MutableStateFlow<UiState<PaginatedMatches>>(UiState.Idle)
    val matchesState: StateFlow<UiState<PaginatedMatches>> = _matchesState.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _filters = MutableStateFlow(MatchFilters())
    val filters: StateFlow<MatchFilters> = _filters.asStateFlow()

    // Keep track of all accumulated matches
    private val _allMatches = mutableListOf<Match>()
    
    // Track if we're loading more (not initial load)
    private var isLoadingMore = false

    fun loadMatches(page: Int = 1, filters: MatchFilters = MatchFilters()) {
        viewModelScope.launch {
            _currentPage.value = page
            _filters.value = filters
            
            // If loading page 1, clear accumulated matches
            if (page == 1) {
                _allMatches.clear()
                isLoadingMore = false
            } else {
                isLoadingMore = true
            }
            
            matchRepository.getAllMatches(page, filters)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> {
                            // Only show loading state for initial load, not pagination
                            if (!isLoadingMore) {
                                _matchesState.value = UiState.Loading
                            }
                        }
                        is Result.Success -> {
                            // Add new matches to accumulated list
                            _allMatches.addAll(result.data.matches)
                            
                            // Create updated PaginatedMatches with all accumulated matches
                            val paginatedMatches = PaginatedMatches(
                                matches = _allMatches.toList(),
                                pagination = result.data.pagination
                            )
                            
                            _matchesState.value = UiState.Success(paginatedMatches)
                            isLoadingMore = false
                        }
                        is Result.Error -> {
                            // Only show error if it's the initial load
                            if (!isLoadingMore) {
                                _matchesState.value = UiState.Error(
                                    result.exception.message ?: "Unknown error occurred"
                                )
                            }
                            isLoadingMore = false
                        }
                    }
                }
        }
    }

    fun loadNextPage() {
        // Don't load if already loading
        if (!isLoadingMore) {
            loadMatches(page = _currentPage.value + 1, filters = _filters.value)
        }
    }

    fun updateFilters(filters: MatchFilters) {
        // Reset to page 1 with new filters
        _allMatches.clear()
        loadMatches(page = 1, filters = filters)
    }
}
