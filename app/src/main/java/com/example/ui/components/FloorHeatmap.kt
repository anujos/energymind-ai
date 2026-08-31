package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FloorTelemetry
import com.example.ui.theme.PolishBg
import com.example.ui.theme.PolishBlue
import com.example.ui.theme.PolishBorder
import com.example.ui.theme.PolishCoral
import com.example.ui.theme.PolishCritical
import com.example.ui.theme.PolishCriticalContainer
import com.example.ui.theme.PolishEmerald
import com.example.ui.theme.PolishMedium
import com.example.ui.theme.PolishNavy
import com.example.ui.theme.PolishPrimary
import com.example.ui.theme.PolishSurface
import com.example.ui.theme.PolishSurfaceVariant
import com.example.ui.theme.PolishTextMuted
import com.example.ui.theme.PolishTextPrimary
import com.example.ui.theme.PolishTextSecondary
import com.example.ui.theme.PolishWarning

@Composable
fun EnergyWasteHotspotHeatmap(
    telemetryList: List<FloorTelemetry>,
    modifier: Modifier = Modifier
) {
    val timeSlots = listOf("02:00", "06:00", "10:00", "14:00", "18:00", "20:00", "22:00")
    val floors = listOf(6, 5, 4, 3, 2, 1)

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
                text = "SPATIAL ANOMALY MATRIX",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PolishTextSecondary,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Energy Waste Hotspots Matrix",
                style = MaterialTheme.typography.titleMedium,
                color = PolishTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Deviation Severity by Floor & Time of Day",
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable Heatmap Table
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Left Floor Header Column
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Header space
                    Box(modifier = Modifier.size(width = 54.dp, height = 24.dp))
                    floors.forEach { f ->
                        Box(
                            modifier = Modifier
                                .size(width = 54.dp, height = 32.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "FL $f",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PolishTextSecondary
                            )
                        }
                    }
                }

                // Time columns
                timeSlots.forEach { time ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Time header
                        Text(
                            text = time,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = PolishTextMuted,
                            modifier = Modifier.height(24.dp)
                        )

                        floors.forEach { f ->
                            val match = telemetryList.find { it.floorNumber == f && it.timeLabel == time }
                            val dev = match?.deviationPercent ?: 0.0

                            val cellColor = when {
                                dev >= 50.0 -> PolishCritical
                                dev >= 30.0 -> PolishCoral
                                dev >= 20.0 -> PolishWarning
                                dev >= 10.0 -> PolishBlue
                                else -> PolishSurfaceVariant
                            }

                            val textColor = if (cellColor == PolishSurfaceVariant) PolishTextMuted else Color.White

                            Box(
                                modifier = Modifier
                                    .size(width = 46.dp, height = 32.dp)
                                    .background(cellColor, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (dev > 0) "+${dev.toInt()}%" else "${dev.toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Severity Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendBadge(color = PolishSurfaceVariant, label = "Nominal")
                LegendBadge(color = PolishBlue, label = "Low")
                LegendBadge(color = PolishWarning, label = "Med")
                LegendBadge(color = PolishCoral, label = "High")
                LegendBadge(color = PolishCritical, label = "Critical")
            }
        }
    }
}

@Composable
private fun LegendBadge(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = PolishTextMuted
        )
    }
}

