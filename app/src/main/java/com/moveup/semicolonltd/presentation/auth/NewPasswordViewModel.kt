package com.moveup.semicolonltd.presentation.auth

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewPasswordViewModel @Inject constructor(
    private val repository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val email: String = savedStateHandle["email"] ?: ""
    private val otp: String = savedStateHandle["otp"] ?: ""

    private val _state = mutableStateOf(NewPasswordState())
    val state: State<NewPasswordState> = _state

    fun onEvent(event: NewPasswordEvent) {
        when (event) {
            is NewPasswordEvent.EnteredPassword -> {
                _state.value = state.value.copy(password = event.value, passwordError = null)
            }
            is NewPasswordEvent.EnteredConfirmPassword -> {
                _state.value = state.value.copy(confirmPassword = event.value, error = null) // Clear mismatch error
            }
            is NewPasswordEvent.Submit -> {
                resetPassword()
            }
            is NewPasswordEvent.ErrorDismissed -> {
                _state.value = state.value.copy(error = null)
            }
            is NewPasswordEvent.SuccessDismissed -> {
                _state.value = state.value.copy(successMessage = null)
            }
        }
    }

    private fun resetPassword() {
        val password = state.value.password
        val confirmPassword = state.value.confirmPassword
        var isValid = true
        var passwordError: String? = null
        var generalError: String? = null

        if (password.isBlank()) {
            passwordError = "Please enter password"
            isValid = false
        } else if (password.length < 6) {
             passwordError = "Password must be at least 6 characters"
             isValid = false
        }
        
        if (isValid && confirmPassword.isBlank()) { // Only check confirm if password is mostly valid
             generalError = "Please confirm your password"
             isValid = false
        }

        if (isValid && password != confirmPassword) {
            generalError = "Passwords do not match" // Could be a specific field error too
            isValid = false
        }

        if (!isValid) {
            _state.value = state.value.copy(
                passwordError = passwordError,
                error = generalError
            )
            return
        }

        viewModelScope.launch {
            repository.resetPassword(email, otp, password).onEach { result ->
                when (result) {
                    is Resource.Success -> {
                        _state.value = state.value.copy(
                            isLoading = false,
                            successMessage = result.data?.message ?: "Password reset successfully"
                        )
                    }
                    is Resource.Error -> {
                         val errorMessage = if (result.data?.error != null) {
                             result.data.message ?: result.message ?: "An unexpected error occurred"
                        } else {
                            result.message ?: "An unexpected error occurred"
                        }
                        
                        _state.value = state.value.copy(
                            isLoading = false,
                            error = errorMessage
                        )
                    }
                    is Resource.Loading -> {
                        _state.value = state.value.copy(isLoading = true, error = null, passwordError = null)
                    }
                }
            }.launchIn(this)
        }
    }
}

data class NewPasswordState(
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val error: String? = null,
    val passwordError: String? = null
)

sealed class NewPasswordEvent {
    data class EnteredPassword(val value: String) : NewPasswordEvent()
    data class EnteredConfirmPassword(val value: String) : NewPasswordEvent()
    object Submit : NewPasswordEvent()
    object ErrorDismissed : NewPasswordEvent()
    object SuccessDismissed : NewPasswordEvent()
}
