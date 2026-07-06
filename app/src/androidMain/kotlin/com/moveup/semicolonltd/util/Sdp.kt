package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

actual val Int.sdp: Dp
    @Composable get() {
        val resources = LocalContext.current.resources
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels / displayMetrics.density
        val ratio = screenWidth / 300f // 300 is typical standard width used in sdp
        return (this * ratio).dp
    }

actual val Int.textSdp: TextUnit
    @Composable get() {
        val resources = LocalContext.current.resources
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels / displayMetrics.density
        val ratio = screenWidth / 300f
        return (this * ratio).sp
    }
