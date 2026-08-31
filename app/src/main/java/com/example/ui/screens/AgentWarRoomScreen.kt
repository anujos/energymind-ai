package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.model.EnergyAnomaly
import com.example.data.model.FullInvestigationReport
import com.example.ui.components.AgentFindingCard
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
import com.example.ui.viewmodel.InvestigationUiState

@Composable
fun AgentWarRoomScreen(
    investigationState: InvestigationUiState,
    activeAnomaly: EnergyAnomaly?,
    availableAnomalies: List<EnergyAnomaly>,
    onSelectAnomalyToInvestigate: (EnergyAnomaly) -> Unit,
    onOpenWhatIfSimulator: () -> Unit,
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
            WarRoomHeader()
        }

        // Anomaly Selection Picker
        item {
            AnomalySelectorSection(
                anomalies = availableAnomalies,
                selectedAnomaly = activeAnomaly,
                onSelectAnomaly = onSelectAnomalyToInvestigate
            )
        }

        when (investigationState) {
            is InvestigationUiState.Idle -> {
                item {
                    IdleStateCard(
                        activeAnomaly = activeAnomaly,
                        onStart = {
                            if (activeAnomaly != null) onSelectAnomalyToInvestigate(activeAnomaly)
                            else if (availableAnomalies.isNotEmpty()) onSelectAnomalyToInvestigate(availableAnomalies.first())
                        }
                    )
                }
            }

            is InvestigationUiState.InProgress -> {
                item {
                    DeliberationProgressCard(
                        currentStep = investigationState.currentAgentIndex,
                        activeRole = investigationState.agentRole
                    )
                }
            }

            is InvestigationUiState.Completed -> {
                val report = investigationState.report

                // Primary Executive AI Findings Card
                item {
                    ExecutiveReportHeroCard(
                        report = report,
                        onSimulate = onOpenWhatIfSimulator
                    )
                }

                // Financial & Carbon Impact Card
                item {
                    ImpactAnalysisCard(report = report)
                }

                // Agent Findings Section Header
                item {
                    Column {
                        Text(
                            text = "CONSENSUS AUDIT",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextSecondary,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Multi-Agent Deliberation Trace",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextPrimary
                        )
                        Text(
                            text = "Detailed telemetry verification and consensus from 8 specialized AI agents",
                            style = MaterialTheme.typography.bodySmall,
                            color = PolishTextSecondary
                        )
                    }
                }

                // 8 Agent Deliberation Cards
                items(report.agentFindings) { finding ->
                    AgentFindingCard(
                        finding = finding,
                        isExpandedDefault = finding.agentType.name in listOf("MANAGER", "HVAC", "OCCUPANCY")
                    )
                }

                // Action Plan Checklist
                item {
                    ActionPlanCard(
                        actions = report.recommendedActions,
                        onSimulate = onOpenWhatIfSimulator
                    )
                }
            }

            is InvestigationUiState.Error -> {
                item {
                    ErrorCard(message = investigationState.message)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun WarRoomHeader() {
    Column {
        Text(
            text = "AGENTIC INTELLIGENCE SUITE",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PolishPrimary,
            letterSpacing = 1.1.sp
        )
        Text(
            text = "Root Cause Investigation",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = PolishTextPrimary
        )
        Text(
            text = "Autonomous multi-agent consensus for commercial energy anomaly triage",
            style = MaterialTheme.typography.bodySmall,
            color = PolishTextSecondary
        )
    }
}

@Composable
private fun AnomalySelectorSection(
    anomalies: List<EnergyAnomaly>,
    selectedAnomaly: EnergyAnomaly?,
    onSelectAnomaly: (EnergyAnomaly) -> Unit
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
            Text(
                text = "SELECT ANOMALY FOR DEEP INVESTIGATION",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PolishTextSecondary,
                letterSpacing = 0.8.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            anomalies.forEach { anomaly ->
                val isSelected = anomaly.id == selectedAnomaly?.id
                val (pillBg, pillText) = if (anomaly.severity == AnomalySeverity.HIGH || anomaly.severity == AnomalySeverity.CRITICAL) {
                    Pair(PolishCriticalContainer, PolishCriticalText)
                } else {
                    Pair(PolishPrimaryContainer, PolishPrimary)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .background(
                            if (isSelected) PolishPrimaryContainer.copy(alpha = 0.5f) else PolishSurfaceVariant,
                            RoundedCornerShape(14.dp)
                        )
                        .border(
                            1.5.dp,
                            if (isSelected) PolishPrimary else Color.Transparent,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectAnomaly(anomaly) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${anomaly.floorName} (+${anomaly.deviationPercent}%)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) PolishPrimary else PolishTextPrimary
                        )
                        Text(
                            text = anomaly.timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            color = PolishTextMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(pillBg, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = anomaly.severity.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = pillText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IdleStateCard(
    activeAnomaly: EnergyAnomaly?,
    onStart: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(PolishPrimaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = "AI Agent",
                    tint = PolishPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "8-Agent Orchestration Ready",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PolishTextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Energy Detective • Occupancy • Weather • HVAC • Financial • Sustainability • Recommendation • Manager",
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary,
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PolishPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Launch Multi-Agent Investigation",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DeliberationProgressCard(
    currentStep: Int,
    activeRole: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = PolishPrimary
                    )
                    Text(
                        text = "DELIBERATION IN PROGRESS",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishPrimary,
                        letterSpacing = 0.8.sp
                    )
                }
                Text(
                    text = "Step ${currentStep + 1}/8",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { ((currentStep + 1) / 8f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = PolishPrimary,
                trackColor = PolishSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Active: $activeRole",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = PolishTextPrimary
            )
            Text(
                text = "Cross-referencing BigQuery hourly meter readings with occupancy sensors and weather enthalpy...",
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary
            )
        }
    }
}

@Composable
private fun ExecutiveReportHeroCard(
    report: FullInvestigationReport,
    onSimulate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = PolishPrimaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                            .size(30.dp)
                            .background(PolishPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "GEMINI MANAGER VERDICT",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishOnPrimaryContainer,
                        letterSpacing = 0.8.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(PolishPrimary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${report.severity.label.uppercase()} SEVERITY",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "High Energy Anomaly Detected",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PolishOnPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = report.executiveSummary,
                style = MaterialTheme.typography.bodySmall,
                color = PolishOnPrimaryContainer.copy(alpha = 0.9f),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Root Cause Callout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "PRIMARY ROOT CAUSE FACTOR",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = report.rootCauseSummary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = PolishNavy
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick action to test strategy in What-If Simulator
            Button(
                onClick = onSimulate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PolishDarkAction,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(imageVector = Icons.Default.Tune, contentDescription = "Simulate")
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Test in What-If Energy Simulator",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ImpactAnalysisCard(report: FullInvestigationReport) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "IMPACT ESTIMATION",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PolishTextSecondary,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Financial & Environmental Impact Analysis",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PolishTextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Financial Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(PolishSurfaceVariant, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "MONTHLY FINANCIAL LOSS",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextMuted
                        )
                        Text(
                            text = "₹${String.format("%,.0f", report.financialImpactMonthly)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PolishEmerald
                        )
                        Text(
                            text = "₹${String.format("%,.0f", report.financialImpactAnnual)} / yr",
                            style = MaterialTheme.typography.labelSmall,
                            color = PolishTextSecondary
                        )
                    }
                }

                // Carbon Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(PolishSurfaceVariant, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "MONTHLY CO₂ WASTE",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishTextMuted
                        )
                        Text(
                            text = "${String.format("%,.1f", report.co2WasteMonthlyKg)} kg",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PolishBlue
                        )
                        Text(
                            text = "${String.format("%,.1f", report.co2WasteAnnualTonnes)} Tonnes / yr",
                            style = MaterialTheme.typography.labelSmall,
                            color = PolishTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionPlanCard(
    actions: List<String>,
    onSimulate: () -> Unit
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
            Text(
                text = "ACTIONABLE MITIGATION PLAN",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PolishTextSecondary,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Recommended Corrective Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PolishTextPrimary
            )
            Text(
                text = "Recommendation Agent ECM action plan for facility managers",
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            actions.forEachIndexed { index, action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(PolishSurfaceVariant, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Action",
                        tint = PolishEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = action,
                        style = MaterialTheme.typography.bodySmall,
                        color = PolishTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PolishCriticalContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = Icons.Default.Warning, contentDescription = "Error", tint = PolishCritical)
            Text(text = message, style = MaterialTheme.typography.bodySmall, color = PolishCriticalText)
        }
    }
}

