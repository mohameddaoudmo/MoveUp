package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable

interface StripePaymentPresenter {
    fun present(
        publishableKey: String,
        paymentIntentClientSecret: String,
        customerId: String?,
        ephemeralKeySecret: String?,
        merchantDisplayName: String,
        currencyCode: String
    )
}

@Composable
expect fun rememberStripePaymentPresenter(
    onSuccess: () -> Unit,
    onCancelled: () -> Unit,
    onError: (String) -> Unit
): StripePaymentPresenter
