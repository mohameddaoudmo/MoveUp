package com.moveup.semicolonltd.domain.model

data class WalletTransaction(
    val id: Int,
    val amount: String,
    val currency: String,
    val type: String, // "deposit", "refund", etc.
    val description: String,
    val balanceAfter: String,
    val date: String,
    val status: String
)
