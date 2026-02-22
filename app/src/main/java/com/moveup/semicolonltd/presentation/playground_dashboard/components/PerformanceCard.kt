package com.moveup.semicolonltd.presentation.playground_dashboard.components

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PerformanceCard() {
    // Simulated values for the graph
    val gamesHosted = listOf(12000f, 13000f, 8000f, 15000f, 26000f, 21000f, 24000f)
    val totalRevenue = listOf(5000f, 13000f, 12000f, 21000f, 7000f, 25000f, 29000f)
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul")

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F1F1)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Games & Revenue Performance", fontWeight = FontWeight.Bold, color = Color(0xFF007AFF))
            
            Row(modifier = Modifier.padding(vertical = 12.dp)) {
                LegendItem(Color(0xFF007AFF), "Games Hosted")
                Spacer(modifier = Modifier.width(16.dp))
                LegendItem(Color(0xFFFFC107), "Total Revenue")
            }

            PerformanceChart(gamesHosted, totalRevenue)
            
            Row(modifier = Modifier.fillMaxWidth().padding(start = 30.dp, top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                months.forEach { Text(it, fontSize = 11.sp, color = Color.Gray) }
            }
        }
    }
}

@Composable
fun PerformanceChart(games: List<Float>, revenue: List<Float>) {
    Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
        val width = size.width
        val height = size.height
        val maxVal = 30000f
        val xStep = (width - 60f) / (games.size - 1)

        // Draw Y-Axis Labels
        val labels = listOf("0", "10K", "20K", "30K")
        labels.forEachIndexed { i, text ->
            val yPos = height - (i * (height / 3))
            drawContext.canvas.nativeCanvas.drawText(
                text, 0f, yPos, Paint().apply { color = android.graphics.Color.GRAY; textSize = 30f }
            )
        }

        // Mapping Data to Coordinates
        fun List<Float>.toPoints() = mapIndexed { i, v -> Offset(60f + i * xStep, height - (v / maxVal) * height) }

        // Draw Smooth Blue Line
        drawSmoothCurve(this, games.toPoints(), Color(0xFF007AFF), isDashed = false)
        // Draw Smooth Yellow Dashed Line
        drawSmoothCurve(this, revenue.toPoints(), Color(0xFFFFC107), isDashed = true)
    }
}

fun drawSmoothCurve(scope: androidx.compose.ui.graphics.drawscope.DrawScope, points: List<Offset>, color: Color, isDashed: Boolean) {
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 0 until points.size - 1) {
            val p0 = points[i]; val p1 = points[i+1]
            cubicTo(p0.x + (p1.x - p0.x) / 2, p0.y, p0.x + (p1.x - p0.x) / 2, p1.y, p1.x, p1.y)
        }
    }
    scope.drawPath(
        path = path, color = color,
        style = Stroke(width = 5f, pathEffect = if (isDashed) PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null, cap = StrokeCap.Round)
    )
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Text(" $label", fontSize = 12.sp, color = Color.Black)
    }
}
