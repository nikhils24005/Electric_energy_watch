package com.energywatch.data.model

data class ChargingSession(
    val id: Long = System.currentTimeMillis(),
    val deviceName: String,
    val startTime: Long,
    val endTime: Long? = null,
    val initialCharge: Int,
    val finalCharge: Int? = null,
    val energyTransferred: Float? = null // in mAh
)
