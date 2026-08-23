package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekBlue
import com.example.ui.theme.SleekBlueDark
import com.example.ui.theme.SleekBlueLight
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekBorderLight
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekIndigo
import com.example.ui.theme.SleekPillBg
import com.example.ui.theme.SleekPillBorder
import com.example.ui.theme.SleekPillText
import com.example.ui.theme.SleekPurple
import com.example.ui.theme.SleekRed
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceElevated
import com.example.ui.theme.SleekTextBody
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import com.example.ui.theme.SleekTextTertiary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceControlCard(
    deviceStatus: DeviceStatus,
    onToggleFlashlight: (Boolean) -> Unit,
    onToggleSos: () -> Unit,
    onSetVolume: (Int) -> Unit,
    onSetRingerMode: (RingerMode) -> Unit,
    onOpenSetting: (String) -> Unit,
    onActionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var volumeSliderValue by remember(deviceStatus.mediaVolumePercent) {
        mutableFloatStateOf(deviceStatus.mediaVolumePercent.toFloat())
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SleekSurface),
        border = BorderStroke(1.dp, SleekBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("device_control_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Title Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(Brush.linearGradient(listOf(SleekBlueLight, SleekIndigo)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Device Control",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Device Hardware & Controls",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextPrimary
                    )
                }

                // Battery Chip
                Box(
                    modifier = Modifier
                        .background(
                            if (deviceStatus.isCharging) Color(0xFFD1FAE5) else SleekSurfaceElevated,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.BatteryChargingFull,
                            contentDescription = "Battery",
                            tint = if (deviceStatus.isCharging) SleekGreen else SleekBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${deviceStatus.batteryPercentage}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (deviceStatus.isCharging) Color(0xFF065F46) else SleekTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Flashlight & SOS Strobe Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Torch Switch Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (deviceStatus.isFlashlightOn) Color(0xFFEFF6FF) else SleekSurfaceElevated
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (deviceStatus.isFlashlightOn) Color(0xFF93C5FD) else SleekBorderLight
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (deviceStatus.isFlashlightOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                contentDescription = "Flashlight",
                                tint = if (deviceStatus.isFlashlightOn) SleekAmber else SleekTextTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Torch", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SleekTextPrimary)
                                Text(if (deviceStatus.isFlashlightOn) "ON" else "OFF", fontSize = 11.sp, color = if (deviceStatus.isFlashlightOn) SleekBlueDark else SleekTextSecondary)
                            }
                        }
                        Switch(
                            checked = deviceStatus.isFlashlightOn,
                            onCheckedChange = { onToggleFlashlight(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SleekBlue
                            ),
                            modifier = Modifier.testTag("flashlight_switch")
                        )
                    }
                }

                // SOS Strobe Button Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (deviceStatus.isSosActive) Color(0xFFFEF2F2) else SleekSurfaceElevated
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (deviceStatus.isSosActive) Color(0xFFFECACA) else SleekBorderLight
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "SOS Strobe",
                                tint = if (deviceStatus.isSosActive) SleekRed else SleekTextTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("SOS Strobe", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SleekTextPrimary)
                                Text(if (deviceStatus.isSosActive) "Pulsing" else "Ready", fontSize = 11.sp, color = if (deviceStatus.isSosActive) SleekRed else SleekTextSecondary)
                            }
                        }
                        Button(
                            onClick = onToggleSos,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (deviceStatus.isSosActive) SleekRed else Color(0xFFF1F5F9),
                                contentColor = if (deviceStatus.isSosActive) Color.White else SleekTextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(34.dp).testTag("sos_button")
                        ) {
                            Text(if (deviceStatus.isSosActive) "Stop" else "SOS", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Volume & Audio Slider
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurfaceElevated),
                border = BorderStroke(1.dp, SleekBorderLight)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (volumeSliderValue == 0f) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                                contentDescription = "Volume",
                                tint = SleekBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Media Volume", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = SleekTextPrimary)
                        }
                        Text("${volumeSliderValue.toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekBlueDark)
                    }
                    Slider(
                        value = volumeSliderValue,
                        onValueChange = { volumeSliderValue = it },
                        onValueChangeFinished = { onSetVolume(volumeSliderValue.toInt()) },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = SleekBlue,
                            activeTrackColor = SleekBlue,
                            inactiveTrackColor = SleekBorder
                        ),
                        modifier = Modifier.testTag("volume_slider")
                    )

                    // Ringer Mode Selector Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RingerModeChip(
                            label = "Normal",
                            icon = Icons.Default.Notifications,
                            isSelected = deviceStatus.ringerMode == RingerMode.NORMAL,
                            onClick = { onSetRingerMode(RingerMode.NORMAL) },
                            modifier = Modifier.weight(1f)
                        )
                        RingerModeChip(
                            label = "Vibrate",
                            icon = Icons.Default.Vibration,
                            isSelected = deviceStatus.ringerMode == RingerMode.VIBRATE,
                            onClick = { onSetRingerMode(RingerMode.VIBRATE) },
                            modifier = Modifier.weight(1f)
                        )
                        RingerModeChip(
                            label = "Silent",
                            icon = Icons.Default.NotificationsOff,
                            isSelected = deviceStatus.ringerMode == RingerMode.SILENT,
                            onClick = { onSetRingerMode(RingerMode.SILENT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Quick System Toggles & Launcher Grid
            Text(
                text = "Quick System Controls",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = SleekTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickLauncherChip(
                    icon = Icons.Default.Wifi,
                    label = "Wi-Fi",
                    onClick = { onOpenSetting(Settings.ACTION_WIFI_SETTINGS) }
                )
                QuickLauncherChip(
                    icon = Icons.Default.Bluetooth,
                    label = "Bluetooth",
                    onClick = { onOpenSetting(Settings.ACTION_BLUETOOTH_SETTINGS) }
                )
                QuickLauncherChip(
                    icon = Icons.Default.BrightnessMedium,
                    label = "Display",
                    onClick = { onOpenSetting(Settings.ACTION_DISPLAY_SETTINGS) }
                )
                QuickLauncherChip(
                    icon = Icons.Default.CameraAlt,
                    label = "Camera",
                    onClick = { onActionClick("open camera") }
                )
                QuickLauncherChip(
                    icon = Icons.Default.PhotoLibrary,
                    label = "Gallery",
                    onClick = { onActionClick("open gallery") }
                )
                QuickLauncherChip(
                    icon = Icons.Default.Alarm,
                    label = "Alarm",
                    onClick = { onActionClick("set alarm for 7:00 AM") }
                )
                QuickLauncherChip(
                    icon = Icons.Default.HourglassBottom,
                    label = "Timer",
                    onClick = { onActionClick("set timer for 5 minutes") }
                )
                QuickLauncherChip(
                    icon = Icons.Default.Phone,
                    label = "Dialer",
                    onClick = { onActionClick("call ") }
                )
                QuickLauncherChip(
                    icon = Icons.Default.Navigation,
                    label = "Maps",
                    onClick = { onActionClick("navigate to work") }
                )
                QuickLauncherChip(
                    icon = Icons.Default.Search,
                    label = "Search",
                    onClick = { onActionClick("search news") }
                )
            }
        }
    }
}

@Composable
private fun RingerModeChip(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        if (isSelected) SleekPillBg else SleekSurface,
        label = "ringer_bg"
    )
    val contentColor = if (isSelected) SleekPillText else SleekTextSecondary

    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = containerColor),
        border = BorderStroke(1.dp, if (isSelected) SleekPillBorder else SleekBorder),
        modifier = modifier.height(38.dp).testTag("ringer_mode_$label")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = contentColor)
        }
    }
}

@Composable
private fun QuickLauncherChip(
    icon: ImageVector,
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
        modifier = Modifier.height(36.dp).testTag("quick_launcher_$label")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = SleekBlue, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = SleekTextPrimary)
        }
    }
}
