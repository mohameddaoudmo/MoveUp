package com.moveup.semicolonltd.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.PaginatedMatches
import com.moveup.semicolonltd.domain.model.PaginatedPlaygrounds
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.domain.repository.PlaygroundFilters
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.MatchFilters
import com.moveup.semicolonltd.domain.repository.MatchRepository
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.presentation.home.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val playgroundRepository: PlaygroundRepository,
    private val userPreferencesManager: com.moveup.semicolonltd.data.local.UserPreferencesManager,
    private val apiService: com.moveup.semicolonltd.data.remote.api.ApiService
) : ViewModel() {

    // --- MATCHES STATE ---
    private val _matchesState = MutableStateFlow<UiState<PaginatedMatches>>(UiState.Idle)
    val matchesState: StateFlow<UiState<PaginatedMatches>> = _matchesState.asStateFlow()

    private val _currentMatchPage = MutableStateFlow(1)
    private val _matchFilters = MutableStateFlow(MatchFilters())
    val matchFilters: StateFlow<MatchFilters> = _matchFilters.asStateFlow()

    private val _allMatches = mutableListOf<Match>()
    private var isMatchLoadingMore = false

    // --- PLAYGROUNDS STATE ---
    private val _playgroundsState = MutableStateFlow<UiState<PaginatedPlaygrounds>>(UiState.Idle)
    val playgroundsState: StateFlow<UiState<PaginatedPlaygrounds>> = _playgroundsState.asStateFlow()

    private val _currentPlaygroundPage = MutableStateFlow(1)
    private val _playgroundFilters = MutableStateFlow(PlaygroundFilters())
    val playgroundFilters: StateFlow<PlaygroundFilters> = _playgroundFilters.asStateFlow()

    private val _allPlaygrounds = mutableListOf<Playground>()
    private var isPlaygroundLoadingMore = false

    // --- SEARCH STATE ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadUserLocation()
        loadMatches()
        loadPlaygrounds()
    }
    
    private fun loadUserLocation() {
        viewModelScope.launch {
            val token = userPreferencesManager.authToken.first()
            if (!token.isNullOrBlank()) {
                try {
                    val response = apiService.getProfile("Bearer $token")
                    if (response.status == 200) {
                        response.data?.user?.let { user ->
                            val lat = user.latitude?.toDoubleOrNull()
                            val lng = user.longitude?.toDoubleOrNull()
                            if (lat != null && lng != null) {
                                updateLocation(lat, lng)
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Ignore error, fallback to default or guest params if provided externally
                }
            }
        }
    }

    // --- UNIFIED SEARCH ---
    private fun performUnifiedSearch(query: String) {
        // Update filters with search query and trigger new API calls
        val trimmedQuery = query.trim()
        val matchFilters = _matchFilters.value.copy(query = trimmedQuery.ifBlank { null })
        val playgroundFilters = _playgroundFilters.value.copy(query = trimmedQuery.ifBlank { null })
        
        // Load both matches and playgrounds with updated query
        loadMatches(page = 1, filters = matchFilters)
        loadPlaygrounds(page = 1, filters = playgroundFilters)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        performUnifiedSearch(query)
    }
    
    fun updateLocation(latitude: Double, longitude: Double) {
        val currentFilters = _playgroundFilters.value
        // Only update calls if location actually changed to avoid loop
        if (currentFilters.latitude != latitude || currentFilters.longitude != longitude) {
            val updatedPlaygroundFilters = currentFilters.copy(
                latitude = latitude,
                longitude = longitude
            )
            _playgroundFilters.value = updatedPlaygroundFilters
            loadPlaygrounds(page = 1, filters = updatedPlaygroundFilters)
            
            // Also update match filters
            val currentMatchFilters = _matchFilters.value
            val updatedMatchFilters = currentMatchFilters.copy(
                latitude = latitude,
                longitude = longitude
            )
            _matchFilters.value = updatedMatchFilters
            loadMatches(page = 1, filters = updatedMatchFilters)
        }
    }

    // --- MATCHES LOGIC ---
    // ... (matches logic unchanged)

    fun loadMatches(page: Int = 1, filters: MatchFilters = _matchFilters.value) {
        viewModelScope.launch {
            _currentMatchPage.value = page
            if (page == 1) {
                _matchFilters.value = filters
            }
            
            // If loading page 1, clear accumulated matches
            if (page == 1) {
                _allMatches.clear()
                isMatchLoadingMore = false
            } else {
                isMatchLoadingMore = true
            }
            
            matchRepository.getAllMatches(page, filters)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> {
                            if (!isMatchLoadingMore) {
                                _matchesState.value = UiState.Loading
                            }
                        }
                        is Result.Success -> {
                            _allMatches.addAll(result.data.matches)
                            val paginatedMatches = PaginatedMatches(
                                matches = _allMatches.toList(),
                                pagination = result.data.pagination
                            )
                            _matchesState.value = UiState.Success(paginatedMatches)
                            isMatchLoadingMore = false
                        }
                        is Result.Error -> {
                            if (!isMatchLoadingMore) {
                                _matchesState.value = UiState.Error(
                                    result.exception.message ?: "Unknown error occurred"
                                )
                            }
                            isMatchLoadingMore = false
                        }
                    }
                }
        }
    }

    fun loadNextMatchPage() {
        if (!isMatchLoadingMore) {
            val currentState = _matchesState.value
            if (currentState is UiState.Success) {
                 val pagination = currentState.data.pagination
                 if (pagination.currentPage < pagination.lastPage) {
                      loadMatches(page = _currentMatchPage.value + 1)
                 }
            }
        }
    }

    fun updateMatchFilters(filters: MatchFilters) {
        loadMatches(page = 1, filters = filters)
    }


    // --- PLAYGROUNDS LOGIC ---

    fun loadPlaygrounds(page: Int = 1, filters: PlaygroundFilters = _playgroundFilters.value) {
        viewModelScope.launch {
            _currentPlaygroundPage.value = page
            if (page == 1) {
                _playgroundFilters.value = filters
            }
            
            if (page == 1) {
                _allPlaygrounds.clear()
                isPlaygroundLoadingMore = false
            } else {
                isPlaygroundLoadingMore = true
            }
            
            playgroundRepository.getAllPlaygrounds(page = page, filters = filters)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> {
                            if (!isPlaygroundLoadingMore) {
                                _playgroundsState.value = UiState.Loading
                            }
                        }
                        is Result.Success -> {
                            _allPlaygrounds.addAll(result.data.playgrounds)
                            val paginatedPlaygrounds = PaginatedPlaygrounds(
                                playgrounds = _allPlaygrounds.toList(),
                                pagination = result.data.pagination
                            )
                            _playgroundsState.value = UiState.Success(paginatedPlaygrounds)
                            isPlaygroundLoadingMore = false
                        }
                        is Result.Error -> {
                            if (!isPlaygroundLoadingMore) {
                                _playgroundsState.value = UiState.Error(
                                    result.exception.message ?: "Unknown error occurred"
                                )
                            }
                            isPlaygroundLoadingMore = false
                        }
                    }
                }
        }
    }

    fun updatePlaygroundFilters(filters: PlaygroundFilters) {
        loadPlaygrounds(page = 1, filters = filters)
    }

    fun loadNextPlaygroundPage() {
        if (!isPlaygroundLoadingMore) {
            val currentState = _playgroundsState.value
            if (currentState is UiState.Success) {
                 val pagination = currentState.data.pagination
                 if (pagination.currentPage < pagination.lastPage) {
                      loadPlaygrounds(page = _currentPlaygroundPage.value + 1)
                 }
            }
        }
    }
}
