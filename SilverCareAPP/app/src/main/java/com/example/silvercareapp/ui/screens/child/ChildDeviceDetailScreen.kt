package com.example.silvercareapp.ui.screens.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.silvercareapp.data.model.HealthDataRequest
import java.util.Random
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.R
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.StatusDot
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryLight
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.DeviceViewModel

data class FeatureItem(
    val name: String,
    val icon: ImageVector,
    val isEnabled: Boolean,
)

@Composable
fun ChildDeviceDetailScreen(
    onBack: () -> Unit,
    deviceViewModel: DeviceViewModel,
    deviceId: Long? = null,
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val selectedDevice by deviceViewModel.selectedDevice.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(deviceId) {
        deviceId?.let { deviceViewModel.loadDevice(it) }
    }

    val device = selectedDevice
    val features = listOf(
        FeatureItem("心率监测", Icons.Outlined.MonitorHeart, true),
        FeatureItem("跌倒检测", Icons.Outlined.Security, true),
        FeatureItem("睡眠监测", Icons.Outlined.Nightlight, true),
        FeatureItem("GPS定位", Icons.Outlined.LocationOn, false),
        FeatureItem("SOS紧急呼叫", Icons.Outlined.Phone, true),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(
            title = "设备详情",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (device == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "加载中或设备不存在",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                DeviceCard(
                    deviceName = device.deviceName,
                    deviceSn = device.deviceSn,
                    isOnline = device.isOnline,
                    battery = device.batteryLevel ?: 0,
                    firmware = device.firmwareVersion ?: "未知",
                )
            }

            FeatureListCard(features = features)

            ActionButtons(
                deviceViewModel = deviceViewModel,
                deviceId = deviceId,
                elderUserId = device?.elderUserId,
                onNavigate = onNavigate,
            )

            Text(
                text = "最后同步: 刚刚",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun DeviceCard(
    deviceName: String,
    deviceSn: String,
    isOnline: Boolean,
    battery: Int,
    firmware: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(PrimaryLight),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.img_device),
                    contentDescription = "设备图片",
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxSize(),
                    tint = Color.Unspecified,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = deviceName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = "SN: $deviceSn",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        color = StateSuccess.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StatusDot(color = if (isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant, size = 6.dp)
                            Text(
                                text = if (isOnline) "在线" else "离线",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BatteryFull,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "电量${battery}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Text(
                    text = "固件 $firmware",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun FeatureListCard(features: List<FeatureItem>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "功能状态",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        features.forEach { feature ->
            FeatureListItem(feature = feature)
        }
    }
}

@Composable
private fun FeatureListItem(feature: FeatureItem) {
    val accentColor = Color(0xFFF59E0B)
    val accentBg = Color(0xFFFFF7ED)

    Surface(
        modifier = Modifier.fillMaxWidth(),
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
                    imageVector = feature.icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = feature.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (feature.isEnabled) "已开启" else "已关闭",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (feature.isEnabled) StateSuccess
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StatusDot(
                color = if (feature.isEnabled) StateSuccess
                else MaterialTheme.colorScheme.onSurfaceVariant,
                size = 8.dp,
            )
        }
    }
}

@Composable
private fun ActionButtons(
    deviceViewModel: DeviceViewModel,
    deviceId: Long? = null,
    elderUserId: Long? = null,
    onNavigate: (String) -> Unit = {},
) {
    var showRestartDialog by remember { mutableStateOf(false) }
    var showResultDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var resultMessage by remember { mutableStateOf("") }
    var resultTitle by remember { mutableStateOf("") }
    val isLoading by deviceViewModel.isLoading.collectAsStateWithLifecycle()
    val restartSuccess by deviceViewModel.restartSuccess.collectAsStateWithLifecycle()
    val reportSuccess by deviceViewModel.reportSuccess.collectAsStateWithLifecycle()

    LaunchedEffect(restartSuccess) {
        if (restartSuccess) {
            showRestartDialog = false
            resultTitle = "重启指令已发送"
            resultMessage = "设备将在10秒后自动重启，请稍候..."
            showResultDialog = true
            deviceViewModel.resetRestartSuccess()
        }
    }

    LaunchedEffect(reportSuccess) {
        if (reportSuccess) {
            showReportDialog = false
            resultTitle = "上报成功"
            resultMessage = "已模拟手环上报一帧健康数据，可在「健康数据」中查看。"
            showResultDialog = true
            deviceViewModel.resetReportSuccess()
        }
    }

    LaunchedEffect(restartSuccess) {
        if (restartSuccess) {
            showRestartDialog = false
            resultTitle = "重启指令已发送"
            resultMessage = "设备将在10秒后自动重启，请稍候..."
            showResultDialog = true
            deviceViewModel.resetRestartSuccess()
        }
    }

    if (showRestartDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showRestartDialog = false },
            title = { Text("远程重启") },
            text = { Text("确定要远程重启设备吗？重启期间设备将暂时无法使用。") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    if (deviceId != null) {
                        deviceViewModel.restartDevice(deviceId)
                    } else {
                        showRestartDialog = false
                        resultTitle = "操作失败"
                        resultMessage = "未找到设备信息，请返回设备列表重试。"
                        showResultDialog = true
                    }
                }) {
                    Text(if (isLoading) "发送中..." else "确定", color = Primary)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showRestartDialog = false }) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showResultDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showResultDialog = false },
            title = { Text(resultTitle) },
            text = { Text(resultMessage) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showResultDialog = false }) {
                    Text("确定", color = Primary)
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showReportDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text(resultTitle) },
            text = { Text(resultMessage) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showReportDialog = false }) {
                    Text("确定", color = Primary)
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp)),
            color = Color.Transparent,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Primary),
            onClick = { showRestartDialog = true },
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "远程重启设备",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Primary,
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp)),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(16.dp),
            onClick = { onNavigate("${Routes.CHILD_FIRMWARE_UPDATE}?deviceId=$deviceId") },
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "检查固件更新",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.surface,
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp)),
            color = Primary,
            shape = RoundedCornerShape(16.dp),
            onClick = {
                if (deviceId != null && elderUserId != null) {
                    deviceViewModel.reportDeviceData(deviceId, randomHealthRequest(elderUserId))
                } else {
                    resultTitle = "操作失败"
                    resultMessage = "未找到设备或绑定老人信息，请返回重试。"
                    showResultDialog = true
                }
            },
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "模拟手环上报健康数据",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.surface,
                )
            }
        }
    }
}

/** 生成一帧随机健康数据，用于演示「手环自动上报 → 后端阈值告警」链路 */
private fun randomHealthRequest(elderUserId: Long): HealthDataRequest {
    val rnd = Random()
    return HealthDataRequest(
        elderUserId = elderUserId,
        heartRate = 58 + rnd.nextInt(50),
        steps = rnd.nextInt(9000),
        bloodOxygen = 93 + rnd.nextInt(7),
        sleepHours = (4.0 + rnd.nextInt(5)).toDouble(),
        bloodPressureHigh = 105 + rnd.nextInt(40),
        bloodPressureLow = 62 + rnd.nextInt(28),
        bloodGlucose = (4.0 + rnd.nextInt(5) + rnd.nextDouble()).toDouble(),
    )
}
