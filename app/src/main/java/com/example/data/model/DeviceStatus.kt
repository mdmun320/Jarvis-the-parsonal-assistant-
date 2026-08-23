package com.example.data.model

data class DeviceStatus(
    val batteryPercentage: Int = 100,
    val isCharging: Boolean = false,
    val batteryHealth: String = "Good",
    val batteryTemperature: Float = 25.0f,
    val isPowerSaveMode: Boolean = false,
    val isFlashlightOn: Boolean = false,
    val isSosActive: Boolean = false,
    val mediaVolumePercent: Int = 70,
    val ringVolumePercent: Int = 80,
    val alarmVolumePercent: Int = 90,
    val ringerMode: RingerMode = RingerMode.NORMAL,
    val isConnectedToNetwork: Boolean = true,
    val deviceModel: String = "Android Device",
    val androidVersion: String = "Android 15",
    val freeStorageGB: Float = 32.5f,
    val totalStorageGB: Float = 128.0f,
    val memoryUsagePercent: Int = 45
)

enum class RingerMode {
    NORMAL,
    VIBRATE,
    SILENT
}
