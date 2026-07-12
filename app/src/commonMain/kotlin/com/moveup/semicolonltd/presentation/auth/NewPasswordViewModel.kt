package com.moveup.semicolonltd.presentation.auth

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.repository.UserRepository
import org.koin.android.annotation.KoinViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@KoinViewModel
class NewPasswordViewModel constructor(
    private val repository: UserRepository
) : ViewModel() {

    private var email: String = ""
    private var otp: String = ""

    fun init(email: String, otp: String) {
        this.email = email
        this.otp = otp
    }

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
                         val errorMap = result.data?.error
                         var passwordErrorMsg: String? = null
                         var generalErrorMsg = result.data?.message ?: result.message ?: "An unexpected error occurred"

                         if (errorMap != null) {
                             val passwordErrors = errorMap["password"]
                             if (passwordErrors is JsonArray && passwordErrors.isNotEmpty()) {
                                 passwordErrorMsg = passwordErrors[0].jsonPrimitive.content
                             } else if (passwordErrors is JsonPrimitive) {
                                 passwordErrorMsg = passwordErrors.content
                             }
                             
                             // If we have a specific password error, we can also show it in the general error or keep general as is
                             if (passwordErrorMsg != null) {
                                  // Optionally update general message or keep it as "Validation Error" from repo
                                  // Let's append or just use the specific one if the general one is generic
                                  if (generalErrorMsg == "Validation Error" || generalErrorMsg == "fail") {
                                      generalErrorMsg = passwordErrorMsg
                                  }
                             } else {
                                  // Try to find ANY error message in the map 
                                 val firstError = errorMap.values.firstOrNull()
                                 if (firstError is JsonArray && firstError.isNotEmpty()) {
                                     generalErrorMsg = firstError[0].jsonPrimitive.content
                                 } else if (firstError is JsonPrimitive) {
                                     generalErrorMsg = firstError.content
                                 }
                             }
                         }
                        
                        _state.value = state.value.copy(
                            isLoading = false,
                            error = generalErrorMsg,
                            passwordError = passwordErrorMsg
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
