package com.moveup.semicolonltd.presentation.playgrounds

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.domain.model.PaginatedPlaygrounds
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.presentation.home.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AllPlaygroundsViewModel @Inject constructor(
    private val playgroundRepository: PlaygroundRepository
) : ViewModel() {

    private val _playgroundsState = MutableStateFlow<UiState<PaginatedPlaygrounds>>(UiState.Idle)
    val playgroundsState: StateFlow<UiState<PaginatedPlaygrounds>> = _playgroundsState.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    // Keep track of all accumulated playgrounds
    private val _allPlaygrounds = mutableListOf<Playground>()
    
    // Track if we're loading more (not initial load)
    private var isLoadingMore = false

    fun loadPlaygrounds(page: Int = 1) {
        viewModelScope.launch {
            _currentPage.value = page
            
            // If loading page 1, clear accumulated playgrounds
            if (page == 1) {
                _allPlaygrounds.clear()
                isLoadingMore = false
            } else {
                isLoadingMore = true
            }
            
            playgroundRepository.getAllPlaygrounds(page)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> {
                            // Only show loading state for initial load, not pagination
                            if (!isLoadingMore) {
                                _playgroundsState.value = UiState.Loading
                            }
                        }
                        is Result.Success -> {
                            // Add new playgrounds to accumulated list
                            _allPlaygrounds.addAll(result.data.playgrounds)
                            
                            // Create updated PaginatedPlaygrounds with all accumulated playgrounds
                            val paginatedPlaygrounds = PaginatedPlaygrounds(
                                playgrounds = _allPlaygrounds.toList(),
                                pagination = result.data.pagination
                            )
                            
                            _playgroundsState.value = UiState.Success(paginatedPlaygrounds)
                            isLoadingMore = false
                        }
                        is Result.Error -> {
                            // Only show error if it's the initial load
                            if (!isLoadingMore) {
                                _playgroundsState.value = UiState.Error(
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
            loadPlaygrounds(page = _currentPage.value + 1)
        }
    }
}
