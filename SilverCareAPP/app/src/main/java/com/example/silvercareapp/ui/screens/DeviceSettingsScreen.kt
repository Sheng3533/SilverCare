package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.data.model.DeviceSettingsRequest
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.R
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.AppSwitch
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.StatusDot
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.DeviceViewModel

@Composable
fun DeviceSettingsScreen(
    onBack: () -> Unit,
    deviceViewModel: DeviceViewModel,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    // 各设置开关状态（来自设备后端设置，切换即下发）
    var heartRate by remember { mutableStateOf(true) }
    var fallDetect by remember { mutableStateOf(true) }
    var sleepMonitor by remember { mutableStateOf(true) }
    var gpsLocation by remember { mutableStateOf(false) }
    var sosCall by remember { mutableStateOf(true) }
    var callAlert by remember { mutableStateOf(true) }
    var medicationVibration by remember { mutableStateOf(true) }
    var raiseToWake by remember { mutableStateOf(true) }
    // 跌倒检测灵敏度
    var sensitivity by remember { mutableStateOf(1) }
    val sensitivityOptions = listOf("低", "中", "高")
    var showUnbindDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val devices by deviceViewModel.devices.collectAsStateWithLifecycle()
    val unbindSuccess by deviceViewModel.unbindSuccess.collectAsStateWithLifecycle()
    val error by deviceViewModel.error.collectAsStateWithLifecycle()

    val device = devices.firstOrNull()
    val deviceId = device?.id

    // 加载当前用户的设备
    LaunchedEffect(Unit) {
        deviceViewModel.loadDevices()
    }

    // 设备设置加载完成后，用后端值初始化开关
    LaunchedEffect(device) {
        device?.let {
            heartRate = it.heartRateMonitor ?: true
            fallDetect = it.fallDetection ?: true
            sleepMonitor = it.sleepMonitor ?: true
            gpsLocation = it.gpsLocation ?: false
            sosCall = it.sosCall ?: true
            callAlert = it.callAlert ?: true
            medicationVibration = it.medicationVibration ?: true
            raiseToWake = it.raiseToWake ?: true
            sensitivity = it.fallSensitivity ?: 1
        }
    }

    // 观察解绑成功
    LaunchedEffect(unbindSuccess) {
        if (unbindSuccess) {
            showUnbindDialog = false
            showSuccessDialog = true
        }
    }

    // 观察错误
    LaunchedEffect(error) {
        if (error != null) {
            showUnbindDialog = false
        }
    }

    // 下发单个设备设置开关到后端
    fun pushSetting(patch: DeviceSettingsRequest) {
        deviceId?.let { deviceViewModel.updateDeviceSettings(it, patch) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 32.dp),
    ) {
        BackTopBar(title = "设备设置", onBack = onBack)

        // 设备卡片
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.img_device),
                    contentDescription = device?.deviceName ?: "设备",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (device != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = device.deviceName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            StatusDot(
                                color = if (device.isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                size = 6.dp,
                            )
                            Text(
                                text = if (device.isOnline) "已连接" else "离线",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (device.isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = Icons.Filled.BatteryFull,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (device.batteryLevel != null) "电量 ${device.batteryLevel}%" else "电量 未知",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Text(
                            text = "未绑定设备",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // 设置开关列表
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "功能状态",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            FunctionStatusCard(
                icon = Icons.Outlined.MonitorHeart,
                title = "心率监测",
                isOn = heartRate,
                onClick = { val v = !heartRate; heartRate = v; pushSetting(DeviceSettingsRequest(heartRateMonitor = v)) },
            )
            FunctionStatusCard(
                icon = Icons.Outlined.Security,
                title = "跌倒检测",
                isOn = fallDetect,
                onClick = { val v = !fallDetect; fallDetect = v; pushSetting(DeviceSettingsRequest(fallDetection = v)) },
            )
            FunctionStatusCard(
                icon = Icons.Outlined.Nightlight,
                title = "睡眠监测",
                isOn = sleepMonitor,
                onClick = { val v = !sleepMonitor; sleepMonitor = v; pushSetting(DeviceSettingsRequest(sleepMonitor = v)) },
            )
            FunctionStatusCard(
                icon = Icons.Outlined.LocationOn,
                title = "GPS定位",
                isOn = gpsLocation,
                onClick = { val v = !gpsLocation; gpsLocation = v; pushSetting(DeviceSettingsRequest(gpsLocation = v)) },
            )
            FunctionStatusCard(
                icon = Icons.Outlined.Phone,
                title = "SOS紧急呼叫",
                isOn = sosCall,
                onClick = { val v = !sosCall; sosCall = v; pushSetting(DeviceSettingsRequest(sosCall = v)) },
            )
        }

        // 跌倒检测灵敏度子项
        if (fallDetect) {
            AppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                SensitivityRow(
                    options = sensitivityOptions,
                    selectedIndex = sensitivity,
                    onSelect = { sensitivity = it; pushSetting(DeviceSettingsRequest(fallSensitivity = it)) },
                )
            }
        }

        // 更多功能
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FunctionStatusCard(
                icon = Icons.Outlined.NotificationsActive,
                title = "来电提醒",
                isOn = callAlert,
                onClick = { val v = !callAlert; callAlert = v; pushSetting(DeviceSettingsRequest(callAlert = v)) },
            )
            FunctionStatusCard(
                icon = Icons.Outlined.Vibration,
                title = "用药提醒震动",
                isOn = medicationVibration,
                onClick = { val v = !medicationVibration; medicationVibration = v; pushSetting(DeviceSettingsRequest(medicationVibration = v)) },
            )
            FunctionStatusCard(
                icon = Icons.Outlined.TouchApp,
                title = "抬腕亮屏",
                isOn = raiseToWake,
                onClick = { val v = !raiseToWake; raiseToWake = v; pushSetting(DeviceSettingsRequest(raiseToWake = v)) },
            )
        }

        // 设备信息
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "设备信息",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                InfoRow(label = "固件版本", value = device?.firmwareVersion ?: "未知", showDivider = true)
                InfoRow(label = "序列号", value = device?.deviceSn ?: "--", showDivider = true)
                InfoRow(label = "绑定时间", value = device?.boundAt?.take(10) ?: "--", showDivider = false)
            }
        }

        // 解除绑定
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "解除绑定",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = StateError,
                modifier = Modifier.clickable { showUnbindDialog = true },
            )
        }

        if (showUnbindDialog) {
            AlertDialog(
                onDismissRequest = { showUnbindDialog = false },
                title = { Text("解除绑定") },
                text = { Text("确定要解除设备绑定吗？解除后将无法查看设备数据。") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val deviceId = devices.firstOrNull()?.id ?: 1L
                            deviceViewModel.unbindDevice(deviceId)
                        },
                    ) {
                        Text("解除绑定", color = StateError)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUnbindDialog = false }) {
                        Text("取消")
                    }
                },
                shape = RoundedCornerShape(20.dp),
            )
        }

        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                title = { Text("提示") },
                text = { Text("设备已解除绑定") },
                confirmButton = {
                    TextButton(onClick = {
                        showSuccessDialog = false
                        deviceViewModel.resetUnbindSuccess()
                    }) {
                        Text("确定", color = MaterialTheme.colorScheme.primary)
                    }
                },
                shape = RoundedCornerShape(20.dp),
            )
        }

        if (error != null) {
            AlertDialog(
                onDismissRequest = { deviceViewModel.clearError() },
                title = { Text("错误") },
                text = { Text(error!!) },
                confirmButton = {
                    TextButton(onClick = { deviceViewModel.clearError() }) {
                        Text("确定", color = MaterialTheme.colorScheme.primary)
                    }
                },
                shape = RoundedCornerShape(20.dp),
            )
        }
    }
}

@Composable
private fun FunctionStatusCard(
    icon: ImageVector,
    title: String,
    isOn: Boolean,
    onClick: () -> Unit,
) {
    val accentColor = Color(0xFFF59E0B)
    val accentBg = Color(0xFFFFF7ED)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (isOn) "已开启" else "已关闭",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (isOn) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StatusDot(
                color = if (isOn) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                size = 8.dp,
            )
        }
    }
}

@Composable
private fun SensitivityRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "灵敏度",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = options[selectedIndex],
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEachIndexed { index, label ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(index) },
                    shape = CircleShape,
                    color = if (index == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (index == selectedIndex) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (index == selectedIndex) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 6.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline),
    )
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    showDivider: Boolean,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline),
            )
        }
    }
}
