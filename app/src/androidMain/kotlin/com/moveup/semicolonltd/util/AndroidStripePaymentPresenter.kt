package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet

class AndroidStripePaymentPresenter(
    private val paymentSheet: PaymentSheet,
    private val context: android.content.Context
) : StripePaymentPresenter {
    override fun present(
        publishableKey: String,
        paymentIntentClientSecret: String,
        customerId: String?,
        ephemeralKeySecret: String?,
        merchantDisplayName: String,
        currencyCode: String
    ) {
        PaymentConfiguration.init(context, publishableKey)

        val customerConfig = customerId?.let { cid ->
            ephemeralKeySecret?.let { eks ->
                PaymentSheet.CustomerConfiguration(
                    id = cid,
                    ephemeralKeySecret = eks
                )
            }
        }

        val configuration = PaymentSheet.Configuration(
            merchantDisplayName = merchantDisplayName,
            customer = customerConfig,
            allowsDelayedPaymentMethods = true,
            googlePay = PaymentSheet.GooglePayConfiguration(
                environment = PaymentSheet.GooglePayConfiguration.Environment.Test,
                countryCode = when (currencyCode.uppercase()) {
                    "EGP" -> "EG"
                    "GBP" -> "GB"
                    "EUR" -> "FR"
                    else -> "US"
                },
                currencyCode = currencyCode
            )
        )

        paymentSheet.presentWithPaymentIntent(
            paymentIntentClientSecret = paymentIntentClientSecret,
            configuration = configuration
        )
    }
}

@Composable
actual fun rememberStripePaymentPresenter(
    onSuccess: () -> Unit,
    onCancelled: () -> Unit,
    onError: (String) -> Unit
): StripePaymentPresenter {
    val context = LocalContext.current
    val paymentSheet = rememberPaymentSheet { result ->
        when (result) {
            is PaymentSheetResult.Completed -> onSuccess()
            is PaymentSheetResult.Canceled -> onCancelled()
            is PaymentSheetResult.Failed -> onError(result.error.message ?: "Payment failed")
        }
    }
    return AndroidStripePaymentPresenter(paymentSheet, context)
}
