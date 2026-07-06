package com.moveup.semicolonltd.util

import android.app.Activity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat

actual fun setKmpStatusBarColor(context: PlatformContext, color: Color) {
    val window = (context as? Activity)?.window ?: return
    window.statusBarColor = color.toArgb()
}

actual fun setKmpStatusBarTextColor(context: PlatformContext, isDark: Boolean) {
    val window = (context as? Activity)?.window ?: return
    WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !isDark
}

actual fun setKmpStatusBarTransparentColor(context: PlatformContext) {
    val window = (context as? Activity)?.window ?: return
    window.statusBarColor = android.graphics.Color.TRANSPARENT
}
