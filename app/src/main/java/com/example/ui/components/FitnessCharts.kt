package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class DayCalorieStat(
    val dayLabel: String,
    val date: String,
    val calories: Int,
    val burnedCalories: Int = 0
)

data class WeightDataPoint(
    val dateLabel: String,
    val weightKg: Double
)

@Composable
fun WeeklyCalorieBarChart(
    stats: List<DayCalorieStat>,
    calorieGoal: Int,
    modifier: Modifier = Modifier
) {
    var selectedDay by remember { mutableStateOf<DayCalorieStat?>(null) }
    val maxCalorie = (stats.maxOfOrNull { maxOf(it.calories, it.burnedCalories) } ?: calorieGoal).coerceAtLeast(calorieGoal + 500)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Calorie Intake Trends",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Past 7 days vs Target (${calorieGoal} kcal)",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8))
                    )
                }

                // Legend
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF00E676)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Food", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)))
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFF9100)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Burn", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Selected Day Info Banner
            if (selectedDay != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${selectedDay!!.date} (${selectedDay!!.dayLabel}): ${selectedDay!!.calories} kcal food | ${selectedDay!!.burnedCalories} kcal burned",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF00E5FF)
                        )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Interactive Chart Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                    val width = size.width
                    val height = size.height - 24.dp.toPx() // leave space for bottom axis
                    val count = stats.size.coerceAtLeast(1)
                    val barWidth = 24.dp.toPx()
                    val step = width / count

                    // Draw dashed target goal line
                    val goalY = height - (calorieGoal.toFloat() / maxCalorie.toFloat() * height)
                    drawLine(
                        color = Color(0xFF64748B),
                        start = Offset(0f, goalY),
                        end = Offset(width, goalY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )

                    // Draw bars for each day
                    stats.forEachIndexed { index, stat ->
                        val centerX = step * index + step / 2f
                        val foodRatio = (stat.calories.toFloat() / maxCalorie.toFloat()).coerceIn(0f, 1f)
                        val burnRatio = (stat.burnedCalories.toFloat() / maxCalorie.toFloat()).coerceIn(0f, 1f)

                        val foodBarHeight = foodRatio * height
                        val burnBarHeight = burnRatio * height

                        // Food bar
                        if (foodBarHeight > 0f) {
                            val barLeft = centerX - barWidth / 2f
                            val barTop = height - foodBarHeight
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF00E676), Color(0xFF00E5FF))
                                ),
                                topLeft = Offset(barLeft, barTop),
                                size = Size(barWidth / 2f - 1.dp.toPx(), foodBarHeight),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }

                        // Burn bar
                        if (burnBarHeight > 0f) {
                            val barLeft = centerX
                            val barTop = height - burnBarHeight
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFF9100), Color(0xFFFF5252))
                                ),
                                topLeft = Offset(barLeft, barTop),
                                size = Size(barWidth / 2f - 1.dp.toPx(), burnBarHeight),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }
                }

                // Day Labels Row below canvas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    stats.forEach { stat ->
                        Text(
                            text = stat.dayLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selectedDay?.date == stat.date) Color(0xFF00E676) else Color(0xFF94A3B8),
                                fontWeight = if (selectedDay?.date == stat.date) FontWeight.Bold else FontWeight.Normal
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    selectedDay = if (selectedDay?.date == stat.date) null else stat
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeightTrendLineChart(
    dataPoints: List<WeightDataPoint>,
    targetWeightKg: Double,
    modifier: Modifier = Modifier
) {
    if (dataPoints.isEmpty()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Weight Tracking Trend",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Log daily weight to visualize your progress curve towards ${targetWeightKg} kg target.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF94A3B8)
                    )
                )
            }
        }
        return
    }

    val minWeight = (dataPoints.minOf { it.weightKg }.coerceAtMost(targetWeightKg) - 2.0).coerceAtLeast(0.0)
    val maxWeight = (dataPoints.maxOf { it.weightKg }.coerceAtLeast(targetWeightKg) + 2.0)
    val weightRange = (maxWeight - minWeight).coerceAtLeast(1.0)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weight Trend",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Target: ${targetWeightKg} kg | Current: ${dataPoints.lastOrNull()?.weightKg ?: 0.0} kg",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF00E5FF))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                    val width = size.width
                    val height = size.height

                    // Draw target weight line
                    val targetY = height - (((targetWeightKg - minWeight) / weightRange).toFloat() * height)
                    drawLine(
                        color = Color(0xFF00E676).copy(alpha = 0.7f),
                        start = Offset(0f, targetY),
                        end = Offset(width, targetY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                    )

                    if (dataPoints.size >= 2) {
                        val stepX = width / (dataPoints.size - 1)
                        val linePath = Path()
                        val fillPath = Path()

                        val firstX = 0f
                        val firstY = height - (((dataPoints.first().weightKg - minWeight) / weightRange).toFloat() * height)
                        linePath.moveTo(firstX, firstY)
                        fillPath.moveTo(firstX, height)
                        fillPath.lineTo(firstX, firstY)

                        dataPoints.forEachIndexed { i, pt ->
                            val x = stepX * i
                            val y = height - (((pt.weightKg - minWeight) / weightRange).toFloat() * height)
                            if (i > 0) {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }

                        fillPath.lineTo(width, height)
                        fillPath.close()

                        // Gradient Area Fill
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF00E5FF).copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            )
                        )

                        // Line
                        drawPath(
                            path = linePath,
                            color = Color(0xFF00E5FF),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Data Points
                        dataPoints.forEachIndexed { i, pt ->
                            val x = stepX * i
                            val y = height - (((pt.weightKg - minWeight) / weightRange).toFloat() * height)
                            drawCircle(
                                color = Color(0xFF00E5FF),
                                radius = 4.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }

                // Date points labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dataPoints.take(5).forEach { pt ->
                        Text(
                            text = pt.dateLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
                        )
                    }
                }
            }
        }
    }
}
