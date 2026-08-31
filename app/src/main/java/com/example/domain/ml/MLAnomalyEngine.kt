package com.example.domain.ml

import com.example.data.model.AnomalySeverity
import com.example.data.model.BuildingMetadata
import com.example.data.model.FloorTelemetry
import kotlin.math.abs

object MLAnomalyEngine {

    /**
     * Classifies deviation into standard enterprise tiers:
     * - Normal: < 10%
     * - Low: 10% - 20%
     * - Medium: 20% - 30%
     * - High: 30% - 50%
     * - Critical: > 50%
     */
    fun classifySeverity(deviationPercent: Double): AnomalySeverity {
        val absDev = abs(deviationPercent)
        return when {
            absDev < 10.0 -> AnomalySeverity.NORMAL
            absDev < 20.0 -> AnomalySeverity.LOW
            absDev < 30.0 -> AnomalySeverity.MEDIUM
            absDev < 50.0 -> AnomalySeverity.HIGH
            else -> AnomalySeverity.CRITICAL
        }
    }

    /**
     * Computes expected baseline energy for a floor given current conditions:
     * - Base floor square footage / idle baseline
     * - Hour diurnal curve factor
     * - Occupancy count (metabolic + plug equipment heat load)
     * - Weather cooling degree load (CDD) above 24°C base
     */
    fun calculateExpectedKwh(
        baseIdleKwh: Double,
        hourOfDay: Int,
        occupancyCount: Int,
        maxCapacity: Int,
        outdoorTempCelsius: Double,
        isWorkingHours: Boolean
    ): Double {
        val hourFactor = if (isWorkingHours) {
            when (hourOfDay) {
                in 10..16 -> 2.8
                in 8..9, in 17..19 -> 2.2
                else -> 1.5
            }
        } else {
            if (hourOfDay in 20..22) 1.2 else 0.8
        }

        val occupancyRatio = if (maxCapacity > 0) occupancyCount.toDouble() / maxCapacity else 0.0
        val occupancyKwh = occupancyRatio * 45.0 // Metabolic & PC load

        val coolingLoadKwh = if (outdoorTempCelsius > 24.0) {
            (outdoorTempCelsius - 24.0) * 3.8
        } else 0.0

        return (baseIdleKwh * hourFactor) + occupancyKwh + coolingLoadKwh
    }

    /**
     * Computes financial waste given peak vs off-peak time of day.
     * Peak: 10:00 - 18:00
     */
    fun calculateFinancialImpact(
        wastedKwhHourly: Double,
        hourOfDay: Int,
        building: BuildingMetadata
    ): Pair<Double, Double> {
        val isPeak = hourOfDay in 10..18
        val tariff = if (isPeak) building.peakTariff else building.offPeakTariff
        val hourlyCost = wastedKwhHourly * tariff
        val monthlyCost = hourlyCost * (24 * 30 * 0.15) // assuming recurring pattern
        return Pair(hourlyCost, monthlyCost)
    }

    /**
     * Computes CO2 emissions footprint in kg.
     */
    fun calculateCo2ImpactKg(
        wastedKwh: Double,
        gridFactor: Double = 0.82
    ): Double {
        return wastedKwh * gridFactor
    }
}
