package com.energywatch.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.energywatch.data.model.EnergyData
import com.energywatch.data.repository.EnergyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {
    private val energyRepository = EnergyRepository()

    private val _energyData = MutableStateFlow<EnergyData?>(null)
    val energyData: StateFlow<EnergyData?> = _energyData.asStateFlow()

    private val _totalHarvestedEnergy = MutableStateFlow(0f)
    val totalHarvestedEnergy: StateFlow<Float> = _totalHarvestedEnergy.asStateFlow()

    private var refreshInterval = 1000L // 1 second default

    init {
        startDataCollection()
    }

    private fun startDataCollection() {
        viewModelScope.launch {
            energyRepository.getEnergyDataFlow(refreshInterval).collect { data ->
                _energyData.value = data

                // Accumulate harvested energy (simplified for simulation)
                val harvestedInLastSecond = (data.solarEnergy + data.kineticEnergy + data.thermalEnergy) / 3600f
                _totalHarvestedEnergy.value = _totalHarvestedEnergy.value + harvestedInLastSecond
            }
        }
    }

    fun setRefreshInterval(intervalMillis: Long) {
        refreshInterval = intervalMillis
        // Restart data collection with new interval
        startDataCollection()
    }
}
