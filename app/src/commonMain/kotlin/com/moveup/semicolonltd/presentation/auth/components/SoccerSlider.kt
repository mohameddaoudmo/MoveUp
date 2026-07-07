package com.moveup.semicolonltd.presentation.auth.components

import androidx.compose.foundation.Canvas
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoccerSlider(
    value: Float,
    onValueChange: (Float) -> Unit
) {
    // Colors extracted from the image
    val activeTrackColor = Color(0xFF007AFF) // Bright Blue
    val inactiveTrackColor = Color(0xFFFDE68A) // Pale Yellow/Beige

    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = 1f..10f,
        modifier = Modifier.fillMaxWidth(),
        // Custom Thumb (The Soccer Ball)
        thumb = {
            Box(
                modifier = Modifier
                    .size(32.dp) // Size of the ball
                    .shadow(4.dp, CircleShape) // Shadow for 3D effect
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                // Ideally replace this with: 
                // Image(painter = painterResource( Res.drawable.soccer_ball), ...)
                // Custom Football Thumb
                Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Icon(
                        painter = painterResource( Res.drawable.football),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = Color.Unspecified
                    )
                    androidx.compose.material3.Text(
                        text = value.toInt().toString(),
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = Color.Black, // Assuming ball is white-ish, or adjust as needed
                        fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
                    )
                }
            }
        },
        // Custom Track (Blue vs Yellow)
        track = { sliderState ->
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp) // Thickness of the track
            ) {
                val cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                
                // 1. Draw the Inactive Track (Yellow Background)
                drawRoundRect(
                    color = inactiveTrackColor,
                    size = size,
                    cornerRadius = cornerRadius
                )

                // 2. Draw the Active Track (Blue Foreground)
                // Calculate width based on slider progress
                // sliderState.value is current value. valueRange is 1..10
                // fraction = (value - start) / (end - start)
                val fraction = (sliderState.value - 1f) / (10f - 1f)
                val activeWidth = size.width * fraction
                
                drawRoundRect(
                    color = activeTrackColor,
                    size = Size(width = activeWidth, height = size.height),
                    cornerRadius = cornerRadius
                )
            }
        },
        // Remove default interaction colors
        colors = SliderDefaults.colors(
            thumbColor = Color.Transparent,
            activeTrackColor = Color.Transparent,
            inactiveTrackColor = Color.Transparent
        )
    )
}

/**
 * A custom Canvas drawing to mimic a soccer ball.
 * Use this if you don't have a PNG/SVG asset handy.
 */
@Composable
fun DrawSoccerBall() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = size.minDimension / 2
        val center = Offset(size.width / 2, size.height / 2)

        // White background
        drawCircle(color = Color(0xFFEEEEEE), radius = radius)

        // Draw Pentagon (Black)
        val pentagonPath = Path()
        val pRadius = radius * 0.4f
        for (i in 0 until 5) {
            val angle = ((i * 72.0) - 90.0) * (kotlin.math.PI / 180.0) // Start from top
            val x = center.x + pRadius * kotlin.math.cos(angle).toFloat()
            val y = center.y + pRadius * kotlin.math.sin(angle).toFloat()
            if (i == 0) pentagonPath.moveTo(x, y) else pentagonPath.lineTo(x, y)
        }
        pentagonPath.close()
        
        drawPath(path = pentagonPath, color = Color(0xFF333333))

        // Draw connections to edges
        for (i in 0 until 5) {
            val angle = ((i * 72.0) - 90.0) * (kotlin.math.PI / 180.0)
            val startX = center.x + pRadius * kotlin.math.cos(angle).toFloat()
            val startY = center.y + pRadius * kotlin.math.sin(angle).toFloat()
            
            val endX = center.x + radius * kotlin.math.cos(angle).toFloat()
            val endY = center.y + radius * kotlin.math.sin(angle).toFloat()
            
            drawLine(
                color = Color(0xFF333333),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 3f
            )
        }
        
        // Add a slight gradient/shading overlay
        drawCircle(
            color = Color.Black.copy(alpha = 0.1f),
            radius = radius,
            style = Stroke(width = 2f)
        )
    }
}


