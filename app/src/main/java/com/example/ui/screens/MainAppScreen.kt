package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.PolishBg
import com.example.ui.theme.PolishBorder
import com.example.ui.theme.PolishCritical
import com.example.ui.theme.PolishOnPrimaryContainer
import com.example.ui.theme.PolishPrimary
import com.example.ui.theme.PolishPrimaryContainer
import com.example.ui.theme.PolishSurface
import com.example.ui.theme.PolishSurfaceVariant
import com.example.ui.theme.PolishTextMuted
import com.example.ui.theme.PolishTextPrimary
import com.example.ui.theme.PolishTextSecondary
import com.example.ui.viewmodel.EnergyMindViewModel

enum class NavigationScreen(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("Dashboard", Icons.Filled.Bolt, Icons.Outlined.Bolt),
    WAR_ROOM("War Room", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    SIMULATOR("What-If", Icons.Filled.Tune, Icons.Outlined.Tune),
    FLOORS("Floors", Icons.Filled.Apartment, Icons.Outlined.Apartment),
    PIPELINE("Pipeline", Icons.Filled.Cloud, Icons.Outlined.Cloud)
}

@Composable
fun MainAppScreen(
    viewModel: EnergyMindViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf(NavigationScreen.DASHBOARD) }

    val dashboardUiState by viewModel.dashboardUiState.collectAsState()
    val telemetryList by viewModel.allTelemetry.collectAsState()
    val anomalies by viewModel.anomalies.collectAsState()
    val scenarios by viewModel.scenarios.collectAsState()
    val investigationState by viewModel.investigationState.collectAsState()
    val activeInvestigatedAnomaly by viewModel.activeInvestigatedAnomaly.collectAsState()

    val reductionPercent by viewModel.simulatorReductionPercent.collectAsState()
    val simulatorSubsystem by viewModel.simulatorSubsystem.collectAsState()
    val simulatorFloors by viewModel.simulatorFloors.collectAsState()
    val liveSimulatedScenario by viewModel.liveSimulatedScenario.collectAsState()

    Scaffold(
        topBar = {
            ProfessionalPolishTopHeader(
                buildingName = dashboardUiState.selectedBuilding?.name ?: "Tower A",
                hasAnomalies = anomalies.isNotEmpty()
            )
        },
        bottomBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(PolishBorder)
                )
                NavigationBar(
                    containerColor = PolishSurface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.height(72.dp)
                ) {
                    NavigationScreen.values().forEach { screen ->
                        val isSelected = screen == currentScreen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentScreen = screen },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PolishOnPrimaryContainer,
                                selectedTextColor = PolishOnPrimaryContainer,
                                indicatorColor = PolishPrimaryContainer,
                                unselectedIconColor = PolishTextSecondary,
                                unselectedTextColor = PolishTextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PolishBg)
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                NavigationScreen.DASHBOARD -> {
                    DashboardScreen(
                        uiState = dashboardUiState,
                        telemetryList = telemetryList,
                        anomalies = anomalies,
                        onSelectBuilding = { viewModel.selectBuilding(it) },
                        onInvestigateAnomaly = { anomaly ->
                            viewModel.startMultiAgentInvestigation(anomaly)
                            currentScreen = NavigationScreen.WAR_ROOM
                        },
                        onOpenSimulator = {
                            currentScreen = NavigationScreen.SIMULATOR
                        }
                    )
                }

                NavigationScreen.WAR_ROOM -> {
                    AgentWarRoomScreen(
                        investigationState = investigationState,
                        activeAnomaly = activeInvestigatedAnomaly,
                        availableAnomalies = anomalies,
                        onSelectAnomalyToInvestigate = { anomaly ->
                            viewModel.startMultiAgentInvestigation(anomaly)
                        },
                        onOpenWhatIfSimulator = {
                            currentScreen = NavigationScreen.SIMULATOR
                        }
                    )
                }

                NavigationScreen.SIMULATOR -> {
                    WhatIfSimulatorScreen(
                        currentScenario = liveSimulatedScenario,
                        savedScenarios = scenarios,
                        reductionPercent = reductionPercent,
                        selectedSubsystem = simulatorSubsystem,
                        selectedFloors = simulatorFloors,
                        onUpdateParams = { red, sub, flr ->
                            viewModel.updateSimulatorParams(red, sub, flr)
                        },
                        onSaveScenario = {
                            viewModel.saveCurrentSimulation()
                        }
                    )
                }

                NavigationScreen.FLOORS -> {
                    FloorTelemetryScreen(
                        telemetryList = telemetryList
                    )
                }

                NavigationScreen.PIPELINE -> {
                    BigQueryPipelineScreen(
                        tables = viewModel.bqPipelineTables
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfessionalPolishTopHeader(
    buildingName: String,
    hasAnomalies: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PolishSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Brand Logo & Subtitle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(PolishPrimary, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "E",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        ),
                        color = Color.White
                    )
                }

                Column {
                    Text(
                        text = "EnergyMind AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextPrimary,
                        letterSpacing = (-0.2).sp
                    )
                    Text(
                        text = "COMMERCIAL HUB • ${buildingName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PolishTextSecondary,
                        letterSpacing = 1.1.sp
                    )
                }
            }

            // Real-Time Pulse Indicator
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(PolishSurfaceVariant, CircleShape)
                    .border(1.dp, PolishBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(if (hasAnomalies) pulseScale else 1f)
                        .background(
                            if (hasAnomalies) PolishCritical else Color(0xFF10B981),
                            CircleShape
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(PolishBorder)
        )
    }
}

