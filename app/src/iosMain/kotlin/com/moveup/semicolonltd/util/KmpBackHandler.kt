package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable

@Composable
actual fun KmpBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // No-op on iOS
}
