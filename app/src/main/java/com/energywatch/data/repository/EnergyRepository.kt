package com.energywatch.data.repository

import com.energywatch.data.model.EnergyData
import com.energywatch.data.model.EnergySource
import com.energywatch.util.DataGenerator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

class EnergyRepository {
    private val dataGenerator = DataGenerator()

    // Generates a flow of energy data at specified intervals
    fun getEnergyDataFlow(intervalMillis: Long = 1000): Flow<EnergyData> = flow {
        while (true) {
            emit(dataGenerator.generateEnergyData())
            delay(intervalMillis)
        }
    }

    // Get current energy data snapshot
    fun getCurrentEnergyData(): EnergyData {
        return dataGenerator.generateEnergyData()
    }

    // Get historical energy data for the last 24 hours (simulated)
    fun getHistoricalEnergyData(hours: Int = 24): List<EnergyData> {
        val now = System.currentTimeMillis()
        val hourInMillis = 60 * 60 * 1000

        return List(hours) { hour ->
            val timestamp = now - (hour * hourInMillis)
            dataGenerator.generateEnergyData(timestamp = timestamp)
        }
    }
}
#!/usr/bin/env kotlin

