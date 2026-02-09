package com.energywatch.util

import java.text.DecimalFormat

class EnergyConverter {
    companion object {
        // Convert milliwatts to a formatted string with units
        fun formatEnergy(milliwatts: Float): String {
            val df = DecimalFormat("#.##")
            return when {
                milliwatts < 1 -> "${df.format(milliwatts * 1000)}μW"
                milliwatts < 1000 -> "${df.format(milliwatts)}mW"
                else -> "${df.format(milliwatts / 1000)}W"
            }
        }

        // Calculate total energy in mAh (simplified conversion for simulation)
        fun calculateMah(milliwatts: Float, hours: Float): Float {
            // Assuming 5V system for simplified conversion
            // mAh = mWh / V
            val milliwattHours = milliwatts * hours
            return milliwattHours / 5f
        }

        // Format duration from milliseconds
        fun formatDuration(milliseconds: Long): String {
            val seconds = milliseconds / 1000
            val minutes = seconds / 60
            val hours = minutes / 60

            return when {
                hours > 0 -> "${hours}h ${minutes % 60}m"
                minutes > 0 -> "${minutes}m ${seconds % 60}s"
                else -> "${seconds}s"
            }
        }
    }
}
