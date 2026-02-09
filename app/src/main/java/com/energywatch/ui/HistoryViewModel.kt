package com.energywatch.ui.history

import androidx.lifecycle.ViewModel
import com.energywatch.data.model.ChargingSession
import com.energywatch.data.repository.SessionRepository
import kotlinx.coroutines.flow.StateFlow

class HistoryViewModel : ViewModel() {
    private val sessionRepository = SessionRepository()

    // Directly expose the sessions from the repository
    val chargingSessions: StateFlow<List<ChargingSession>> = sessionRepository.sessions

    // Filter sessions by date range
    fun getSessionsByDateRange(startTime: Long, endTime: Long): List<ChargingSession> {
        return chargingSessions.value.filter { session ->
            session.startTime in startTime..endTime
        }
    }

    // Get total energy transferred in a date range
    fun getTotalEnergyTransferred(startTime: Long, endTime: Long): Float {
        return getSessionsByDateRange(startTime, endTime)
            .mapNotNull { it.energyTransferred }
            .sum()
    }
}
