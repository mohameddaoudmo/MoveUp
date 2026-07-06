package com.moveup.semicolonltd.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

actual abstract class PlatformContext : Context()

@Composable
actual fun getPlatformContext(): PlatformContext {
    return LocalContext.current as PlatformContext
}
