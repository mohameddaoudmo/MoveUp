package com.moveup.semicolonltd.presentation.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.PaymentRequestDto
import com.moveup.semicolonltd.data.remote.dto.PaymentSheetResponseDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.moveup.semicolonltd.domain.model.WalletTransaction
import com.moveup.semicolonltd.domain.repository.WalletRepository
import com.moveup.semicolonltd.domain.repository.Result

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val apiService: ApiService,
    private val userPreferencesManager: UserPreferencesManager,
    private val walletRepository: WalletRepository
) : ViewModel() {

    private val _paymentSheetState = MutableStateFlow<PaymentSheetState>(PaymentSheetState.Idle)
    val paymentSheetState: StateFlow<PaymentSheetState> = _paymentSheetState.asStateFlow()

    private val _transactionsState = MutableStateFlow<TransactionHistoryState>(TransactionHistoryState.Idle)
    val transactionsState: StateFlow<TransactionHistoryState> = _transactionsState.asStateFlow()

    private val _balanceState = MutableStateFlow<WalletBalanceState>(WalletBalanceState.Idle)
    val balanceState: StateFlow<WalletBalanceState> = _balanceState.asStateFlow()

    init {
        loadTransactions()
        loadBalance()
    }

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
                
                if (response.status == 200) {
                    _paymentSheetState.value = PaymentSheetState.Success(response)
                } else {
                    _paymentSheetState.value = PaymentSheetState.Error(response.message ?: "Failed to initialize payment")
                }
            } catch (e: Exception) {
                _paymentSheetState.value = PaymentSheetState.Error(e.message ?: "Failed to initialize payment")
            }
        }
    }

    fun loadTransactions() = viewModelScope.launch {
            walletRepository.getWalletTransactions().collect { result ->
                when (result) {
                    is Result.Loading -> _transactionsState.value = TransactionHistoryState.Loading
                    is Result.Success -> _transactionsState.value = TransactionHistoryState.Success(result.data)
                    is Result.Error -> _transactionsState.value = TransactionHistoryState.Error(result.exception.message ?: "Failed to load transactions")
                }
            }
        }



    fun loadBalance() = viewModelScope.launch {
            walletRepository.getWalletBalance().collect { result ->
                when (result) {
                    is Result.Loading -> _balanceState.value = WalletBalanceState.Loading
                    is Result.Success -> _balanceState.value = WalletBalanceState.Success(result.data)
                    is Result.Error -> _balanceState.value = WalletBalanceState.Error(result.exception.message ?: "Failed to load balance")
                }
            }
        }

    fun resetPaymentState() {
        _paymentSheetState.value = PaymentSheetState.Idle
    }

    private val _withdrawState = MutableStateFlow<WithdrawState>(WithdrawState.Idle)
    val withdrawState: StateFlow<WithdrawState> = _withdrawState.asStateFlow()

    fun withdraw(amount: String) {
        viewModelScope.launch {
            walletRepository.withdraw(amount).collect { result ->
                when (result) {
                    is Result.Loading -> _withdrawState.value = WithdrawState.Loading
                    is Result.Success -> {
                        _withdrawState.value = WithdrawState.Success(result.data)
                        loadBalance() // Refresh balance after withdraw
                        loadTransactions() // Refresh transactions
                    }
                    is Result.Error -> _withdrawState.value = WithdrawState.Error(result.exception.message ?: "Failed to withdraw")
                }
            }
        }
    }

    fun resetWithdrawState() {
        _withdrawState.value = WithdrawState.Idle
    }

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            // Load both balance and transactions concurrently
            val balanceJob = loadBalance()
            val transactionsJob = loadTransactions()
            // Wait for both to complete
            balanceJob.join()
            transactionsJob.join()
            _isRefreshing.value = false
        }
    }
}

sealed class PaymentSheetState {
    object Idle : PaymentSheetState()
    object Loading : PaymentSheetState()
    data class Success(val data: PaymentSheetResponseDto) : PaymentSheetState()
    data class Error(val message: String) : PaymentSheetState()
}

sealed class TransactionHistoryState {
    object Idle : TransactionHistoryState()
    object Loading : TransactionHistoryState()
    data class Success(val transactions: List<WalletTransaction>) : TransactionHistoryState()
    data class Error(val message: String) : TransactionHistoryState()
}

sealed class WalletBalanceState {
    object Idle : WalletBalanceState()
    object Loading : WalletBalanceState()
    data class Success(val data: com.moveup.semicolonltd.data.remote.dto.WalletBalanceResponseDto) : WalletBalanceState()
    data class Error(val message: String) : WalletBalanceState()
}

sealed class WithdrawState {
    object Idle : WithdrawState()
    object Loading : WithdrawState()
    data class Success(val data: com.moveup.semicolonltd.data.remote.dto.WithdrawResponseDto) : WithdrawState()
    data class Error(val message: String) : WithdrawState()
}
