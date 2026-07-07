package com.moveup.semicolonltd.presentation.map

import androidx.compose.runtime.Composable

@Composable
expect fun MapScreen(
    onBackClick: () -> Unit,
    onLocationSelected: (String) -> Unit
)
