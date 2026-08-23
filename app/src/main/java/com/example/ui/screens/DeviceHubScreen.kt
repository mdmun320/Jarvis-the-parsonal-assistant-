package com.example.ui.screens

import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeviceStatus
import com.example.data.model.RingerMode
import com.example.ui.components.DeviceControlCard
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekBlue
import com.example.ui.theme.SleekBlueDark
import com.example.ui.theme.SleekBlueLight
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekIndigo
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceElevated
import com.example.ui.theme.SleekTextBody
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import com.example.ui.theme.SleekTextTertiary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceHubScreen(
    deviceStatus: DeviceStatus,
    onToggleFlashlight: (Boolean) -> Unit,
    onToggleSos: () -> Unit,
    onSetVolume: (Int) -> Unit,
    onSetRingerMode: (RingerMode) -> Unit,
    onOpenSetting: (String) -> Unit,
    onExecuteAction: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Device Control Hub",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Real-time hardware telemetry & system control",
                        fontSize = 12.sp,
                        color = SleekTextSecondary
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(38.dp)
                        .background(SleekSurface, CircleShape)
                        .testTag("refresh_device_hub")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = SleekBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 1. Interactive Device Controls (Flashlight, Volume, Ringer, Shortcuts)
        item {
            DeviceControlCard(
                deviceStatus = deviceStatus,
                onToggleFlashlight = onToggleFlashlight,
                onToggleSos = onToggleSos,
                onSetVolume = onSetVolume,
                onSetRingerMode = onSetRingerMode,
                onOpenSetting = onOpenSetting,
                onActionClick = onExecuteAction
            )
        }

        // 2. Hardware Diagnostics Telemetry Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("diagnostics_card")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(Brush.linearGradient(listOf(SleekBlueLight, SleekIndigo)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = "Diagnostics",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Hardware Telemetry & Metrics",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2x2 Telemetry Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryMetricItem(
                            icon = Icons.Default.BatteryChargingFull,
                            label = "Battery Health",
                            value = deviceStatus.batteryHealth,
                            detail = "${deviceStatus.batteryPercentage}% • ${if (deviceStatus.isCharging) "Charging" else "Discharging"}",
                            color = if (deviceStatus.isCharging) SleekGreen else SleekBlue,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryMetricItem(
                            icon = Icons.Default.DeviceThermostat,
                            label = "Temperature",
                            value = "${deviceStatus.batteryTemperature}°C",
                            detail = "Normal Thermal State",
                            color = if (deviceStatus.batteryTemperature > 38f) SleekAmber else SleekBlueDark,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryMetricItem(
                            icon = Icons.Default.SdStorage,
                            label = "Device Storage",
                            value = "${deviceStatus.freeStorageGB} GB Free",
                            detail = "of ${deviceStatus.totalStorageGB} GB total",
                            color = SleekIndigo,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryMetricItem(
                            icon = Icons.Default.PhoneAndroid,
                            label = "System Version",
                            value = deviceStatus.androidVersion.substringBefore(" ("),
                            detail = deviceStatus.deviceModel,
                            color = SleekGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Storage Progress Bar
                    val usedStorageRatio = ((deviceStatus.totalStorageGB - deviceStatus.freeStorageGB) / deviceStatus.totalStorageGB.coerceAtLeast(1f)).coerceIn(0f, 1f)
                    Text(
                        text = "Internal Storage Usage: ${(usedStorageRatio * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SleekTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { usedStorageRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = SleekBlue,
                        trackColor = SleekSurfaceElevated
                    )
                }
            }
        }

        // 3. System Access & Android Settings Hub
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = BorderStroke(1.dp, SleekBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "System Settings Direct Links",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingButton(label = "Main Settings", onClick = { onOpenSetting(Settings.ACTION_SETTINGS) })
                        SettingButton(label = "Network & Wi-Fi", onClick = { onOpenSetting(Settings.ACTION_WIFI_SETTINGS) })
                        SettingButton(label = "Bluetooth", onClick = { onOpenSetting(Settings.ACTION_BLUETOOTH_SETTINGS) })
                        SettingButton(label = "Display & Screen", onClick = { onOpenSetting(Settings.ACTION_DISPLAY_SETTINGS) })
                        SettingButton(label = "Sound & Vibration", onClick = { onOpenSetting(Settings.ACTION_SOUND_SETTINGS) })
                        SettingButton(label = "Battery Saver", onClick = { onOpenSetting(Settings.ACTION_BATTERY_SAVER_SETTINGS) })
                        SettingButton(label = "Location & GPS", onClick = { onOpenSetting(Settings.ACTION_LOCATION_SOURCE_SETTINGS) })
                        SettingButton(label = "Airplane Mode", onClick = { onOpenSetting(Settings.ACTION_AIRPLANE_MODE_SETTINGS) })
                        SettingButton(label = "Do Not Disturb", onClick = { onOpenSetting(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) })
                        SettingButton(label = "Applications", onClick = { onOpenSetting(Settings.ACTION_APPLICATION_SETTINGS) })
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun TelemetryMetricItem(
    icon: ImageVector,
    label: String,
    value: String,
    detail: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SleekSurfaceElevated,
        border = BorderStroke(1.dp, SleekBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = label, fontSize = 11.sp, color = SleekTextTertiary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SleekTextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = detail, fontSize = 11.sp, color = color)
        }
    }
}

@Composable
private fun SettingButton(
    label: String,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = SleekSurfaceElevated,
            contentColor = SleekTextPrimary
        ),
        border = BorderStroke(1.dp, SleekBorder),
        modifier = Modifier.height(36.dp).testTag("setting_btn_$label")
    ) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = SleekTextPrimary)
    }
}
