package com.example.moveup.domain.repository

import com.example.moveup.domain.model.WalletTransaction
import com.example.moveup.domain.repository.Result
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    fun getWalletTransactions(page: Int = 1): Flow<Result<List<WalletTransaction>>>
    fun getWalletBalance(): Flow<Result<com.example.moveup.data.remote.dto.WalletBalanceResponseDto>>
    fun withdraw(amount: String): Flow<Result<com.example.moveup.data.remote.dto.WithdrawResponseDto>>
}
