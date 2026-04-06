package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.domain.model.WalletTransaction
import com.moveup.semicolonltd.domain.repository.Result
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    fun getWalletTransactions(page: Int = 1): Flow<Result<List<WalletTransaction>>>
    fun getWalletBalance(): Flow<Result<com.moveup.semicolonltd.data.remote.dto.WalletBalanceResponseDto>>
    fun withdraw(amount: String): Flow<Result<com.moveup.semicolonltd.data.remote.dto.WithdrawResponseDto>>
    fun getConnectBalance(): Flow<Result<com.moveup.semicolonltd.data.remote.dto.ConnectBalanceResponseDto>>
}
