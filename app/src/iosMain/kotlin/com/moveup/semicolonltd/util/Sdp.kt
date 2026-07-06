package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

actual val Int.sdp: Dp
    @OptIn(ExperimentalComposeUiApi::class)
    @Composable get() {
        val windowInfo = LocalWindowInfo.current
        val screenWidth = windowInfo.containerSize.width
        val ratio = screenWidth / 300f
        return (this * ratio).dp
    }

actual val Int.textSdp: TextUnit
    @OptIn(ExperimentalComposeUiApi::class)
    @Composable get() {
        val windowInfo = LocalWindowInfo.current
        val screenWidth = windowInfo.containerSize.width
        val ratio = screenWidth / 300f
        return (this * ratio).sp
    }
