package com.moveup.semicolonltd.presentation.playground_dashboard.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PerformanceCard() {
    // Simulated values for the graph
    val gamesHosted = listOf(12000f, 13000f, 8000f, 15000f, 26000f, 21000f, 24000f, 22000f, 28000f, 25000f, 30000f, 32000f)
    val totalRevenue = listOf(5000f, 13000f, 12000f, 21000f, 7000f, 25000f, 29000f, 21000f, 19000f, 27000f, 31000f, 33000f)
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    val scrollState = rememberScrollState()
    val textMeasurer = rememberTextMeasurer()
    var isLineChart by remember { mutableStateOf(true) }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F1F1)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header with Title and Toggle Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Games & Revenue Performance", fontWeight = FontWeight.Bold, color = Color(0xFF007AFF), fontSize = 14.sp)
                
                // Custom Toggle Switch
                Row(
                    modifier = Modifier
                        .border(1.dp, Color(0xFFE5E5EA), RoundedCornerShape(8.dp))
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Bar Chart Button
                    Box(
                        modifier = Modifier
                            .size(32.dp, 28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (!isLineChart) Color(0xFF007AFF) else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { isLineChart = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Bar Chart",
                            tint = if (!isLineChart) Color.White else Color(0xFF007AFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    // Line Chart Button
                    Box(
                        modifier = Modifier
                            .size(32.dp, 28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isLineChart) Color(0xFF007AFF) else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { isLineChart = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = "Line Chart",
                            tint = if (isLineChart) Color.White else Color(0xFF007AFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            
            Row(modifier = Modifier.padding(vertical = 12.dp)) {
                LegendItem(Color(0xFF007AFF), "Games Hosted")
                Spacer(modifier = Modifier.width(16.dp))
                LegendItem(Color(0xFFFFC107), "Total Revenue")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                // 1. Fixed Y-Axis Labels
                Canvas(
                    modifier = Modifier
                        .width(35.dp)
                        .fillMaxHeight()
                        .padding(bottom = 25.dp)
                ) {
                    val height = size.height
                    val labels = listOf("0", "10K", "20K", "30K")
                    labels.forEachIndexed { i, text ->
                        val yPos = height - (i * (height / 3))
                        drawText(
                            textMeasurer = textMeasurer,
                            text = text,
                            style = TextStyle(color = Color.Gray, fontSize = 10.sp),
                            topLeft = Offset(0f, yPos - 8.dp.toPx())
                        )
                    }
                }

                // 2. Scrollable Chart Content with Crossfade
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .horizontalScroll(scrollState)
                ) {
                    val totalWidth = (months.size * 60).dp
                    
                    Crossfade(targetState = isLineChart, label = "ChartTransition") { lineMode ->
                        Canvas(modifier = Modifier.width(totalWidth).fillMaxHeight()) {
                            val width = size.width
                            val height = size.height
                            val plotHeight = height - 25.dp.toPx()
                            val maxVal = 35000f
                            val xStep = width / (months.size - 1)

                            // Draw X-Axis Labels
                            months.forEachIndexed { i, text ->
                                val xPos = i * xStep
                                drawText(
                                    textMeasurer = textMeasurer,
                                    text = text,
                                    style = TextStyle(color = Color.Gray, fontSize = 10.sp),
                                    topLeft = Offset(xPos - 10.dp.toPx(), plotHeight + 5.dp.toPx())
                                )
                            }

                            // Mapping Data to Coordinates
                            fun List<Float>.toPoints() = mapIndexed { i, v -> 
                                Offset(i * xStep, plotHeight - (v / maxVal) * plotHeight) 
                            }

                            val gamesPoints = gamesHosted.toPoints()
                            val revenuePoints = totalRevenue.toPoints()

                            if (lineMode) {
                                // Draw Smooth Blue Line
                                drawSmoothCurve(this, gamesPoints, Color(0xFF007AFF), isDashed = false)
                                // Draw Smooth Yellow Dashed Line
                                drawSmoothCurve(this, revenuePoints, Color(0xFFFFC107), isDashed = true)
                            } else {
                                // Draw Bar Chart
                                val barWidth = 15.dp.toPx()
                                val spacing = 4.dp.toPx()
                                
                                gamesHosted.forEachIndexed { i, v ->
                                    val xPos = i * xStep
                                    // Games Hosted Bar (Left)
                                    drawRoundRect(
                                        color = Color(0xFF007AFF),
                                        topLeft = Offset(xPos - barWidth - spacing/2, plotHeight - (v / maxVal) * plotHeight),
                                        size = Size(barWidth, (v / maxVal) * plotHeight),
                                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                    )
                                    // Revenue Bar (Right)
                                    val rv = totalRevenue[i]
                                    drawRoundRect(
                                        color = Color(0xFFFFC107),
                                        topLeft = Offset(xPos + spacing/2, plotHeight - (rv / maxVal) * plotHeight),
                                        size = Size(barWidth, (rv / maxVal) * plotHeight),
                                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            // 3. Scroll Indicator (Blue line and arrow)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(Color(0xFF007AFF))
                )
                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = Color(0xFF007AFF),
                    modifier = Modifier.size(12.dp).graphicsLayer { scaleX = if (isRtl) -1f else 1f }
                )
            }
        }
    }
}

fun drawSmoothCurve(scope: androidx.compose.ui.graphics.drawscope.DrawScope, points: List<Offset>, color: Color, isDashed: Boolean) {
    if (points.isEmpty()) return
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 0 until points.size - 1) {
            val p0 = points[i]; val p1 = points[i+1]
            cubicTo(p0.x + (p1.x - p0.x) / 2, p0.y, p0.x + (p1.x - p0.x) / 2, p1.y, p1.x, p1.y)
        }
    }
    scope.drawPath(
        path = path, color = color,
        style = Stroke(width = 5f, pathEffect = if (isDashed) PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f) else null, cap = StrokeCap.Round)
    )
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Text(" $label", fontSize = 12.sp, color = Color.Black)
    }
}
