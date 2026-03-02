package com.moveup.semicolonltd.domain.model

data class WalletTransaction(
    val id: Int,
    val amount: String,       // derived: credit_palyer or debit_player from the API
    val currency: String,
    val type: String,         // "deposit", "payment", "wallet_refund", "match_refund"
    val description: String,
    val date: String,         // human-readable "X hours ago" or raw date
    val status: String,
    val isCredit: Boolean     // true = money coming in, false = money going out
)
