package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

actual typealias PlatformContext = android.content.Context

@Composable
actual fun getPlatformContext(): PlatformContext {
    return LocalContext.current
}
