package com.moveup.semicolonltd.presentation.auth

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Path

fun TooltipShape(): Shape {
    return GenericShape { size, _ ->
        val arrowWidth = 20f
        val arrowHeight = 15f
        val cornerRadius = 20f
        
        // Draw a rounded rectangle with a triangle on top center
        this.moveTo(size.width / 2 - arrowWidth / 2, arrowHeight)
        this.lineTo(size.width / 2, 0f)
        this.lineTo(size.width / 2 + arrowWidth / 2, arrowHeight)
        this.lineTo(size.width - cornerRadius, arrowHeight)
        this.arcTo(Rect(size.width - cornerRadius * 2, arrowHeight, size.width, arrowHeight + cornerRadius * 2), 270f, 90f, false)
        this.lineTo(size.width, size.height - cornerRadius)
        this.arcTo(Rect(size.width - cornerRadius * 2, size.height - cornerRadius * 2, size.width, size.height), 0f, 90f, false)
        this.lineTo(cornerRadius, size.height)
        this.arcTo(Rect(0f, size.height - cornerRadius * 2, cornerRadius * 2, size.height), 90f, 90f, false)
        this.lineTo(0f, arrowHeight + cornerRadius)
        this.arcTo(Rect(0f, arrowHeight, cornerRadius * 2, arrowHeight + cornerRadius * 2), 180f, 90f, false)
        this.close()
    }
}
