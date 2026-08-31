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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnomalySeverity
import com.example.data.model.BuildingMetadata
import com.example.data.model.EnergyAnomaly
import com.example.data.model.FloorTelemetry
import com.example.ui.components.ActualVsExpectedChart
import com.example.ui.components.EnergyWasteHotspotHeatmap
import com.example.ui.components.ExecutiveKpiGrid
import com.example.ui.components.FloorBreakdownBarChart
import com.example.ui.components.OccupancyHvacCorrelationCard
import com.example.ui.theme.PolishBg
import com.example.ui.theme.PolishBlue
import com.example.ui.theme.PolishBorder
import com.example.ui.theme.PolishCoral
import com.example.ui.theme.PolishCritical
import com.example.ui.theme.PolishCriticalContainer
import com.example.ui.theme.PolishCriticalText
import com.example.ui.theme.PolishDarkAction
import com.example.ui.theme.PolishEmerald
import com.example.ui.theme.PolishEmeraldContainer
import com.example.ui.theme.PolishEmeraldText
import com.example.ui.theme.PolishMedium
import com.example.ui.theme.PolishMediumContainer
import com.example.ui.theme.PolishNavy
import com.example.ui.theme.PolishOnPrimaryContainer
import com.example.ui.theme.PolishPrimary
import com.example.ui.theme.PolishPrimaryContainer
import com.example.ui.theme.PolishSurface
import com.example.ui.theme.PolishSurfaceVariant
import com.example.ui.theme.PolishTextMuted
import com.example.ui.theme.PolishTextPrimary
import com.example.ui.theme.PolishTextSecondary
import com.example.ui.theme.PolishWarning
import com.example.ui.theme.PolishWarningContainer
import com.example.ui.theme.PolishWarningText
import com.example.ui.viewmodel.DashboardUiState

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    telemetryList: List<FloorTelemetry>,
    anomalies: List<EnergyAnomaly>,
    onSelectBuilding: (BuildingMetadata) -> Unit,
    onInvestigateAnomaly: (EnergyAnomaly) -> Unit,
    onOpenSimulator: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PolishBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            FacilitySelectorHeader(
                buildings = uiState.buildings,
                selectedBuilding = uiState.selectedBuilding,
                onSelectBuilding = onSelectBuilding
            )
        }

        // Executive AI Insights Banner / AI Intelligence Feed
        item {
            AiInsightsBanner(
                topAnomaly = anomalies.firstOrNull { it.severity == AnomalySeverity.HIGH || it.severity == AnomalySeverity.CRITICAL },
                onInvestigate = {
                    val target = anomalies.firstOrNull()
                    if (target != null) onInvestigateAnomaly(target)
                }
            )
        }

        // Primary KPI Grid
        item {
            ExecutiveKpiGrid(
                totalActualKwh = uiState.totalActualKwh,
                totalExpectedKwh = uiState.totalExpectedKwh,
                wastePercent = uiState.wastePercent,
                activeAnomaliesCount = uiState.activeAnomaliesCount,
                highPriorityCount = uiState.highPriorityCount,
                monthlyCostSavings = uiState.monthlyCostSavings,
                co2ReductionKg = uiState.co2ReductionKg,
                currencySymbol = uiState.selectedBuilding?.currencySymbol ?: "₹"
            )
        }

        // Quick What-If Simulation Action CTA
        item {
            Button(
                onClick = onOpenSimulator,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PolishDarkAction,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Simulate",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Run What-If Simulation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Actual vs Expected Time-Series Chart
        item {
            val chartTelemetry = telemetryList.filter { it.floorNumber == 3 }.ifEmpty { telemetryList.take(24) }
            ActualVsExpectedChart(
                telemetryList = chartTelemetry,
                title = "Actual vs Expected Energy (Floor 3 Focus)"
            )
        }

        // Active Anomalies List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DETECTED ENERGY ANOMALIES",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextSecondary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Autonomous ML Triggers",
                        style = MaterialTheme.typography.titleMedium,
                        color = PolishTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .background(PolishSurfaceVariant, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${anomalies.size} Active",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PolishPrimary
                    )
                }
            }
        }

        items(anomalies.take(3)) { anomaly ->
            AnomalyListItemCard(
                anomaly = anomaly,
                onInvestigate = { onInvestigateAnomaly(anomaly) }
            )
        }

        // Energy Waste Hotspots Matrix
        item {
            EnergyWasteHotspotHeatmap(telemetryList = telemetryList)
        }

        // Floor Breakdown Bar Chart
        item {
            FloorBreakdownBarChart(floorData = uiState.floorBreakdown)
        }

        // Occupancy vs HVAC Correlation
        item {
            OccupancyHvacCorrelationCard(telemetryList = telemetryList)
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FacilitySelectorHeader(
    buildings: List<BuildingMetadata>,
    selectedBuilding: BuildingMetadata?,
    onSelectBuilding: (BuildingMetadata) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "FACILITY OVERVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishPrimary,
                    letterSpacing = 1.1.sp
                )
                Text(
                    text = selectedBuilding?.name ?: "Commercial Facility",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .background(PolishSurface, RoundedCornerShape(12.dp))
                    .border(1.dp, PolishBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${selectedBuilding?.floorCount ?: 6} Floors • ${String.format("%,d", selectedBuilding?.squareFeet ?: 125000)} sq ft",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PolishTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal pill selector for facilities
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            buildings.forEach { bldg ->
                val isSelected = bldg.id == selectedBuilding?.id
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) PolishPrimary else PolishSurface,
                            RoundedCornerShape(20.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) PolishPrimary else PolishBorder,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { onSelectBuilding(bldg) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = bldg.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else PolishTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AiInsightsBanner(
    topAnomaly: EnergyAnomaly?,
    onInvestigate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(PolishPrimaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Insights",
                            tint = PolishPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "AI INTELLIGENCE FEED",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextSecondary,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(PolishCriticalContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+32% AFTER-HOURS SPIKE",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishCriticalText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "High Energy Anomaly Detected on Floor 3",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PolishTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Floor 3 consumed 32% more energy than expected (1,320 kWh vs 1,000 kWh expected) despite occupancy being significantly below normal (<3%). HVAC operation after working hours is the most likely contributor.",
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ESTIMATED MONTHLY SAVINGS",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextMuted
                    )
                    Text(
                        text = "₹31,200/mo",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PolishEmerald
                    )
                }

                Button(
                    onClick = onInvestigate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PolishPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "Investigate",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Run Agent Investigation",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AnomalyListItemCard(
    anomaly: EnergyAnomaly,
    onInvestigate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (severityBg, severityText, severityBorder) = when (anomaly.severity) {
        AnomalySeverity.CRITICAL -> Triple(PolishCriticalContainer, PolishCriticalText, PolishCritical)
        AnomalySeverity.HIGH -> Triple(PolishWarningContainer, PolishWarningText, PolishWarning)
        AnomalySeverity.MEDIUM -> Triple(PolishMediumContainer, PolishMedium, PolishMedium)
        AnomalySeverity.LOW -> Triple(PolishSurfaceVariant, PolishBlue, PolishBlue)
        AnomalySeverity.NORMAL -> Triple(PolishEmeraldContainer, PolishEmeraldText, PolishEmerald)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onInvestigate() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(severityBg, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${anomaly.severity.label.uppercase()} SEVERITY",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = severityText
                        )
                    }
                }

                Text(
                    text = anomaly.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = PolishTextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = anomaly.floorName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PolishTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = anomaly.summaryText,
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "+${anomaly.deviationPercent}% Deviance",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = severityBorder
                    )
                    Text(
                        text = "Loss: ₹${String.format("%,.0f", anomaly.estimatedMonthlyCostLoss)}/mo",
                        style = MaterialTheme.typography.labelSmall,
                        color = PolishTextSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Investigate",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PolishPrimary
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Investigate",
                        tint = PolishPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

