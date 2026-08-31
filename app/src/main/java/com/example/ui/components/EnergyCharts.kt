package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FloorTelemetry
import com.example.ui.theme.PolishBg
import com.example.ui.theme.PolishBlue
import com.example.ui.theme.PolishBorder
import com.example.ui.theme.PolishCoral
import com.example.ui.theme.PolishCritical
import com.example.ui.theme.PolishCriticalContainer
import com.example.ui.theme.PolishCriticalText
import com.example.ui.theme.PolishEmerald
import com.example.ui.theme.PolishEmeraldContainer
import com.example.ui.theme.PolishEmeraldText
import com.example.ui.theme.PolishNavy
import com.example.ui.theme.PolishPrimary
import com.example.ui.theme.PolishPrimaryContainer
import com.example.ui.theme.PolishSurface
import com.example.ui.theme.PolishSurfaceVariant
import com.example.ui.theme.PolishTextMuted
import com.example.ui.theme.PolishTextPrimary
import com.example.ui.theme.PolishTextSecondary
import com.example.ui.theme.PolishWarning
import kotlin.math.max

@Composable
fun ActualVsExpectedChart(
    telemetryList: List<FloorTelemetry>,
    modifier: Modifier = Modifier,
    title: String = "Actual vs Expected Energy Consumption (24h)"
) {
    if (telemetryList.isEmpty()) return

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val maxKwh = remember(telemetryList) {
        max(telemetryList.maxOfOrNull { max(it.actualKwh, it.expectedKwh) } ?: 200.0, 50.0) * 1.15
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ENERGY DISPERSION PROFILE",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextSecondary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = PolishTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Legend
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = PolishPrimary, label = "Actual")
                    LegendItem(color = PolishBlue, label = "Expected (ML)", isDashed = true)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Selected tooltip preview
            if (selectedIndex != null && selectedIndex!! in telemetryList.indices) {
                val item = telemetryList[selectedIndex!!]
                val diff = item.actualKwh - item.expectedKwh
                val isSpike = item.deviationPercent > 20.0

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (isSpike) PolishCriticalContainer else PolishSurfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Time: ${item.timeLabel} (${item.floorName.take(12)})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = PolishTextPrimary
                    )
                    Text(
                        text = "Actual: ${item.actualKwh} kWh | Exp: ${item.expectedKwh} kWh",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSpike) PolishCriticalText else PolishPrimary
                    )
                    Text(
                        text = "${if (diff >= 0) "+" else ""}${item.deviationPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSpike) PolishCritical else PolishEmerald
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Interactive Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(telemetryList) {
                            detectTapGestures { offset ->
                                val spacing = size.width / (telemetryList.size - 1).coerceAtLeast(1)
                                val index = ((offset.x + (spacing / 2)) / spacing).toInt()
                                selectedIndex = index.coerceIn(0, telemetryList.lastIndex)
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height
                    val pointsCount = telemetryList.size
                    if (pointsCount < 2) return@Canvas

                    val stepX = width / (pointsCount - 1)

                    // Draw subtle grid lines
                    val gridLines = 4
                    for (i in 0..gridLines) {
                        val y = height * (i.toFloat() / gridLines)
                        drawLine(
                            color = PolishBorder,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Build Paths
                    val actualPath = Path()
                    val actualFillPath = Path()
                    val expectedPath = Path()

                    telemetryList.forEachIndexed { index, data ->
                        val x = index * stepX
                        val actualY = height - ((data.actualKwh / maxKwh) * height).toFloat()
                        val expectedY = height - ((data.expectedKwh / maxKwh) * height).toFloat()

                        if (index == 0) {
                            actualPath.moveTo(x, actualY)
                            actualFillPath.moveTo(x, height)
                            actualFillPath.lineTo(x, actualY)
                            expectedPath.moveTo(x, expectedY)
                        } else {
                            actualPath.lineTo(x, actualY)
                            actualFillPath.lineTo(x, actualY)
                            expectedPath.lineTo(x, expectedY)
                        }
                    }

                    actualFillPath.lineTo((pointsCount - 1) * stepX, height)
                    actualFillPath.close()

                    // Fill gradient under actual curve
                    drawPath(
                        path = actualFillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                PolishPrimary.copy(alpha = 0.20f),
                                PolishPrimary.copy(alpha = 0.01f)
                            )
                        )
                    )

                    // Draw expected curve (dashed blue)
                    drawPath(
                        path = expectedPath,
                        color = PolishBlue,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                    )

                    // Draw actual curve (solid primary)
                    drawPath(
                        path = actualPath,
                        color = PolishPrimary,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Draw anomaly markers and scrub indicator
                    telemetryList.forEachIndexed { index, data ->
                        val x = index * stepX
                        val actualY = height - ((data.actualKwh / maxKwh) * height).toFloat()

                        // If anomaly > 25% deviation
                        if (data.deviationPercent >= 25.0) {
                            drawCircle(
                                color = PolishCritical,
                                radius = 5.5.dp.toPx(),
                                center = Offset(x, actualY)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.dp.toPx(),
                                center = Offset(x, actualY)
                            )
                        }

                        // Selected scrub point
                        if (selectedIndex == index) {
                            drawLine(
                                color = PolishNavy.copy(alpha = 0.5f),
                                start = Offset(x, 0f),
                                end = Offset(x, height),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            )
                            drawCircle(
                                color = PolishPrimary,
                                radius = 7.dp.toPx(),
                                center = Offset(x, actualY)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "00:00", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = PolishTextMuted)
                Text(text = "06:00", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = PolishTextMuted)
                Text(text = "12:00", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = PolishTextMuted)
                Text(text = "18:00", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = PolishTextMuted)
                Text(text = "23:00", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = PolishTextMuted)
            }
        }
    }
}

@Composable
fun FloorBreakdownBarChart(
    floorData: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    val maxVal = remember(floorData) { (floorData.maxOfOrNull { it.second } ?: 100.0) * 1.1 }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "FLOOR CONSUMPTION BREAKDOWN",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PolishTextSecondary,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Live Active Total Load (kWh/h)",
                style = MaterialTheme.typography.titleMedium,
                color = PolishTextPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            floorData.forEach { (floorName, kwh) ->
                val progress = (kwh / maxVal).toFloat().coerceIn(0f, 1f)
                val animatedProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(durationMillis = 600),
                    label = "floor_bar"
                )

                val isHigh = kwh > (maxVal * 0.75)
                val barColor = when {
                    floorName.contains("Floor 3") -> PolishCoral
                    isHigh -> PolishPrimary
                    else -> PolishEmerald
                }

                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = floorName,
                            style = MaterialTheme.typography.bodySmall,
                            color = PolishTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${kwh.toInt()} kWh",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (floorName.contains("Floor 3")) PolishCritical else PolishTextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(PolishSurfaceVariant, RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .fillMaxHeight()
                                .background(barColor, RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OccupancyHvacCorrelationCard(
    telemetryList: List<FloorTelemetry>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "CORRELATION INSIGHTS",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PolishTextSecondary,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Occupancy vs HVAC Power Correlation",
                style = MaterialTheme.typography.titleMedium,
                color = PolishTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Detects HVAC Over-provisioning during Unoccupied Hours",
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Dual metric visual rows for key time snapshots
            val keyHours = listOf("10:00", "14:00", "18:00", "20:00", "22:00")
            val sampled = telemetryList.filter { it.floorNumber == 3 && it.timeLabel in keyHours }

            sampled.forEach { item ->
                val isWasteTime = item.timeLabel in listOf("20:00", "22:00") && item.occupancyCount < 10

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            if (isWasteTime) PolishCriticalContainer else PolishSurfaceVariant,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = item.timeLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextPrimary
                        )
                        Text(
                            text = if (isWasteTime) "HVAC Idle Waste" else "Nominal",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isWasteTime) PolishCriticalText else PolishEmeraldText
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Occupancy",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = PolishTextMuted
                            )
                            Text(
                                text = "${item.occupancyCount} / ${item.maxCapacity}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (item.occupancyCount < 10) PolishCritical else PolishTextPrimary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "HVAC Draw",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = PolishTextMuted
                            )
                            Text(
                                text = "${item.hvacPowerKwh} kWh",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isWasteTime) PolishCritical else PolishPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    isDashed: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 14.dp, height = 4.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            color = PolishTextSecondary
        )
    }
}

