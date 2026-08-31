package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BuildingMetadata
import com.example.data.model.EnergyAnomaly
import com.example.data.model.FloorTelemetry
import com.example.data.model.WhatIfScenario
import kotlinx.coroutines.flow.Flow

@Dao
interface EnergyDao {

    // Buildings
    @Query("SELECT * FROM buildings ORDER BY name ASC")
    fun getAllBuildings(): Flow<List<BuildingMetadata>>

    @Query("SELECT * FROM buildings WHERE id = :id LIMIT 1")
    suspend fun getBuildingById(id: String): BuildingMetadata?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuildings(buildings: List<BuildingMetadata>)

    // Telemetry
    @Query("SELECT * FROM floor_telemetry WHERE buildingId = :buildingId ORDER BY timestamp ASC")
    fun getTelemetryForBuilding(buildingId: String): Flow<List<FloorTelemetry>>

    @Query("SELECT * FROM floor_telemetry WHERE buildingId = :buildingId AND floorNumber = :floorNumber ORDER BY timestamp ASC")
    fun getTelemetryForFloor(buildingId: String, floorNumber: Int): Flow<List<FloorTelemetry>>

    @Query("SELECT * FROM floor_telemetry ORDER BY timestamp DESC LIMIT 200")
    fun getRecentTelemetry(): Flow<List<FloorTelemetry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTelemetry(records: List<FloorTelemetry>)

    // Anomalies
    @Query("SELECT * FROM energy_anomalies ORDER BY timestamp DESC")
    fun getAllAnomalies(): Flow<List<EnergyAnomaly>>

    @Query("SELECT * FROM energy_anomalies WHERE id = :id LIMIT 1")
    suspend fun getAnomalyById(id: String): EnergyAnomaly?

    @Query("SELECT * FROM energy_anomalies WHERE buildingId = :buildingId ORDER BY timestamp DESC")
    fun getAnomaliesForBuilding(buildingId: String): Flow<List<EnergyAnomaly>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnomalies(anomalies: List<EnergyAnomaly>)

    @Update
    suspend fun updateAnomaly(anomaly: EnergyAnomaly)

    // What-If Scenarios
    @Query("SELECT * FROM what_if_scenarios ORDER BY createdAt DESC")
    fun getAllScenarios(): Flow<List<WhatIfScenario>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScenario(scenario: WhatIfScenario)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScenarios(scenarios: List<WhatIfScenario>)

    @Query("DELETE FROM what_if_scenarios WHERE id = :id")
    suspend fun deleteScenario(id: String)
}
