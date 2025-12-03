package com.example.moveup.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OTPViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _otpCode = MutableStateFlow("")
    val otpCode: StateFlow<String> = _otpCode.asStateFlow()

    init {
        // Load saved OTP data
        viewModelScope.launch {
            userPreferencesManager.otpEmail.collect { _email.value = it }
        }
        viewModelScope.launch {
            userPreferencesManager.otpCode.collect { _otpCode.value = it }
        }
    }

    fun saveEmail(email: String) {
        _email.value = email
        viewModelScope.launch {
            userPreferencesManager.saveOTPEmail(email)
        }
    }

    fun saveOTP(code: String) {
        _otpCode.value = code
        viewModelScope.launch {
            userPreferencesManager.saveOTPCode(code)
        }
    }
}
