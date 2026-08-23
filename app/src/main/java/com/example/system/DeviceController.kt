package com.example.system

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import com.example.data.model.DeviceStatus
import com.example.data.model.RingerMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class DeviceController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    
    private var cameraIdWithFlash: String? = null
    private var isTorchOn = false
    private var sosJob: Job? = null

    init {
        findCameraWithFlash()
    }

    private fun findCameraWithFlash() {
        try {
            cameraManager?.cameraIdList?.forEach { id ->
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) ?: false
                val isFacingBack = characteristics.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                if (hasFlash && isFacingBack && cameraIdWithFlash == null) {
                    cameraIdWithFlash = id
                }
            }
            if (cameraIdWithFlash == null && cameraManager?.cameraIdList?.isNotEmpty() == true) {
                cameraIdWithFlash = cameraManager.cameraIdList[0]
            }
        } catch (e: Exception) {
            Log.e("DeviceController", "Error finding camera", e)
        }
    }

    fun toggleFlashlight(turnOn: Boolean? = null): Boolean {
        sosJob?.cancel()
        val targetState = turnOn ?: !isTorchOn
        val camId = cameraIdWithFlash ?: "0"
        return try {
            cameraManager?.setTorchMode(camId, targetState)
            isTorchOn = targetState
            vibrate(50)
            true
        } catch (e: Exception) {
            Log.e("DeviceController", "Error toggling flashlight", e)
            false
        }
    }

    fun isFlashlightActive(): Boolean = isTorchOn

    fun startSosStrobe(scope: CoroutineScope, onStrobeToggle: (Boolean) -> Unit = {}): Boolean {
        val camId = cameraIdWithFlash ?: "0"
        sosJob?.cancel()
        
        sosJob = scope.launch(Dispatchers.Default) {
            try {
                // SOS pattern: 3 short, 3 long, 3 short
                val morseTimes = listOf(
                    150L, 150L, 150L, 150L, 150L, 300L, // S
                    400L, 200L, 400L, 200L, 400L, 300L, // O
                    150L, 150L, 150L, 150L, 150L, 600L  // S
                )
                while (isActive) {
                    for (i in 0 until morseTimes.size step 2) {
                        if (!isActive) break
                        val onDuration = morseTimes[i]
                        val offDuration = morseTimes.getOrElse(i + 1) { 200L }

                        try {
                            cameraManager?.setTorchMode(camId, true)
                            isTorchOn = true
                            onStrobeToggle(true)
                        } catch (e: Exception) {}
                        delay(onDuration)

                        try {
                            cameraManager?.setTorchMode(camId, false)
                            isTorchOn = false
                            onStrobeToggle(false)
                        } catch (e: Exception) {}
                        delay(offDuration)
                    }
                }
            } catch (e: Exception) {
                Log.e("DeviceController", "SOS Strobe error", e)
            } finally {
                try {
                    cameraManager?.setTorchMode(camId, false)
                    isTorchOn = false
                    onStrobeToggle(false)
                } catch (e: Exception) {}
            }
        }
        return true
    }

    fun stopSosStrobe() {
        sosJob?.cancel()
        sosJob = null
        toggleFlashlight(false)
    }

    fun isSosRunning(): Boolean = sosJob?.isActive == true

    // --- Audio and Volume Control ---

    fun setMediaVolumePercent(percent: Int): Boolean {
        return setStreamVolumePercent(AudioManager.STREAM_MUSIC, percent)
    }

    fun setRingVolumePercent(percent: Int): Boolean {
        return setStreamVolumePercent(AudioManager.STREAM_RING, percent)
    }

    fun setAlarmVolumePercent(percent: Int): Boolean {
        return setStreamVolumePercent(AudioManager.STREAM_ALARM, percent)
    }

    private fun setStreamVolumePercent(streamType: Int, percent: Int): Boolean {
        val am = audioManager ?: return false
        val clampedPercent = percent.coerceIn(0, 100)
        val maxVolume = am.getStreamMaxVolume(streamType)
        val targetVolume = (maxVolume * (clampedPercent / 100f)).toInt().coerceIn(0, maxVolume)
        am.setStreamVolume(streamType, targetVolume, AudioManager.FLAG_SHOW_UI)
        vibrate(40)
        return true
    }

    fun getStreamVolumePercent(streamType: Int): Int {
        val am = audioManager ?: return 50
        val max = am.getStreamMaxVolume(streamType)
        if (max == 0) return 0
        val current = am.getStreamVolume(streamType)
        return ((current.toFloat() / max) * 100).toInt()
    }

    fun setRingerMode(mode: RingerMode): Boolean {
        val am = audioManager ?: return false
        try {
            when (mode) {
                RingerMode.NORMAL -> am.ringerMode = AudioManager.RINGER_MODE_NORMAL
                RingerMode.VIBRATE -> am.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                RingerMode.SILENT -> am.ringerMode = AudioManager.RINGER_MODE_SILENT
            }
            vibrate(50)
            return true
        } catch (e: Exception) {
            Log.e("DeviceController", "Could not set ringer mode", e)
            return false
        }
    }

    fun getRingerMode(): RingerMode {
        return when (audioManager?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> RingerMode.SILENT
            AudioManager.RINGER_MODE_VIBRATE -> RingerMode.VIBRATE
            else -> RingerMode.NORMAL
        }
    }

    // --- System Diagnostics & Status ---

    fun getDeviceStatus(): DeviceStatus {
        val batteryIntent = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale.toFloat()).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val temp = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 250) / 10.0f
        
        val healthCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
        val health = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheated"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failed"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Good"
        }

        val network = connectivityManager?.activeNetwork
        val capabilities = connectivityManager?.getNetworkCapabilities(network)
        val isConnected = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        // Storage stats
        val stat = StatFs(Environment.getDataDirectory().path)
        val bytesAvailable = stat.availableBlocksLong * stat.blockSizeLong
        val totalBytes = stat.blockCountLong * stat.blockSizeLong
        val freeGB = bytesAvailable / (1024f * 1024f * 1024f)
        val totalGB = totalBytes / (1024f * 1024f * 1024f)

        return DeviceStatus(
            batteryPercentage = batteryPct,
            isCharging = isCharging,
            batteryHealth = health,
            batteryTemperature = temp,
            isFlashlightOn = isTorchOn,
            isSosActive = isSosRunning(),
            mediaVolumePercent = getStreamVolumePercent(AudioManager.STREAM_MUSIC),
            ringVolumePercent = getStreamVolumePercent(AudioManager.STREAM_RING),
            alarmVolumePercent = getStreamVolumePercent(AudioManager.STREAM_ALARM),
            ringerMode = getRingerMode(),
            isConnectedToNetwork = isConnected,
            deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            freeStorageGB = String.format("%.1f", freeGB).toFloatOrNull() ?: 32.0f,
            totalStorageGB = String.format("%.1f", totalGB).toFloatOrNull() ?: 128.0f,
            memoryUsagePercent = 48
        )
    }

    // --- Intent Actions & System Shortcuts ---

    fun openSystemSettings(action: String): Boolean {
        return try {
            val intent = Intent(action).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(fallback)
                true
            } catch (ex: Exception) {
                false
            }
        }
    }

    fun dialPhoneNumber(phoneNumber: String): Boolean {
        return try {
            val cleanNumber = phoneNumber.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${if (cleanNumber.isNotBlank()) cleanNumber else ""}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e("DeviceController", "Could not dial", e)
            false
        }
    }

    fun sendSms(phoneNumber: String, message: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:${phoneNumber.ifBlank { "" }}")
                putExtra("sms_body", message)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e("DeviceController", "Could not open SMS", e)
            false
        }
    }

    fun sendEmail(email: String, subject: String, body: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:${email.ifBlank { "" }}")
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e("DeviceController", "Could not open Email", e)
            false
        }
    }

    fun setAlarm(hour: Int, minute: Int, message: String): Boolean {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hour)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                putExtra(AlarmClock.EXTRA_MESSAGE, message.ifBlank { "Omni Assistant Alarm" })
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e("DeviceController", "Could not set alarm", e)
            false
        }
    }

    fun setTimer(seconds: Int, message: String): Boolean {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                putExtra(AlarmClock.EXTRA_MESSAGE, message.ifBlank { "Omni Assistant Timer" })
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e("DeviceController", "Could not set timer", e)
            false
        }
    }

    fun openCamera(): Boolean {
        return try {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e("DeviceController", "Could not open camera", e)
            false
        }
    }

    fun openGallery(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                type = "image/*"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun openMaps(query: String): Boolean {
        return try {
            val uriStr = if (query.isNotBlank()) "geo:0,0?q=${Uri.encode(query)}" else "geo:0,0?q=directions"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun performWebSearch(query: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra(android.app.SearchManager.QUERY, query)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(browserIntent)
                true
            } catch (ex: Exception) {
                false
            }
        }
    }

    fun launchAppByName(appNameQuery: String): Boolean {
        val pm = context.packageManager
        val cleanQuery = appNameQuery.lowercase().trim()
        val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        
        for (appInfo in installedApps) {
            val appLabel = pm.getApplicationLabel(appInfo).toString().lowercase()
            if (appLabel.contains(cleanQuery) || appInfo.packageName.lowercase().contains(cleanQuery)) {
                val launchIntent = pm.getLaunchIntentForPackage(appInfo.packageName)
                if (launchIntent != null) {
                    launchIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(launchIntent)
                    return true
                }
            }
        }
        return false
    }

    fun openCalculator(): Boolean {
        return launchAppByName("calculator") || try {
            val intent = Intent().apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_APP_CALCULATOR)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            performWebSearch("calculator")
        }
    }

    fun openCalendar(): Boolean {
        return launchAppByName("calendar") || try {
            val intent = Intent().apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_APP_CALENDAR)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            performWebSearch("calendar")
        }
    }

    fun openClock(): Boolean {
        return launchAppByName("clock") || try {
            val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun vibrate(durationMs: Long = 60) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (e: Exception) {
            // ignore
        }
    }
}
