package com.energywatch.util

import com.energywatch.data.model.EnergyData
import com.energywatch.data.model.EnergySource
import kotlin.random.Random

class DataGenerator {
    // Constants for energy simulation
    private val BATTERY_MIN = 40
    private val BATTERY_MAX = 90
    private val SOLAR_MIN = 2.0f
    private val SOLAR_MAX = 15.0f
    private val KINETIC_MIN = 1.0f
    private val KINETIC_MAX = 10.0f
    private val THERMAL_MIN = 0.5f
    private val THERMAL_MAX = 5.0f

    // Generate random energy data
    fun generateEnergyData(timestamp: Long = System.currentTimeMillis()): EnergyData {
        val batteryLevel = Random.nextInt(BATTERY_MIN, BATTERY_MAX + 1)
        val solarEnergy = Random.nextFloat() * (SOLAR_MAX - SOLAR_MIN) + SOLAR_MIN
        val kineticEnergy = Random.nextFloat() * (KINETIC_MAX - KINETIC_MIN) + KINETIC_MIN
        val thermalEnergy = Random.nextFloat() * (THERMAL_MAX - THERMAL_MIN) + THERMAL_MIN

        // Determine which source is currently most active
        val activeSource = when {
            solarEnergy > kineticEnergy && solarEnergy > thermalEnergy -> EnergySource.SOLAR
            kineticEnergy > solarEnergy && kineticEnergy > thermalEnergy -> EnergySource.KINETIC
            thermalEnergy > solarEnergy && thermalEnergy > kineticEnergy -> EnergySource.THERMAL
            else -> EnergySource.SOLAR // Default to solar if there's a tie
        }

        return EnergyData(
            batteryLevel = batteryLevel,
            solarEnergy = solarEnergy,
            kineticEnergy = kineticEnergy,
            thermalEnergy = thermalEnergy,
            timestamp = timestamp,
            activeSource = activeSource
        )
    }
}
