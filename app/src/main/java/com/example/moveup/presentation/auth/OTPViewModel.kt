package com.example.moveup.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.core.util.Resource
import com.example.moveup.data.local.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OTPViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val userRepository: com.example.moveup.domain.repository.UserRepository
) : ViewModel() {

    private val _email = MutableStateFlow("")
    private val _otpCode = MutableStateFlow("")
    
    private val _verificationState = MutableStateFlow<Resource<Unit>?>(null)
    val verificationState: StateFlow<Resource<Unit>?> = _verificationState.asStateFlow()
    
    private val _resendOtpState = MutableStateFlow<Resource<String>?>(null)
    val resendOtpState: StateFlow<Resource<String>?> = _resendOtpState.asStateFlow()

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

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _verificationState.value = Resource.Loading()
            userRepository.verifyOtp(email, otp).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _verificationState.value = Resource.Success(Unit)
                    }
                    is Resource.Error -> {
                        _verificationState.value = Resource.Error(result.message ?: "Unknown error")
                    }
                    is Resource.Loading -> {
                        _verificationState.value = Resource.Loading()
                    }
                }
            }
        }
    }
    
    fun resendOtp(email: String) {
        viewModelScope.launch {
            userRepository.resendOtp(email).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _resendOtpState.value = Resource.Success("OTP sent successfully")
                    }
                    is Resource.Error -> {
                        _resendOtpState.value = Resource.Error(result.message ?: "Failed to resend OTP")
                    }
                    is Resource.Loading -> {
                        _resendOtpState.value = Resource.Loading()
                    }
                }
            }
        }
    }
    
    fun resetResendState() {
        _resendOtpState.value = null
    }
    
    fun resetVerificationState() {
        _verificationState.value = null
    }
}
