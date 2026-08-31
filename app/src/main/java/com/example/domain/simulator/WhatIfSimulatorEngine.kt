package com.example.domain.simulator

import com.example.data.model.BuildingMetadata
import com.example.data.model.WhatIfScenario
import java.util.UUID

object WhatIfSimulatorEngine {

    /**
     * Calculates the full financial and environmental projection for any What-If strategy.
     */
    fun simulateScenario(
        title: String,
        description: String,
        targetSubsystem: String,
        targetFloors: String,
        reductionPercent: Double,
        building: BuildingMetadata,
        currentMonthlyKwh: Double = 145000.0
    ): WhatIfScenario {
        // Effective factor based on subsystem weighting
        val subsystemWeight = when (targetSubsystem.lowercase()) {
            "hvac" -> 0.58        // HVAC is ~58% of commercial electricity bill
            "lighting" -> 0.22    // Lighting is ~22%
            "setpoint" -> 0.40    // Setpoint adjustments impact ~40% of thermal load
            "schedule" -> 0.35    // Scheduling impacts ~35% of off-peak draw
            else -> 0.50
        }

        val floorRatio = when (targetFloors.lowercase()) {
            "all floors" -> 1.0
            "floors 2 to 5" -> 0.67
            "floor 3 & floor 4" -> 0.33
            "floor 3" -> 0.16
            else -> 0.5
        }

        val netReductionPercent = reductionPercent * subsystemWeight * floorRatio
        val monthlyKwhSaved = currentMonthlyKwh * (netReductionPercent / 100.0)
        val projectedMonthlyKwh = currentMonthlyKwh - monthlyKwhSaved

        // Blended tariff (average of peak & off-peak)
        val blendedTariff = (building.peakTariff * 0.4) + (building.offPeakTariff * 0.6)
        val monthlyCostSaved = monthlyKwhSaved * blendedTariff
        val annualCostSaved = monthlyCostSaved * 12.0

        val monthlyCo2SavedKg = monthlyKwhSaved * building.gridCo2FactorKg
        val annualCo2SavedTonnes = (monthlyCo2SavedKg * 12.0) / 1000.0

        return WhatIfScenario(
            id = "SCENARIO_" + UUID.randomUUID().toString().take(8).uppercase(),
            title = title,
            description = description,
            targetSubsystem = targetSubsystem,
            targetFloors = targetFloors,
            parameterReductionPercent = Math.round(reductionPercent * 10.0) / 10.0,
            currentMonthlyKwh = Math.round(currentMonthlyKwh * 10.0) / 10.0,
            projectedMonthlyKwh = Math.round(projectedMonthlyKwh * 10.0) / 10.0,
            monthlyKwhSaved = Math.round(monthlyKwhSaved * 10.0) / 10.0,
            monthlyCostSaved = Math.round(monthlyCostSaved * 10.0) / 10.0,
            annualCostSaved = Math.round(annualCostSaved * 10.0) / 10.0,
            monthlyCo2SavedKg = Math.round(monthlyCo2SavedKg * 10.0) / 10.0,
            annualCo2SavedTonnes = Math.round(annualCo2SavedTonnes * 10.0) / 10.0,
            isCustom = true
        )
    }
}
