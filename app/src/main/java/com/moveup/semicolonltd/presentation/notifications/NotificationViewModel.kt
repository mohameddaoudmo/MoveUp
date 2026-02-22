package com.moveup.semicolonltd.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.model.Notification
import com.moveup.semicolonltd.domain.repository.NotificationRepository
import com.moveup.semicolonltd.domain.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow<NotificationState>(NotificationState.Loading)
    val state: StateFlow<NotificationState> = _state.asStateFlow()

    private var currentPage = 1
    private var isLastPage = false
    private var isLoading = false

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        if (isLoading || isLastPage) return

        viewModelScope.launch {
            isLoading = true
            val token = userPreferencesManager.authToken.firstOrNull()
            
            if (token.isNullOrEmpty()) {
                _state.value = NotificationState.Error("User not logged in")
                isLoading = false
                return@launch
            }

            notificationRepository.getNotifications(token, currentPage, 10).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        if (currentPage == 1) {
                            _state.value = NotificationState.Loading
                        }
                    }
                    is Result.Success -> {
                        val newNotifications = result.data.notifications
                        val pagination = result.data.pagination
                        
                        isLastPage = currentPage >= pagination.lastPage
                        
                        val currentNotifications = if (_state.value is NotificationState.Success) {
                            (_state.value as NotificationState.Success).notifications
                        } else {
                            emptyList()
                        }
                        
                        // Avoid duplicates if needed, or just append
                        val allNotifications = if (currentPage == 1) newNotifications else currentNotifications + newNotifications
                        
                        _state.value = NotificationState.Success(allNotifications)
                        
                        if (!isLastPage) {
                            currentPage++
                        }
                        isLoading = false
                    }
                    is Result.Error -> {
                         // Only show error if it's the first page, otherwise maybe show a snackbar (but here we just set state for simplicity or keep old state)
                        if (currentPage == 1) {
                            _state.value = NotificationState.Error(result.exception.message ?: "Unknown error")
                        }
                        isLoading = false
                    }
                }
            }
        }
    }
}

sealed class NotificationState {
    object Loading : NotificationState()
    data class Success(val notifications: List<Notification>) : NotificationState()
    data class Error(val message: String) : NotificationState()
}
