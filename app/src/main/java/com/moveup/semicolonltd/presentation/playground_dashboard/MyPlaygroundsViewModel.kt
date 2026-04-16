package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.model.PaginatedPlaygrounds
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyPlaygroundsState(
    val activePlaygrounds: List<Playground> = emptyList(),
    val inactivePlaygrounds: List<Playground> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class MyPlaygroundsViewModel @Inject constructor(
    private val playgroundRepository: PlaygroundRepository,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(MyPlaygroundsState())
    val state: StateFlow<MyPlaygroundsState> = _state.asStateFlow()

    init {
//        loadPlaygrounds()
    }

    fun loadPlaygrounds() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val token = userPreferencesManager.authToken.firstOrNull() ?: ""
            if (token.isEmpty()) {
                _state.value = _state.value.copy(isLoading = false, error = "Authentication required")
                return@launch
            }

            // Load Active
            playgroundRepository.getMyActivePlaygrounds(token).collect { result ->
                when (result) {
                    is Result.Success -> {
                        _state.value = _state.value.copy(activePlaygrounds = result.data.playgrounds)
                    }
                    is Result.Error -> {
                        _state.value = _state.value.copy(error = result.exception.message)
                    }
                    is Result.Loading -> {}
                }
            }

            // Load Inactive
            playgroundRepository.getMyInactivePlaygrounds(token).collect { result ->
                when (result) {
                    is Result.Success -> {
                        _state.value = _state.value.copy(inactivePlaygrounds = result.data.playgrounds)
                    }
                    is Result.Error -> {
                        _state.value = _state.value.copy(error = result.exception.message)
                    }
                    is Result.Loading -> {}
                }
            }

            _state.value = _state.value.copy(isLoading = false)
        }
    }

    fun activatePlayground(id: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, successMessage = null)
            val token = userPreferencesManager.authToken.firstOrNull() ?: ""
            playgroundRepository.activatePlayground(token, id.toString()).collect { result ->
                when (result) {
                    is Result.Success -> {
                        _state.value = _state.value.copy(successMessage = "Playground activated successfully")
                        loadPlaygrounds()
                    }
                    is Result.Error -> {
                        _state.value = _state.value.copy(error = result.exception.message, isLoading = false)
                    }
                    is Result.Loading -> {}
                }
            }
        }
    }

    fun deactivatePlayground(id: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, successMessage = null)
            val token = userPreferencesManager.authToken.firstOrNull() ?: ""
            playgroundRepository.deactivatePlayground(token, id.toString()).collect { result ->
                when (result) {
                    is Result.Success -> {
                        _state.value = _state.value.copy(successMessage = "Playground deactivated successfully")
                        loadPlaygrounds()
                    }
                    is Result.Error -> {
                        _state.value = _state.value.copy(error = result.exception.message, isLoading = false)
                    }
                    is Result.Loading -> {}
                }
            }
        }
    }

    fun deletePlayground(id: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, successMessage = null)
            val token = userPreferencesManager.authToken.firstOrNull() ?: ""
            playgroundRepository.deletePlayground(token, id.toString()).collect { result ->
                when (result) {
                    is Result.Success -> {
                        _state.value = _state.value.copy(successMessage = "Playground deleted successfully")
                        loadPlaygrounds()
                    }
                    is Result.Error -> {
                        _state.value = _state.value.copy(error = result.exception.message, isLoading = false)
                    }
                    is Result.Loading -> {}
                }
            }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}
