package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import platform.darwin.NSObject

actual abstract class PlatformContext : NSObject()

@Composable
actual fun getPlatformContext(): PlatformContext {
    return object : PlatformContext() {}
}
