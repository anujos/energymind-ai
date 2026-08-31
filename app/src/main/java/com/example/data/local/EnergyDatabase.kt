package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.BuildingMetadata
import com.example.data.model.EnergyAnomaly
import com.example.data.model.FloorTelemetry
import com.example.data.model.WhatIfScenario

@Database(
    entities = [
        BuildingMetadata::class,
        FloorTelemetry::class,
        EnergyAnomaly::class,
        WhatIfScenario::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EnergyDatabase : RoomDatabase() {
    abstract fun energyDao(): EnergyDao

    companion object {
        @Volatile
        private var INSTANCE: EnergyDatabase? = null

        fun getInstance(context: Context): EnergyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EnergyDatabase::class.java,
                    "energymind_energy_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
