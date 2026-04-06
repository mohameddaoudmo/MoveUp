package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.WalletTransactionDto
import com.moveup.semicolonltd.domain.model.WalletTransaction
import com.moveup.semicolonltd.domain.repository.WalletRepository
import com.moveup.semicolonltd.domain.repository.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val userPreferencesManager: UserPreferencesManager
) : WalletRepository {

    override fun getWalletTransactions(page: Int): Flow<Result<List<WalletTransaction>>> = flow {
        emit(Result.Loading)
        try {
            val token = userPreferencesManager.authToken.first() ?: throw Exception("No authentication token found")
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"

            val response = apiService.getWalletTransactions(formattedToken, page = page)

            if (response.status == 200) {
                val transactions = response.data.transactions.map { it.toDomain() }
                emit(Result.Success(transactions))
            } else {
                emit(Result.Error(Exception(response.message)))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getWalletBalance(): Flow<Result<com.moveup.semicolonltd.data.remote.dto.WalletBalanceResponseDto>> = flow {
        // We don't have a loading state for balance in Result sealed class usually, distinct from Data? 
        // Actually Result has Loading.
        emit(Result.Loading)
        try {
            val token = userPreferencesManager.authToken.first() ?: throw Exception("No authentication token found")
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            
            val response = apiService.getWalletBalance(formattedToken)
            
            if (response.status == 200) {
                 emit(Result.Success(response))
            } else {
                 emit(Result.Error(Exception("Failed to fetch balance: ${response.message}")))
            }

        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun withdraw(amount: String): Flow<Result<com.moveup.semicolonltd.data.remote.dto.WithdrawResponseDto>> = flow {
        emit(Result.Loading)
        try {
            val token = userPreferencesManager.authToken.first() ?: throw Exception("No authentication token found")
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            
            val response = apiService.withdraw(formattedToken, com.moveup.semicolonltd.data.remote.dto.WithdrawRequestDto(amount))
            
            if (response.status == 200) {
                emit(Result.Success(response))
            } else {
                emit(Result.Error(Exception(response.message)))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getConnectBalance(): Flow<Result<com.moveup.semicolonltd.data.remote.dto.ConnectBalanceResponseDto>> = flow {
        emit(Result.Loading)
        try {
            val token = userPreferencesManager.authToken.first() ?: throw Exception("No authentication token found")
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            
            val response = apiService.getConnectBalance(formattedToken)
            
            if (response.status == 200) {
                emit(Result.Success(response))
            } else {
                emit(Result.Error(Exception(response.message)))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    private fun WalletTransactionDto.toDomain(): WalletTransaction {
        // The API sends credit_palyer (server typo) for incoming money and debit_player for outgoing
        val credit = creditPlayer?.toDoubleOrNull() ?: 0.0
        val debit  = debitPlayer?.toDoubleOrNull()  ?: 0.0
        // Show whichever side is non-zero as the amount
        val amount = if (credit > 0) credit.toBigDecimal().stripTrailingZeros().toPlainString()
                     else debit.toBigDecimal().stripTrailingZeros().toPlainString()

        return WalletTransaction(
            id          = id,
            amount      = amount,
            currency    = currency.orEmpty(),
            type        = type.orEmpty(),
            description = description.orEmpty(),
            date        = createdAtHuman ?: date.orEmpty(),
            status      = status.orEmpty(),
            isCredit    = credit > 0
        )
    }
}
