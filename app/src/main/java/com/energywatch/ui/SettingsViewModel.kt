package com.energywatch.ui.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel : ViewModel() {
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _refreshInterval = MutableStateFlow(1000L) // Default 1 second
    val refreshInterval: StateFlow<Long> = _refreshInterval.asStateFlow()

    private val _isBluetooth = MutableStateFlow(false)
    val isBluetooth: StateFlow<Boolean> = _isBluetooth.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setRefreshInterval(intervalMillis: Long) {
        _refreshInterval.value = intervalMillis
    }

    fun toggleBluetooth() {
        _isBluetooth.value = !_isBluetooth.value
    }
}
