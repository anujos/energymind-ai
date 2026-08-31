package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.EnergySavingsLeaf
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WhatIfScenario
import com.example.ui.theme.PolishBg
import com.example.ui.theme.PolishBlue
import com.example.ui.theme.PolishBorder
import com.example.ui.theme.PolishCoral
import com.example.ui.theme.PolishDarkAction
import com.example.ui.theme.PolishEmerald
import com.example.ui.theme.PolishEmeraldContainer
import com.example.ui.theme.PolishEmeraldText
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

@Composable
fun WhatIfSimulatorScreen(
    currentScenario: WhatIfScenario?,
    savedScenarios: List<WhatIfScenario>,
    reductionPercent: Double,
    selectedSubsystem: String,
    selectedFloors: String,
    onUpdateParams: (Double, String, String) -> Unit,
    onSaveScenario: () -> Unit,
    modifier: Modifier = Modifier
) {
    var savedFeedback by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PolishBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SimulatorHeader()
        }

        // Strategy Preset Quick Chips
        item {
            PresetStrategyChips(
                onSelectPreset = { red, sub, flr ->
                    onUpdateParams(red, sub, flr)
                }
            )
        }

        // Interactive Strategy Parameter Tuning Card
        item {
            StrategyTunerCard(
                reductionPercent = reductionPercent,
                selectedSubsystem = selectedSubsystem,
                selectedFloors = selectedFloors,
                onUpdateParams = onUpdateParams
            )
        }

        // Live Simulation Results Grid
        if (currentScenario != null) {
            item {
                SimulationResultsCard(
                    scenario = currentScenario,
                    savedFeedback = savedFeedback,
                    onSave = {
                        onSaveScenario()
                        savedFeedback = true
                    }
                )
            }
        }

        // Saved Scenarios History
        item {
            Column {
                Text(
                    text = "SCENARIO ARCHIVE",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextSecondary,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Saved Strategy Scenarios",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextPrimary
                )
                Text(
                    text = "Compare multiple conservation measures across commercial facilities",
                    style = MaterialTheme.typography.bodySmall,
                    color = PolishTextSecondary
                )
            }
        }

        items(savedScenarios) { scenario ->
            SavedScenarioItemCard(scenario = scenario)
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SimulatorHeader() {
    Column {
        Text(
            text = "DIGITAL TWIN SIMULATION",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PolishPrimary,
            letterSpacing = 1.1.sp
        )
        Text(
            text = "Strategy Impact Engine",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = PolishTextPrimary
        )
        Text(
            text = "Test operational changes and forecast financial savings & carbon mitigation",
            style = MaterialTheme.typography.bodySmall,
            color = PolishTextSecondary
        )
    }
}

@Composable
private fun PresetStrategyChips(
    onSelectPreset: (Double, String, String) -> Unit
) {
    Column {
        Text(
            text = "RECOMMENDED ECM PRESETS",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PolishTextSecondary,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PresetChip(
                label = "HVAC -20% post 7 PM",
                onClick = { onSelectPreset(20.0, "HVAC", "All Floors") },
                modifier = Modifier.weight(1f)
            )
            PresetChip(
                label = "Setpoint +2°C Bump",
                onClick = { onSelectPreset(14.0, "Setpoint", "Floors 2 to 5") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(PolishSurface, RoundedCornerShape(14.dp))
            .border(1.dp, PolishBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = PolishPrimary
        )
    }
}

@Composable
private fun StrategyTunerCard(
    reductionPercent: Double,
    selectedSubsystem: String,
    selectedFloors: String,
    onUpdateParams: (Double, String, String) -> Unit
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
                Column {
                    Text(
                        text = "PARAMETER CONTROLS",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextSecondary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Configure Strategy Parameters",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Tune",
                    tint = PolishPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Subsystem selector
            Text(
                text = "Target Subsystem",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = PolishTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("HVAC", "Setpoint", "Lighting", "Schedule").forEach { sub ->
                    val isSelected = sub == selectedSubsystem
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) PolishPrimary else PolishSurfaceVariant,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onUpdateParams(reductionPercent, sub, selectedFloors) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else PolishTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Floor selector
            Text(
                text = "Target Floors",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = PolishTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All Floors", "Floors 2 to 5", "Floor 3 & 4").forEach { flr ->
                    val isSelected = flr == selectedFloors
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) PolishPrimary else PolishSurfaceVariant,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onUpdateParams(reductionPercent, selectedSubsystem, flr) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = flr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else PolishTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Slider: Reduction %
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Load Reduction Target",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PolishTextSecondary
                )
                Text(
                    text = "${reductionPercent.toInt()}% Reduction",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = PolishPrimary
                )
            }

            Slider(
                value = reductionPercent.toFloat(),
                onValueChange = { onUpdateParams(it.toDouble(), selectedSubsystem, selectedFloors) },
                valueRange = 5f..50f,
                steps = 8,
                colors = SliderDefaults.colors(
                    thumbColor = PolishPrimary,
                    activeTrackColor = PolishPrimary,
                    inactiveTrackColor = PolishSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun SimulationResultsCard(
    scenario: WhatIfScenario,
    savedFeedback: Boolean,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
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
                            .background(PolishEmeraldContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EnergySavingsLeaf,
                            contentDescription = "Savings",
                            tint = PolishEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "SIMULATION FORECAST",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishEmerald,
                        letterSpacing = 0.8.sp
                    )
                }

                Text(
                    text = "${scenario.parameterReductionPercent.toInt()}% Target",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = scenario.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PolishTextPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Current vs Projected Comparison Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Current
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(PolishSurfaceVariant, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "CURRENT LOAD",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextMuted
                        )
                        Text(
                            text = "${String.format("%,.0f", scenario.currentMonthlyKwh)} kWh",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextPrimary
                        )
                    }
                }

                // Projected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(PolishPrimaryContainer, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "PROJECTED LOAD",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishPrimary
                        )
                        Text(
                            text = "${String.format("%,.0f", scenario.projectedMonthlyKwh)} kWh",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishOnPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Savings Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Energy Saved
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(PolishSurfaceVariant, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "ENERGY SAVED / MO",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextMuted
                        )
                        Text(
                            text = "${String.format("%,.0f", scenario.monthlyKwhSaved)} kWh",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishEmerald
                        )
                    }
                }

                // Financial Savings
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(PolishSurfaceVariant, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "MONTHLY COST SAVED",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextMuted
                        )
                        Text(
                            text = "₹${String.format("%,.0f", scenario.monthlyCostSaved)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishEmerald
                        )
                        Text(
                            text = "₹${String.format("%,.0f", scenario.annualCostSaved)} / yr",
                            style = MaterialTheme.typography.labelSmall,
                            color = PolishTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Carbon Mitigation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PolishSurfaceVariant, RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ESTIMATED CO₂ REDUCTION",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextMuted
                        )
                        Text(
                            text = "${String.format("%,.1f", scenario.monthlyCo2SavedKg)} kg CO₂ / mo",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishBlue
                        )
                    }
                    Text(
                        text = "${String.format("%,.1f", scenario.annualCo2SavedTonnes)} Tonnes / yr",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (savedFeedback) PolishEmerald else PolishPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = if (savedFeedback) Icons.Default.Check else Icons.Default.BookmarkAdd,
                    contentDescription = "Save"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (savedFeedback) "Strategy Saved to Library" else "Save Scenario to Library",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SavedScenarioItemCard(scenario: WhatIfScenario) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                Text(
                    text = scenario.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextPrimary
                )
                Box(
                    modifier = Modifier
                        .background(PolishPrimaryContainer, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${scenario.parameterReductionPercent.toInt()}% CUT",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = scenario.description,
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹${String.format("%,.0f", scenario.monthlyCostSaved)}/mo savings",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PolishEmerald
                )
                Text(
                    text = "${String.format("%,.1f", scenario.annualCo2SavedTonnes)} t CO₂/yr",
                    style = MaterialTheme.typography.labelSmall,
                    color = PolishTextMuted
                )
            }
        }
    }
}

