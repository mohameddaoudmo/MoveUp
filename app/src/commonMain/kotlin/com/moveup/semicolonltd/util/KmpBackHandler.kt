package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable

@Composable
expect fun KmpBackHandler(enabled: Boolean = true, onBack: () -> Unit)
