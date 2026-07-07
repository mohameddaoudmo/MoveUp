package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

actual class PlatformContext

@Composable
actual fun getPlatformContext(): PlatformContext {
    return remember { PlatformContext() }
}
