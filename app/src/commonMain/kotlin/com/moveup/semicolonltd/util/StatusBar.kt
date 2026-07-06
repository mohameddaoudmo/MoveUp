package com.moveup.semicolonltd.util

import androidx.compose.ui.graphics.Color

expect fun setKmpStatusBarColor(context: PlatformContext, color: Color)
expect fun setKmpStatusBarTextColor(context: PlatformContext, isDark: Boolean)
expect fun setKmpStatusBarTransparentColor(context: PlatformContext)
