package com.example.data.local

import com.example.data.model.AnomalySeverity
import com.example.data.model.AnomalyStatus
import com.example.data.model.BuildingMetadata
import com.example.data.model.EnergyAnomaly
import com.example.data.model.FloorTelemetry
import com.example.data.model.WhatIfScenario

object DatasetSeeder {

    fun getDefaultBuildings(): List<BuildingMetadata> = listOf(
        BuildingMetadata(
            id = "bldg_01",
            name = "Apex Tech Tower A",
            primaryUse = "Commercial Office / Technology",
            siteId = "ashrae_site_04",
            floorCount = 6,
            squareFeet = 125000,
            baselineDailyKwh = 18500.0,
            peakTariff = 12.50,       // ₹12.50 / kWh peak (or $0.15)
            offPeakTariff = 7.20,     // ₹7.20 / kWh off-peak
            gridCo2FactorKg = 0.82,   // 0.82 kg CO2 / kWh
            currencySymbol = "₹"
        ),
        BuildingMetadata(
            id = "bldg_02",
            name = "Nexus Corporate Center",
            primaryUse = "Financial & Commercial Services",
            siteId = "ashrae_site_09",
            floorCount = 4,
            squareFeet = 82000,
            baselineDailyKwh = 11200.0,
            peakTariff = 13.00,
            offPeakTariff = 7.50,
            gridCo2FactorKg = 0.82,
            currencySymbol = "₹"
        ),
        BuildingMetadata(
            id = "bldg_03",
            name = "Meridian BioScience Park",
            primaryUse = "R&D Laboratories & Offices",
            siteId = "ashrae_site_12",
            floorCount = 5,
            squareFeet = 140000,
            baselineDailyKwh = 24000.0,
            peakTariff = 12.80,
            offPeakTariff = 7.40,
            gridCo2FactorKg = 0.82,
            currencySymbol = "₹"
        )
    )

    fun generateTelemetryForApex(): List<FloorTelemetry> {
        val list = mutableListOf<FloorTelemetry>()
        val buildingId = "bldg_01"
        val now = System.currentTimeMillis()
        val hourMillis = 3600 * 1000L

        // Generate a 24-hour cycle for each of the 6 floors
        for (h in 0..23) {
            val timeOffset = (23 - h) * hourMillis
            val timestamp = now - timeOffset
            val timeLabel = String.format("%02d:00", h)
            val isWorkingHours = h in 8..19

            // Diurnal outdoor weather curve
            val outdoorTemp = when (h) {
                in 0..5 -> 22.0 + (h * 0.4)
                in 6..11 -> 24.5 + (h - 6) * 1.5
                in 12..16 -> 32.0 - (h - 12) * 0.8
                in 17..20 -> 28.5 - (h - 17) * 1.2
                else -> 24.0 - (h - 20) * 0.5
            }
            val outdoorHumidity = when (h) {
                in 11..16 -> 48
                in 7..10 -> 62
                else -> 72
            }

            for (f in 1..6) {
                val floorName = when (f) {
                    1 -> "Floor 1 - Lobby & Cafeteria"
                    2 -> "Floor 2 - Executive & Finance"
                    3 -> "Floor 3 - Software & Data Labs"
                    4 -> "Floor 4 - Product & Design"
                    5 -> "Floor 5 - Operations & IT"
                    else -> "Floor 6 - Rooftop Chiller & Server Annex"
                }
                val maxCap = when (f) {
                    1 -> 250
                    6 -> 40
                    else -> 180
                }

                val standardOccupancy = if (isWorkingHours) {
                    val peakRatio = if (h in 10..16) 0.85 else 0.55
                    (maxCap * peakRatio * (0.9 + (f % 3) * 0.05)).toInt()
                } else {
                    if (h in 20..22) (maxCap * 0.05).toInt() else 2
                }

                // Base expected consumption based on standard profile
                val expectedBaseKwh = when (f) {
                    1 -> if (isWorkingHours) 180.0 else 60.0
                    6 -> if (isWorkingHours) 260.0 else 140.0 // higher baseline for rooftop/server
                    else -> if (isWorkingHours) 220.0 else 45.0
                }

                // Weather and occupancy expected adjustment
                val weatherAdjustment = if (outdoorTemp > 28.0) (outdoorTemp - 28.0) * 4.5 else 0.0
                val expectedKwh = expectedBaseKwh + weatherAdjustment + (standardOccupancy * 0.25)

                // Actual consumption with anomalies modeled
                var actualKwh = expectedKwh
                var occupancy = standardOccupancy
                var hvacPower = expectedKwh * 0.55
                var lighting = expectedKwh * 0.25
                var plugLoad = expectedKwh * 0.20
                var zoneTemp = 23.5
                var isHvacActive = isWorkingHours || (h in 6..7) // pre-cooling
                var setpoint = 23.0

                // SCENARIO 1: Floor 3 After-Hours 32% Anomaly (The specific prompt scenario!)
                // Occurs at 20:00 - 22:00
                if (f == 3 && h in 20..22) {
                    occupancy = 4 // Only 4 people present after 8 PM
                    isHvacActive = true // HVAC left running at 100% full capacity
                    setpoint = 20.0 // Over-chilled
                    hvacPower = 115.0 // heavy chiller draw
                    lighting = 28.0
                    plugLoad = 18.0
                    actualKwh = hvacPower + lighting + plugLoad // ~161 kWh vs expected ~122 kWh -> +32%
                    zoneTemp = 20.2
                }
                // SCENARIO 2: Floor 5 Cooling Setpoint Conflict during Peak Hours (14:00 - 16:00)
                else if (f == 5 && h in 14..16) {
                    hvacPower *= 1.45
                    actualKwh = hvacPower + lighting + plugLoad
                    setpoint = 19.5
                    zoneTemp = 20.0
                }
                // SCENARIO 3: Floor 2 Server Auxiliary Line Leakage at midnight
                else if (f == 2 && h in 1..4) {
                    plugLoad += 35.0 // Unregistered heavy load
                    actualKwh += 35.0
                } else {
                    // Normal variation +- 3%
                    val noise = (Math.sin((h * f).toDouble()) * 0.04)
                    actualKwh = expectedKwh * (1.0 + noise)
                    if (!isWorkingHours) {
                        isHvacActive = false
                        hvacPower = expectedKwh * 0.15 // standby
                    }
                }

                val deviation = ((actualKwh - expectedKwh) / expectedKwh) * 100.0

                list.add(
                    FloorTelemetry(
                        timestamp = timestamp,
                        timeLabel = timeLabel,
                        buildingId = buildingId,
                        floorNumber = f,
                        floorName = floorName,
                        actualKwh = Math.round(actualKwh * 10.0) / 10.0,
                        expectedKwh = Math.round(expectedKwh * 10.0) / 10.0,
                        deviationPercent = Math.round(deviation * 10.0) / 10.0,
                        occupancyCount = occupancy,
                        maxCapacity = maxCap,
                        zoneTempCelsius = Math.round(zoneTemp * 10.0) / 10.0,
                        outdoorTempCelsius = Math.round(outdoorTemp * 10.0) / 10.0,
                        outdoorHumidityPercent = outdoorHumidity,
                        hvacPowerKwh = Math.round(hvacPower * 10.0) / 10.0,
                        lightingKwh = Math.round(lighting * 10.0) / 10.0,
                        plugLoadKwh = Math.round(plugLoad * 10.0) / 10.0,
                        isWorkingHours = isWorkingHours,
                        isHvacActive = isHvacActive,
                        hvacSetpointTemp = setpoint
                    )
                )
            }
        }
        return list
    }

    fun getDefaultAnomalies(): List<EnergyAnomaly> = listOf(
        EnergyAnomaly(
            id = "ANOM_APEX_F3_2000",
            buildingId = "bldg_01",
            buildingName = "Apex Tech Tower A",
            floorNumber = 3,
            floorName = "Floor 3 - Software & Data Labs",
            timestamp = System.currentTimeMillis() - (3 * 3600 * 1000L),
            timeLabel = "20:00 (Post Working Hours)",
            actualKwh = 1320.0,
            expectedKwh = 1000.0,
            deviationPercent = 32.0,
            severity = AnomalySeverity.HIGH,
            status = AnomalyStatus.ACTIVE,
            primarySuspect = "HVAC unthrottled operation after working hours",
            estimatedHourlyCostLoss = 2600.0,
            estimatedMonthlyCostLoss = 31200.0,
            estimatedCo2WasteKg = 262.4,
            occupancyAtTime = 4,
            outdoorTemp = 26.5,
            summaryText = "Floor 3 consumed 32% more energy than expected (1,320 kWh vs 1,000 kWh expected). Occupancy was 4 persons (<3% capacity) while AHU-3 remained at 100% cooling output."
        ),
        EnergyAnomaly(
            id = "ANOM_APEX_F5_1400",
            buildingId = "bldg_01",
            buildingName = "Apex Tech Tower A",
            floorNumber = 5,
            floorName = "Floor 5 - Operations & IT",
            timestamp = System.currentTimeMillis() - (9 * 3600 * 1000L),
            timeLabel = "14:30 (Peak Tariff Hours)",
            actualKwh = 410.0,
            expectedKwh = 315.0,
            deviationPercent = 30.1,
            severity = AnomalySeverity.HIGH,
            status = AnomalyStatus.ACTIVE,
            primarySuspect = "Excessive cooling setpoint over-ride (19.5°C)",
            estimatedHourlyCostLoss = 1235.0,
            estimatedMonthlyCostLoss = 24700.0,
            estimatedCo2WasteKg = 77.9,
            occupancyAtTime = 110,
            outdoorTemp = 32.2,
            summaryText = "Floor 5 zone thermostat manually overridden to 19.5°C during peak outdoor temperature and peak electricity tariff period."
        ),
        EnergyAnomaly(
            id = "ANOM_APEX_F2_0200",
            buildingId = "bldg_01",
            buildingName = "Apex Tech Tower A",
            floorNumber = 2,
            floorName = "Floor 2 - Executive & Finance",
            timestamp = System.currentTimeMillis() - (22 * 3600 * 1000L),
            timeLabel = "02:00 (Overnight Baseline)",
            actualKwh = 98.0,
            expectedKwh = 62.0,
            deviationPercent = 58.0,
            severity = AnomalySeverity.CRITICAL,
            status = AnomalyStatus.INVESTIGATED,
            primarySuspect = "Server room secondary backup condenser continuous cycle",
            estimatedHourlyCostLoss = 259.0,
            estimatedMonthlyCostLoss = 18648.0,
            estimatedCo2WasteKg = 29.5,
            occupancyAtTime = 0,
            outdoorTemp = 22.0,
            summaryText = "Baseline overnight draw on Floor 2 exceeds expected idle levels by 58% due to redundant condenser pump running continuously with no heat load."
        ),
        EnergyAnomaly(
            id = "ANOM_APEX_F1_1900",
            buildingId = "bldg_01",
            buildingName = "Apex Tech Tower A",
            floorNumber = 1,
            floorName = "Floor 1 - Lobby & Cafeteria",
            timestamp = System.currentTimeMillis() - (5 * 3600 * 1000L),
            timeLabel = "19:00 (Closing Transition)",
            actualKwh = 195.0,
            expectedKwh = 160.0,
            deviationPercent = 21.8,
            severity = AnomalySeverity.MEDIUM,
            status = AnomalyStatus.ACTIVE,
            primarySuspect = "Cafeteria commercial refrigeration & lighting timer delay",
            estimatedHourlyCostLoss = 437.5,
            estimatedMonthlyCostLoss = 10500.0,
            estimatedCo2WasteKg = 28.7,
            occupancyAtTime = 12,
            outdoorTemp = 28.0,
            summaryText = "Cafeteria high-bay lighting and auxiliary display chillers stayed active 90 minutes past kitchen closure."
        )
    )

    fun getDefaultScenarios(): List<WhatIfScenario> = listOf(
        WhatIfScenario(
            id = "SCENARIO_01",
            title = "HVAC Setback After 7 PM",
            description = "Reduce HVAC cooling output by 20% across all commercial floors when time exceeds 19:00 and occupancy is <10%.",
            targetSubsystem = "HVAC",
            targetFloors = "All Floors",
            parameterReductionPercent = 20.0,
            currentMonthlyKwh = 145000.0,
            projectedMonthlyKwh = 133400.0,
            monthlyKwhSaved = 11600.0,
            monthlyCostSaved = 83520.0,     // ₹83,520/month savings
            annualCostSaved = 1002240.0,    // ₹10,02,240/yr savings
            monthlyCo2SavedKg = 9512.0,
            annualCo2SavedTonnes = 114.1,
            isCustom = false
        ),
        WhatIfScenario(
            id = "SCENARIO_02",
            title = "Thermostat Setpoint Bump (+2°C)",
            description = "Raise default cooling setpoint from 21.5°C to 23.5°C during daytime working hours in accordance with ASHRAE 55 comfort standard.",
            targetSubsystem = "Setpoint",
            targetFloors = "Floors 2 to 5",
            parameterReductionPercent = 14.0,
            currentMonthlyKwh = 145000.0,
            projectedMonthlyKwh = 136880.0,
            monthlyKwhSaved = 8120.0,
            monthlyCostSaved = 101500.0,
            annualCostSaved = 1218000.0,
            monthlyCo2SavedKg = 6658.4,
            annualCo2SavedTonnes = 79.9,
            isCustom = false
        ),
        WhatIfScenario(
            id = "SCENARIO_03",
            title = "Smart Occupancy-Gated Lighting & VAV",
            description = "Automate lighting shutoff and ramp VAV air handlers to minimum CFM when zero occupancy is detected for >15 minutes.",
            targetSubsystem = "Lighting & HVAC",
            targetFloors = "Floor 3 & Floor 4",
            parameterReductionPercent = 12.5,
            currentMonthlyKwh = 145000.0,
            projectedMonthlyKwh = 138000.0,
            monthlyKwhSaved = 7000.0,
            monthlyCostSaved = 67200.0,
            annualCostSaved = 806400.0,
            monthlyCo2SavedKg = 5740.0,
            annualCo2SavedTonnes = 68.8,
            isCustom = false
        )
    )

    fun getBigQueryTables(): List<com.example.data.model.PipelineTableInfo> = listOf(
        com.example.data.model.PipelineTableInfo(
            tableName = "raw_energy_data",
            description = "ASHRAE Great Energy Predictor III primary electric meter feed (15-min intervals)",
            rowCount = 1284500,
            lastSyncTime = "Realtime Sync (Active)",
            schemaPreview = "timestamp: TIMESTAMP, building_id: STRING, meter_reading: FLOAT64, meter_type: INT64"
        ),
        com.example.data.model.PipelineTableInfo(
            tableName = "building_metadata",
            description = "Commercial facility square footage, primary use, floor count, HVAC specs",
            rowCount = 1413,
            lastSyncTime = "Static Dimension Table",
            schemaPreview = "building_id: STRING, site_id: STRING, primary_use: STRING, floor_count: INT64, square_feet: INT64"
        ),
        com.example.data.model.PipelineTableInfo(
            tableName = "environmental_data",
            description = "ASHRAE weather station + synthetic enthalpy, wet bulb & outdoor humidity index",
            rowCount = 452100,
            lastSyncTime = "10 min ago",
            schemaPreview = "timestamp: TIMESTAMP, site_id: STRING, air_temperature: FLOAT64, cloud_coverage: FLOAT64, humidity: FLOAT64"
        ),
        com.example.data.model.PipelineTableInfo(
            tableName = "occupancy_data",
            description = "PIR and turnstile badge telemetry per floor and zone",
            rowCount = 874000,
            lastSyncTime = "Realtime Stream",
            schemaPreview = "timestamp: TIMESTAMP, building_id: STRING, floor_id: INT64, actual_occupancy: INT64, expected_occupancy: INT64"
        ),
        com.example.data.model.PipelineTableInfo(
            tableName = "energy_predictions_bqml",
            description = "BigQuery ML Boosted Tree Regressor predictions & deviation bounds",
            rowCount = 1284500,
            lastSyncTime = "Hourly Model Inference",
            schemaPreview = "timestamp: TIMESTAMP, building_id: STRING, predicted_kwh: FLOAT64, upper_bound: FLOAT64, lower_bound: FLOAT64, anomaly_score: FLOAT64"
        )
    )
}
