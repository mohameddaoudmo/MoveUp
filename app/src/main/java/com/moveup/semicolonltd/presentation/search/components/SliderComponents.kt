package com.moveup.semicolonltd.presentation.search.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SliderThumb(color: Color) {
    Box(
        modifier = Modifier
            .size(28.dp) // Size of the thumb
            .shadow(2.dp, CircleShape) // Slight shadow like in image
            .background(Color.White, CircleShape)
            .border(4.dp, color, CircleShape) // Thick blue border
    )
}
