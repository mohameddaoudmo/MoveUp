package com.moveup.semicolonltd.presentation.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.PaymentRequestDto
import com.moveup.semicolonltd.data.remote.dto.PaymentSheetResponseDto
import org.koin.android.annotation.KoinViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import com.moveup.semicolonltd.domain.model.WalletTransaction
import com.moveup.semicolonltd.domain.repository.WalletRepository
import com.moveup.semicolonltd.domain.repository.Result

import com.moveup.semicolonltd.domain.repository.SettingsRepository

@KoinViewModel
class WalletViewModel constructor(
    private val apiService: ApiService,
    private val userPreferencesManager: UserPreferencesManager,
    private val walletRepository: WalletRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _paymentSheetState = MutableStateFlow<PaymentSheetState>(PaymentSheetState.Idle)
    val paymentSheetState: StateFlow<PaymentSheetState> = _paymentSheetState.asStateFlow()

    private val _transactionsState = MutableStateFlow<TransactionHistoryState>(TransactionHistoryState.Idle)
    val transactionsState: StateFlow<TransactionHistoryState> = _transactionsState.asStateFlow()

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole: StateFlow<String?> = _userRole.asStateFlow()

    private val _balanceState = MutableStateFlow<WalletBalanceState>(WalletBalanceState.Idle)
    val balanceState: StateFlow<WalletBalanceState> = _balanceState.asStateFlow()

    private val _stripeConnectStatus = MutableStateFlow<StripeConnectStatusState>(StripeConnectStatusState.Loading)
    val stripeConnectStatus: StateFlow<StripeConnectStatusState> = _stripeConnectStatus.asStateFlow()

    private val _connectBalanceState = MutableStateFlow<ConnectBalanceState>(ConnectBalanceState.Idle)
    val connectBalanceState: StateFlow<ConnectBalanceState> = _connectBalanceState.asStateFlow()

    private val _refundFees = MutableStateFlow<String>("2.9%")
    val refundFees: StateFlow<String> = _refundFees.asStateFlow()

    private val _isGuest = MutableStateFlow(false)
    val isGuest: StateFlow<Boolean> = _isGuest.asStateFlow()

    init {
        checkGuestStatus()
        loadTransactions()
        loadBalance()
        loadStripeConnectStatus()
        loadUserRole()
        checkAndLoadConnectBalance()
        loadSettings()
    }

    private fun checkGuestStatus() {
        viewModelScope.launch {
            val token = userPreferencesManager.authToken.first()
            _isGuest.value = token.isNullOrEmpty()
        }
    }

    private fun loadSettings() {
        viewModelScope.launch {
            when (val result = settingsRepository.getSettings()) {
                is com.moveup.semicolonltd.core.util.Resource.Success -> {
                    val feesSetting = result.data?.data?.data?.find { it.key == "refund_fees" }
                    if (feesSetting != null && feesSetting.value != null) {
                        val rawValue = feesSetting.value.toString()
                        val doubleVal = rawValue.toDoubleOrNull()
                        if (doubleVal != null) {
                            val multiplied = doubleVal * 100
                            val percent = if (multiplied % 1.0 == 0.0) multiplied.toInt().toString() else multiplied.toString()
                            _refundFees.value = "$percent%"
                        } else {
                            _refundFees.value = rawValue
                        }
                    }
                }
                else -> {}
            }
        }
    }

    private fun checkAndLoadConnectBalance() {
        viewModelScope.launch {
            loadConnectBalance()
        }
    }

    fun loadConnectBalance() = viewModelScope.launch {
        walletRepository.getConnectBalance().collect { result ->
            when (result) {
                is Result.Loading -> _connectBalanceState.value = ConnectBalanceState.Loading
                is Result.Success -> _connectBalanceState.value = ConnectBalanceState.Success(result.data)
                is Result.Error -> _connectBalanceState.value = ConnectBalanceState.Error(result.exception.message ?: "Failed to load connect balance")
            }
        }
    }

    private fun loadUserRole() {
        viewModelScope.launch {
            userPreferencesManager.selectedRole.collect { role ->
                _userRole.value = role
            }
        }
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

    fun loadStripeConnectStatus() {
        viewModelScope.launch {
            _stripeConnectStatus.value = StripeConnectStatusState.Loading
            try {
                val token = userPreferencesManager.authToken.first()
                if (token.isNullOrEmpty()) {
                    _stripeConnectStatus.value = StripeConnectStatusState.Success(StripeStatus.NotConnected)
                    return@launch
                }
                val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
                val response = apiService.getStripeConnectStatus(formattedToken)
                val data = response.data
                val stripeStatus = when {
                    data == null -> StripeStatus.NotConnected
                    data.status == "active"
                            && data.chargesEnabled == true
                            && data.payoutsEnabled == true -> StripeStatus.Connected
                    !data.requirements.isNullOrEmpty() -> StripeStatus.Incomplete
                    data.status == "pending" -> StripeStatus.Pending
                    else -> StripeStatus.NotConnected
                }
                _stripeConnectStatus.value = StripeConnectStatusState.Success(stripeStatus)
            } catch (e: Exception) {
                _stripeConnectStatus.value = StripeConnectStatusState.Success(StripeStatus.NotConnected)
            }
        }
    }

    private val _stripeLoginUrl = MutableStateFlow<String?>(null)
    val stripeLoginUrl: StateFlow<String?> = _stripeLoginUrl.asStateFlow()

    fun fetchStripeLoginUrl() {
        if (_stripeLoginUrl.value == "") return // already loading
        viewModelScope.launch {
            _stripeLoginUrl.value = "" // loading sentinel
            try {
                val token = userPreferencesManager.authToken.first()
                if (token.isNullOrEmpty()) {
                    _stripeLoginUrl.value = "ERROR:Authentication required"
                    return@launch
                }
                val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
                
                val currentStatus = _stripeConnectStatus.value
                val response = if (currentStatus is StripeConnectStatusState.Success && (currentStatus.status == StripeStatus.Incomplete || currentStatus.status == StripeStatus.NotConnected)) {
                    apiService.getStripeOnboardingLink(formattedToken)
                } else {
                    apiService.getStripeLoginLink(formattedToken)
                }
                
                _stripeLoginUrl.value = response.data?.url ?: "ERROR:No URL returned"
            } catch (e: Exception) {
                _stripeLoginUrl.value = "ERROR:${e.message ?: "Failed to get login link"}"
            }
        }
    }

    fun clearStripeLoginUrl() {
        _stripeLoginUrl.value = null
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val balanceJob = loadBalance()
            val transactionsJob = loadTransactions()
            val connectBalanceJob = loadConnectBalance()
            
            loadStripeConnectStatus()
            balanceJob.join()
            transactionsJob.join()
            connectBalanceJob.join()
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

sealed class StripeConnectStatusState {
    object Loading : StripeConnectStatusState()
    data class Success(val status: StripeStatus) : StripeConnectStatusState()
}

sealed class ConnectBalanceState {
    object Idle : ConnectBalanceState()
    object Loading : ConnectBalanceState()
    data class Success(val data: com.moveup.semicolonltd.data.remote.dto.ConnectBalanceResponseDto) : ConnectBalanceState()
    data class Error(val message: String) : ConnectBalanceState()
}
