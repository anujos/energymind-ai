package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FloorTelemetry
import com.example.ui.components.ActualVsExpectedChart
import com.example.ui.theme.AnomalyCritical
import com.example.ui.theme.AnomalyHigh
import com.example.ui.theme.AnomalyMedium
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EnergyBlue
import com.example.ui.theme.EnergyCyan
import com.example.ui.theme.EnergyEmerald
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FloorTelemetryScreen(
    telemetryList: List<FloorTelemetry>,
    modifier: Modifier = Modifier
) {
    var selectedFloor by remember { mutableIntStateOf(3) }
    val floorTelemetry = remember(telemetryList, selectedFloor) {
        telemetryList.filter { it.floorNumber == selectedFloor }
    }
    val currentLatest = floorTelemetry.lastOrNull() ?: floorTelemetry.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavy)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            FloorExplorerHeader()
        }

        // Floor Tabs
        item {
            FloorTabBar(
                selectedFloor = selectedFloor,
                onSelectFloor = { selectedFloor = it }
            )
        }

        // Active Floor Live Status Cards
        if (currentLatest != null) {
            item {
                FloorLiveStatusCard(telemetry = currentLatest)
            }

            // Sub-meter Breakdown (HVAC, Lighting, Plug Load)
            item {
                SubmeterBreakdownCard(telemetry = currentLatest)
            }
        }

        // Floor Time Series Chart
        item {
            ActualVsExpectedChart(
                telemetryList = floorTelemetry,
                title = "Floor $selectedFloor Power Profile (24 Hours)"
            )
        }

        // Hourly Telemetry Log Table
        item {
            Text(
                text = "24-Hour Telemetry Audit Log",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Raw sensor readings ingested from BigQuery sub-meters",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        items(floorTelemetry) { item ->
            HourlyLogRow(item = item)
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FloorExplorerHeader() {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(EnergyCyan, CircleShape)
            )
            Text(
                text = "FLOOR SUB-METER EXPLORER",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = EnergyCyan,
                letterSpacing = 1.2.sp
            )
        }
        Text(
            text = "Floor-by-Floor Telemetry",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun FloorTabBar(
    selectedFloor: Int,
    onSelectFloor: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        (1..6).forEach { f ->
            val isSelected = f == selectedFloor
            val isF3 = f == 3
            Box(
                modifier = Modifier
                    .background(
                        if (isSelected) EnergyCyan.copy(alpha = 0.15f) else SlateCard,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        1.dp,
                        if (isSelected) EnergyCyan else if (isF3) AnomalyHigh.copy(alpha = 0.5f) else SlateCardBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onSelectFloor(f) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Floor $f",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) EnergyCyan else TextPrimary
                    )
                    if (isF3) {
                        Text(
                            text = "+32% Spike",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = AnomalyHigh,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloorLiveStatusCard(telemetry: FloorTelemetry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SlateCardBorder, SlateCardBorder.copy(alpha = 0.3f))))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = telemetry.floorName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                val isSpike = telemetry.deviationPercent > 20.0
                Box(
                    modifier = Modifier
                        .background(
                            if (isSpike) AnomalyCritical.copy(alpha = 0.2f) else EnergyEmerald.copy(alpha = 0.2f),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isSpike) "+${telemetry.deviationPercent}% SPIKE" else "NOMINAL",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSpike) AnomalyCritical else EnergyEmerald
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4 Sensors Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SensorMiniPill(
                    icon = Icons.Default.Groups,
                    title = "Occupancy",
                    value = "${telemetry.occupancyCount} / ${telemetry.maxCapacity}",
                    modifier = Modifier.weight(1f)
                )
                SensorMiniPill(
                    icon = Icons.Default.Thermostat,
                    title = "Zone Temp",
                    value = "${telemetry.zoneTempCelsius}°C",
                    modifier = Modifier.weight(1f)
                )
                SensorMiniPill(
                    icon = Icons.Default.AcUnit,
                    title = "HVAC Mode",
                    value = if (telemetry.isHvacActive) "Running" else "Standby",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SubmeterBreakdownCard(telemetry: FloorTelemetry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SlateCardBorder, SlateCardBorder.copy(alpha = 0.3f))))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Live Submeter Power Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SubmeterPill(
                    icon = Icons.Default.AcUnit,
                    label = "HVAC / Chillers",
                    kwh = telemetry.hvacPowerKwh,
                    color = AnomalyHigh,
                    modifier = Modifier.weight(1f)
                )
                SubmeterPill(
                    icon = Icons.Default.Lightbulb,
                    label = "Lighting",
                    kwh = telemetry.lightingKwh,
                    color = Color(0xFFFBBF24),
                    modifier = Modifier.weight(1f)
                )
                SubmeterPill(
                    icon = Icons.Default.Power,
                    label = "Plug Load",
                    kwh = telemetry.plugLoadKwh,
                    color = EnergyBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SensorMiniPill(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(DeepNavy, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = EnergyCyan,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
private fun SubmeterPill(
    icon: ImageVector,
    label: String,
    kwh: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(DeepNavy, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(text = "${kwh.toInt()} kWh", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
private fun HourlyLogRow(item: FloorTelemetry) {
    val isSpike = item.deviationPercent > 20.0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isSpike) AnomalyCritical.copy(alpha = 0.12f) else SlateCard,
                RoundedCornerShape(10.dp)
            )
            .border(
                1.dp,
                if (isSpike) AnomalyCritical.copy(alpha = 0.4f) else SlateCardBorder.copy(alpha = 0.3f),
                RoundedCornerShape(10.dp)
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
                color = TextPrimary
            )
            Text(
                text = "${item.occupancyCount} people | ${item.zoneTempCelsius}°C",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Actual / Exp", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                    text = "${item.actualKwh} / ${item.expectedKwh} kWh",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Variance", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                    text = "${if (item.deviationPercent > 0) "+" else ""}${item.deviationPercent}%",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSpike) AnomalyCritical else EnergyEmerald
                )
            }
        }
    }
}
