package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit

expect val Int.sdp: Dp
    @Composable get

expect val Int.textSdp: TextUnit
    @Composable get
