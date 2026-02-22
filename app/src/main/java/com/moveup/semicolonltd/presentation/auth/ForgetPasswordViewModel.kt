package com.moveup.semicolonltd.presentation.auth

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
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
class ForgetPasswordViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    private val _state = mutableStateOf(ForgetPasswordState())
    val state: State<ForgetPasswordState> = _state

    fun onEvent(event: ForgetPasswordEvent) {
        when (event) {
            is ForgetPasswordEvent.EnteredEmail -> {
                _state.value = state.value.copy(email = event.email, error = null)
            }
            is ForgetPasswordEvent.Submit -> {
                forgetPassword()
            }
            is ForgetPasswordEvent.ErrorDismissed -> {
                _state.value = state.value.copy(error = null)
            }
            is ForgetPasswordEvent.SuccessDismissed -> {
                _state.value = state.value.copy(successMessage = null)
            }
        }
    }

    private fun forgetPassword() {
        val email = state.value.email
        if (email.isBlank()) {
            _state.value = state.value.copy(error = "Please enter a valid email")
            return
        }

        viewModelScope.launch {
            repository.forgetPassword(email).onEach { result ->
                when (result) {
                    is Resource.Success -> {
                        _state.value = state.value.copy(
                            isLoading = false,
                            successMessage = result.data?.message ?: "OTP sent successfully"
                        )
                    }
                    is Resource.Error -> {
                        val errorMessage = if (result.data?.error != null) {
                            val errorMap = result.data.error
                            if (errorMap.containsKey("email")) {
                                errorMap["email"].toString()
                            } else {
                                result.message ?: "An unexpected error occurred"
                            }
                        } else {
                            result.message ?: "An unexpected error occurred"
                        }

                        _state.value = state.value.copy(
                            isLoading = false,
                            error = errorMessage
                        )
                    }
                    is Resource.Loading -> {
                        _state.value = state.value.copy(isLoading = true, error = null)
                    }
                }
            }.launchIn(this)
        }
    }
}

data class ForgetPasswordState(
    val email: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val error: String? = null
)

sealed class ForgetPasswordEvent {
    data class EnteredEmail(val email: String) : ForgetPasswordEvent()
    object Submit : ForgetPasswordEvent()
    object ErrorDismissed : ForgetPasswordEvent()
    object SuccessDismissed : ForgetPasswordEvent()
}
