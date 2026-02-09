package com.energywatch.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.energywatch.data.model.EnergyData
import com.energywatch.data.repository.EnergyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class StatsViewModel : ViewModel() {
    private val energyRepository = EnergyRepository()

    private val _hourlyData = MutableStateFlow<List<EnergyData>>(emptyList())
    val hourlyData: StateFlow<List<EnergyData>> = _hourlyData.asStateFlow()

    private val _dailyData = MutableStateFlow<List<EnergyData>>(emptyList())
    val dailyData: StateFlow<List<EnergyData>> = _dailyData.asStateFlow()

    private val _weeklyData = MutableStateFlow<List<EnergyData>>(emptyList())
    val weeklyData: StateFlow<List<EnergyData>> = _weeklyData.asStateFlow()

    init {
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch {
            // Load simulated hourly data (last 24 hours)
            _hourlyData.value = energyRepository.getHistoricalEnergyData(24)

            // Load simulated daily data (last 7 days, one data point per day)
            _dailyData.value = generateDailyData()

            // Load simulated weekly data (last 4 weeks, one data point per week)
            _weeklyData.value = generateWeeklyData()
        }
    }

    fun getSourceContribution(): Map<String, Float> {
        val hourlyStats = _hourlyData.value
        if (hourlyStats.isEmpty()) return emptyMap()

        // Calculate average contribution of each source
        val totalSolar = hourlyStats.sumOf { it.solarEnergy.toDouble() }.toFloat()
        val totalKinetic = hourlyStats.sumOf { it.kineticEnergy.toDouble() }.toFloat()
        val totalThermal = hourlyStats.sumOf { it.thermalEnergy.toDouble() }.toFloat()

        val total = totalSolar + totalKinetic + totalThermal

        return mapOf(
            "Solar" to (totalSolar / total) * 100,
            "Kinetic" to (totalKinetic / total) * 100,
            "Thermal" to (totalThermal / total) * 100
        )
    }

    private fun generateDailyData(): List<EnergyData> {
        val calendar = Calendar.getInstance()
        val now = calendar.timeInMillis
        val dayInMillis = 24 * 60 * 60 * 1000

        return List(7) { day ->
            val timestamp = now - (day * dayInMillis)
            energyRepository.getCurrentEnergyData().copy(timestamp = timestamp)
        }
    }

    private fun generateWeeklyData(): List<EnergyData> {
        val calendar = Calendar.getInstance()
        val now = calendar.timeInMillis
        val weekInMillis = 7 * 24 * 60 * 60 * 1000L

        return List(4) { week ->
            val timestamp = now - (week * weekInMillis)
            energyRepository.getCurrentEnergyData().copy(timestamp = timestamp)
        }
    }
}
