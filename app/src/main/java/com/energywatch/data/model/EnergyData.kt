package com.energywatch.data.model

data class EnergyData(
    val batteryLevel: Int, // Battery percentage (40-90%)
    val solarEnergy: Float, // Solar energy in mW (2-15mW)
    val kineticEnergy: Float, // Kinetic energy in mW (1-10mW)
    val thermalEnergy: Float, // Thermal energy in mW (0.5-5mW)
    val timestamp: Long = System.currentTimeMillis(),
    val activeSource: EnergySource = EnergySource.NONE
)

enum class EnergySource {
    SOLAR, KINETIC, THERMAL, NONE
}
