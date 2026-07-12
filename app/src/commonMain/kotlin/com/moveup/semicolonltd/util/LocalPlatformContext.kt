package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

expect abstract class PlatformContext

object LocalPlatformContext {
    val current: PlatformContext
        @Composable
        get() = getPlatformContext()
}

@Composable
expect fun getPlatformContext(): PlatformContext
