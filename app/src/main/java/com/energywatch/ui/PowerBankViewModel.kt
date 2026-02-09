package com.energywatch.ui.powerbank

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.energywatch.data.model.ChargingSession
import com.energywatch.data.repository.EnergyRepository
import com.energywatch.data.repository.SessionRepository
import com.energywatch.util.EnergyConverter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class PowerBankViewModel : ViewModel() {
    private val sessionRepository = SessionRepository()
    private val energyRepository = EnergyRepository()

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging.asStateFlow()

    private val _currentSession = MutableStateFlow<ChargingSession?>(null)
    val currentSession: StateFlow<ChargingSession?> = _currentSession.asStateFlow()

    private val _elapsedTimeMs = MutableStateFlow(0L)
    val elapsedTimeMs: StateFlow<Long> = _elapsedTimeMs.asStateFlow()

    private val _transferredEnergy = MutableStateFlow(0f)
    val transferredEnergy: StateFlow<Float> = _transferredEnergy.asStateFlow()

    private val _currentDeviceCharge = MutableStateFlow(0)
    val currentDeviceCharge: StateFlow<Int> = _currentDeviceCharge.asStateFlow()

    private var timerJob: Job? = null

    // Start charging a device
    fun startCharging(deviceName: String) {
        if (_isCharging.value) return

        // Generate a random initial charge for the device
        val initialCharge = Random.nextInt(5, 40)
        _currentDeviceCharge.value = initialCharge

        // Start a new charging session
        val session = sessionRepository.startSession(deviceName, initialCharge)
        _currentSession.value = session
        _isCharging.value = true
        _elapsedTimeMs.value = 0L
        _transferredEnergy.value = 0f

        // Start the charging timer
        startChargingTimer()
    }

    // Stop charging the current device
    fun stopCharging() {
        if (!_isCharging.value) return

        timerJob?.cancel()
        _isCharging.value = false

        // End the current charging session
        _currentSession.value?.let { session ->
            sessionRepository.endSession(
                sessionId = session.id,
                finalCharge = _currentDeviceCharge.value,
                energyTransferred = _transferredEnergy.value
            )
        }

        _currentSession.value = null
    }

    private fun startChargingTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            val startTime = System.currentTimeMillis()

            while (_isCharging.value) {
                val currentTime = System.currentTimeMillis()
                _elapsedTimeMs.value = currentTime - startTime

                // Simulate energy transfer (simplified)
                val currentEnergyData = energyRepository.getCurrentEnergyData()
                val totalAvailableEnergy = currentEnergyData.solarEnergy +
                        currentEnergyData.kineticEnergy +
                        currentEnergyData.thermalEnergy

                // Convert to mAh for simulation (assuming constant voltage)
                val energyTransferPerSecond = EnergyConverter.calculateMah(totalAvailableEnergy, 1f/3600f)
                _transferredEnergy.value += energyTransferPerSecond

                // Update device charge level
                if (_currentDeviceCharge.value < 100) {
                    // Simulate charge increase (very simplified)
                    if (_elapsedTimeMs.value % 5000 == 0L) { // Every 5 seconds
                        _currentDeviceCharge.value += 1
                    }
                } else {
                    // Device fully charged
                    stopCharging()
                }

                delay(1000) // Update every second
            }
        }
    }
}
