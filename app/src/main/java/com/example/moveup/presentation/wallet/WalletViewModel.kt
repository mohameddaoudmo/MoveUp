package com.example.moveup.presentation.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.data.local.UserPreferencesManager
import com.example.moveup.data.remote.api.ApiService
import com.example.moveup.data.remote.dto.PaymentRequestDto
import com.example.moveup.data.remote.dto.PaymentSheetResponseDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val apiService: ApiService,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _paymentSheetState = MutableStateFlow<PaymentSheetState>(PaymentSheetState.Idle)
    val paymentSheetState: StateFlow<PaymentSheetState> = _paymentSheetState.asStateFlow()

    fun createPaymentSheet(amount: String) {
        viewModelScope.launch {
            _paymentSheetState.value = PaymentSheetState.Loading
            try {
                // Get auth token
                val token = userPreferencesManager.authToken.first()
                if (token.isNullOrEmpty()) {
                    _paymentSheetState.value = PaymentSheetState.Error("Authentication required. Please login.")
                    return@launch
                }
                
                // Format token with Bearer prefix
                val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
                
                // Call API with token
                val response = apiService.createPaymentSheet(formattedToken, PaymentRequestDto(amount))
                _paymentSheetState.value = PaymentSheetState.Success(response)
            } catch (e: Exception) {
                _paymentSheetState.value = PaymentSheetState.Error(e.message ?: "Failed to initialize payment")
            }
        }
    }

    fun resetPaymentState() {
        _paymentSheetState.value = PaymentSheetState.Idle
    }
}

sealed class PaymentSheetState {
    object Idle : PaymentSheetState()
    object Loading : PaymentSheetState()
    data class Success(val data: PaymentSheetResponseDto) : PaymentSheetState()
    data class Error(val message: String) : PaymentSheetState()
}
