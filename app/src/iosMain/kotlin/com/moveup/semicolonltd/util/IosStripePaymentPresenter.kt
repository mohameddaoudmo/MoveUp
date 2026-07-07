package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable

class IosStripePaymentPresenter(
    private val onSuccess: () -> Unit
) : StripePaymentPresenter {
    override fun present(
        publishableKey: String,
        paymentIntentClientSecret: String,
        customerId: String?,
        ephemeralKeySecret: String?,
        merchantDisplayName: String,
        currencyCode: String
    ) {
        // Stub/Mock on iOS: automatically complete with success
        println("IosStripePaymentPresenter: Mocking Stripe payment presentation on iOS")
        onSuccess()
    }
}

@Composable
actual fun rememberStripePaymentPresenter(
    onSuccess: () -> Unit,
    onCancelled: () -> Unit,
    onError: (String) -> Unit
): StripePaymentPresenter {
    return IosStripePaymentPresenter(onSuccess)
}
