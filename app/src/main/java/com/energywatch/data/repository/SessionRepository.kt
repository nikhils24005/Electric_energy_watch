package com.energywatch.data.repository

import com.energywatch.data.model.ChargingSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class SessionRepository {
    private val _sessions = MutableStateFlow<List<ChargingSession>>(emptyList())
    val sessions: StateFlow<List<ChargingSession>> = _sessions.asStateFlow()

    // Sample device names for simulation
    private val deviceNames = listOf(
        "OnePlus 10R", "Samsung Galaxy S22", "iPhone 13", "Google Pixel 6",
        "Xiaomi 12", "Nothing Phone (1)", "Oppo Find X5", "Vivo X80"
    )

    init {
        // Generate some sample history data
        val sampleSessions = List(10) { id ->
            val startTime = System.currentTimeMillis() - Random.nextLong(1, 7) * 24 * 60 * 60 * 1000
            val duration = Random.nextLong(15, 120) * 60 * 1000
            val initialCharge = Random.nextInt(5, 40)
            val finalCharge = initialCharge + Random.nextInt(10, 60)
            val energy = Random.nextInt(100, 2000).toFloat()

            ChargingSession(
                id = id.toLong(),
                deviceName = deviceNames.random(),
                startTime = startTime,
                endTime = startTime + duration,
                initialCharge = initialCharge,
                finalCharge = finalCharge,
                energyTransferred = energy
            )
        }.sortedByDescending { it.startTime }

        _sessions.value = sampleSessions
    }

    // Start a new charging session
    fun startSession(deviceName: String, initialCharge: Int): ChargingSession {
        val session = ChargingSession(
            deviceName = deviceName,
            startTime = System.currentTimeMillis(),
            initialCharge = initialCharge
        )

        _sessions.value = listOf(session) + _sessions.value
        return session
    }

    // End an active charging session
    fun endSession(sessionId: Long, finalCharge: Int, energyTransferred: Float) {
        val updatedSessions = _sessions.value.map { session ->
            if (session.id == sessionId) {
                session.copy(
                    endTime = System.currentTimeMillis(),
                    finalCharge = finalCharge,
                    energyTransferred = energyTransferred
                )
            } else {
                session
            }
        }

        _sessions.value = updatedSessions
    }

    // Get active charging session if any
    fun getActiveSession(): ChargingSession? {
        return _sessions.value.find { it.endTime == null }
    }
}
#!/usr/bin/env kotlin

