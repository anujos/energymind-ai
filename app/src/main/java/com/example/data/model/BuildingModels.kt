package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

enum class AnomalySeverity(val label: String) {
    NORMAL("Normal"),
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical")
}

enum class AnomalyStatus {
    ACTIVE,
    INVESTIGATED,
    RESOLVED
}

enum class AgentType(val roleName: String, val badgeColorHex: String) {
    DETECTIVE("Energy Detective Agent", "#38BDF8"),
    OCCUPANCY("Occupancy Agent", "#A78BFA"),
    WEATHER("Weather Agent", "#FBBF24"),
    HVAC("HVAC Agent", "#F43F5E"),
    FINANCIAL("Financial Impact Agent", "#34D399"),
    SUSTAINABILITY("Sustainability Agent", "#10B981"),
    RECOMMENDATION("Recommendation Agent", "#60A5FA"),
    MANAGER("Manager Agent (Orchestrator)", "#00F5D4")
}

@Entity(tableName = "buildings")
@JsonClass(generateAdapter = true)
data class BuildingMetadata(
    @PrimaryKey val id: String,
    val name: String,
    val primaryUse: String,
    val siteId: String,
    val floorCount: Int,
    val squareFeet: Int,
    val baselineDailyKwh: Double,
    val peakTariff: Double,       // Currency per kWh (e.g. ₹12.50 or $0.16)
    val offPeakTariff: Double,    // Currency per kWh (e.g. ₹7.20 or $0.09)
    val gridCo2FactorKg: Double,  // kg CO2 per kWh (e.g. 0.82)
    val currencySymbol: String = "₹"
)

@Entity(tableName = "floor_telemetry")
@JsonClass(generateAdapter = true)
data class FloorTelemetry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val timeLabel: String,         // e.g. "20:00"
    val buildingId: String,
    val floorNumber: Int,
    val floorName: String,         // e.g. "Floor 3 - Engineering & Data"
    val actualKwh: Double,
    val expectedKwh: Double,
    val deviationPercent: Double,  // e.g. +32.0%
    val occupancyCount: Int,
    val maxCapacity: Int,
    val zoneTempCelsius: Double,
    val outdoorTempCelsius: Double,
    val outdoorHumidityPercent: Int,
    val hvacPowerKwh: Double,
    val lightingKwh: Double,
    val plugLoadKwh: Double,
    val isWorkingHours: Boolean,
    val isHvacActive: Boolean,
    val hvacSetpointTemp: Double
)

@Entity(tableName = "energy_anomalies")
@JsonClass(generateAdapter = true)
data class EnergyAnomaly(
    @PrimaryKey val id: String,
    val buildingId: String,
    val buildingName: String,
    val floorNumber: Int,
    val floorName: String,
    val timestamp: Long,
    val timeLabel: String,
    val actualKwh: Double,
    val expectedKwh: Double,
    val deviationPercent: Double,
    val severity: AnomalySeverity,
    val status: AnomalyStatus,
    val primarySuspect: String,     // e.g. "HVAC after-hours operation"
    val estimatedHourlyCostLoss: Double,
    val estimatedMonthlyCostLoss: Double,
    val estimatedCo2WasteKg: Double,
    val occupancyAtTime: Int,
    val outdoorTemp: Double,
    val summaryText: String
)

@Entity(tableName = "what_if_scenarios")
@JsonClass(generateAdapter = true)
data class WhatIfScenario(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val targetSubsystem: String,      // "HVAC", "Lighting", "Setpoint", "Schedule"
    val targetFloors: String,         // "All Floors" or "Floor 3, 4"
    val parameterReductionPercent: Double,
    val currentMonthlyKwh: Double,
    val projectedMonthlyKwh: Double,
    val monthlyKwhSaved: Double,
    val monthlyCostSaved: Double,
    val annualCostSaved: Double,
    val monthlyCo2SavedKg: Double,
    val annualCo2SavedTonnes: Double,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class AgentFinding(
    val agentType: AgentType,
    val headline: String,
    val evidencePoints: List<String>,
    val confidencePercent: Int,
    val suggestedAction: String
)

data class FullInvestigationReport(
    val anomalyId: String,
    val buildingName: String,
    val floorName: String,
    val anomalyTitle: String,
    val severity: AnomalySeverity,
    val actualKwh: Double,
    val expectedKwh: Double,
    val deviationPercent: Double,
    val executiveSummary: String,
    val rootCauseSummary: String,
    val financialImpactMonthly: Double,
    val financialImpactAnnual: Double,
    val co2WasteMonthlyKg: Double,
    val co2WasteAnnualTonnes: Double,
    val recommendedActions: List<String>,
    val agentFindings: List<AgentFinding>,
    val isAiGenerated: Boolean = true
)

data class PipelineTableInfo(
    val tableName: String,
    val description: String,
    val rowCount: Long,
    val lastSyncTime: String,
    val schemaPreview: String
)
