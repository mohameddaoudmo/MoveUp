package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

actual abstract class PlatformContext

class IosPlatformContext : PlatformContext()

@Composable
actual fun getPlatformContext(): PlatformContext {
    return remember { IosPlatformContext() }
}
