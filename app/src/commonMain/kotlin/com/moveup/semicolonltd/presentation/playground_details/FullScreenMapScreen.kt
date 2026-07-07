package com.moveup.semicolonltd.presentation.playground_details

import androidx.compose.runtime.Composable

@Composable
expect fun FullScreenMapScreen(
    lat: String,
    lng: String,
    title: String,
    onBack: () -> Unit
)
