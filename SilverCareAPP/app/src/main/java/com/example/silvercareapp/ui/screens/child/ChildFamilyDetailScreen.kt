package com.example.silvercareapp.ui.screens.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.R
import com.example.silvercareapp.data.model.FamilyAlertSettingsRequest
import com.example.silvercareapp.data.model.FamilyMember
import com.example.silvercareapp.data.model.TimelineItem
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.AppSwitch
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.components.SectionTitle
import com.example.silvercareapp.ui.components.StatusDot
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.theme.Muted
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryLight
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.DeviceViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.HealthViewModel
import com.example.silvercareapp.viewmodel.TimelineViewModel

@Composable
fun ChildFamilyDetailScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    familyViewModel: FamilyViewModel,
    deviceViewModel: DeviceViewModel,
    healthViewModel: HealthViewModel,
    timelineViewModel: TimelineViewModel,
    deviceId: Long? = null,
    elderId: Long? = null,
    modifier: Modifier = Modifier,
) {
    // 告警开关：初始化为本地默认，家人数据加载后由后端值覆盖，切换即下发后端
    var heartRateAlert by remember { mutableStateOf(true) }
    var fallAlert by remember { mutableStateOf(true) }
    var offlineAlert by remember { mutableStateOf(true) }
    var lowBatteryAlert by remember { mutableStateOf(false) }
    var showChangeDeviceDialog by remember { mutableStateOf(false) }
    var showChangeDeviceFormDialog by remember { mutableStateOf(false) }
    var showUnbindDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    var newDeviceName by remember { mutableStateOf("") }
    var newDeviceSn by remember { mutableStateOf("") }

    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val devices by deviceViewModel.devices.collectAsStateWithLifecycle()
    val latestHealth by healthViewModel.latestHealth.collectAsStateWithLifecycle()
    val unbindSuccess by deviceViewModel.unbindSuccess.collectAsStateWithLifecycle()
    val replaceSuccess by deviceViewModel.replaceSuccess.collectAsStateWithLifecycle()
    val error by deviceViewModel.error.collectAsStateWithLifecycle()
    val selectedDevice by deviceViewModel.selectedDevice.collectAsStateWithLifecycle()
    val timeline by timelineViewModel.timeline.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        familyViewModel.loadFamilyMembers()
    }

    LaunchedEffect(elderId) {
        elderId?.let {
            deviceViewModel.loadDevices(it)
            healthViewModel.loadLatestHealth(it)
            timelineViewModel.loadTimeline(it)
        }
    }

    LaunchedEffect(deviceId) {
        deviceId?.let { deviceViewModel.loadDevice(it) }
    }

    LaunchedEffect(unbindSuccess) {
        if (unbindSuccess) {
            showUnbindDialog = false
            successMessage = "设备已解除绑定"
            showSuccessDialog = true
        }
    }

    LaunchedEffect(replaceSuccess) {
        if (replaceSuccess) {
            showChangeDeviceFormDialog = false
            successMessage = "设备更换成功"
            showSuccessDialog = true
        }
    }

    LaunchedEffect(error) {
        if (error != null) {
            showChangeDeviceFormDialog = false
            showUnbindDialog = false
        }
    }

    val member: FamilyMember? = familyMembers.firstOrNull { it.elderUserId == elderId }
    val memberId = member?.id

    // 家人关系加载完成后，用后端告警开关初始化
    LaunchedEffect(member) {
        member?.let {
            heartRateAlert = it.alertHeartRate ?: true
            fallAlert = it.alertFall ?: true
            offlineAlert = it.alertOffline ?: true
            lowBatteryAlert = it.alertLowBattery ?: false
        }
    }

    // 下发单个告警开关到后端
    fun pushAlert(patch: FamilyAlertSettingsRequest) {
        memberId?.let { familyViewModel.updateAlertSettings(it, patch) }
    }

    val device = selectedDevice ?: devices.firstOrNull()
    val healthRoute = if (elderId != null) "${Routes.CHILD_HEALTH_DETAIL}?elderId=$elderId" else Routes.CHILD_HEALTH_DETAIL

    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(title = "家人详情", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileCard(
                relationName = member?.relationName,
                elderName = member?.elderName,
            )
            DeviceCard(
                onChangeDevice = { showChangeDeviceDialog = true },
                deviceName = device?.deviceName ?: "未绑定设备",
                deviceSn = device?.deviceSn ?: "--",
                isOnline = device?.isOnline ?: false,
                battery = device?.batteryLevel ?: 0,
            )
            HealthSummaryCard(
                onViewDetail = { onNavigate(healthRoute) },
                heartRate = latestHealth?.heartRate,
                steps = latestHealth?.steps,
                sleepHours = latestHealth?.sleepHours,
            )
            AlertSettingsCard(
                heartRateAlert = heartRateAlert,
                onHeartRateAlertChange = { val v = it; heartRateAlert = v; pushAlert(FamilyAlertSettingsRequest(alertHeartRate = v)) },
                fallAlert = fallAlert,
                onFallAlertChange = { val v = it; fallAlert = v; pushAlert(FamilyAlertSettingsRequest(alertFall = v)) },
                offlineAlert = offlineAlert,
                onOfflineAlertChange = { val v = it; offlineAlert = v; pushAlert(FamilyAlertSettingsRequest(alertOffline = v)) },
                lowBatteryAlert = lowBatteryAlert,
                onLowBatteryAlertChange = { val v = it; lowBatteryAlert = v; pushAlert(FamilyAlertSettingsRequest(alertLowBattery = v)) },
            )
            // 家人动态时间线（告警 + 健康异常 + 服药 + 设备事件）
            TimelineCard(items = timeline)
            DangerZoneCard(onUnbind = { showUnbindDialog = true })
        }
    }
    if (showChangeDeviceDialog) {
        AlertDialog(
            onDismissRequest = { showChangeDeviceDialog = false },
            title = { Text("更换设备") },
            text = { Text("确定要更换绑定的设备吗？更换后需要重新配对。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showChangeDeviceDialog = false
                        showChangeDeviceFormDialog = true
                    },
                ) {
                    Text("确定", color = Primary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showChangeDeviceDialog = false },
                ) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }
    if (showChangeDeviceFormDialog) {
        AlertDialog(
            onDismissRequest = { showChangeDeviceFormDialog = false },
            title = { Text("更换设备") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newDeviceName,
                        onValueChange = { newDeviceName = it },
                        label = { Text("新设备名称") },
                        placeholder = { Text("例如：银龄手环 S2") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Muted,
                            unfocusedContainerColor = Muted,
                            focusedIndicatorColor = Primary,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = newDeviceSn,
                        onValueChange = { newDeviceSn = it },
                        label = { Text("新设备SN码") },
                        placeholder = { Text("例如：YL-2024-S10087") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Muted,
                            unfocusedContainerColor = Muted,
                            focusedIndicatorColor = Primary,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newDeviceName.isNotEmpty() && newDeviceSn.isNotEmpty()) {
                            device?.id?.let {
                                deviceViewModel.replaceDevice(it, newDeviceName, newDeviceSn)
                            }
                        }
                    },
                ) {
                    Text("更换", color = Primary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showChangeDeviceFormDialog = false },
                ) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }
    if (showUnbindDialog) {
        AlertDialog(
            onDismissRequest = { showUnbindDialog = false },
            title = { Text("解除绑定") },
            text = { Text("确定要解除与该家人的设备绑定吗？解除后将无法查看健康数据。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        device?.id?.let {
                            deviceViewModel.unbindDevice(it)
                        }
                    },
                ) {
                    Text("解除绑定", color = StateError)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUnbindDialog = false },
                ) {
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
            text = { Text(successMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        deviceViewModel.resetUnbindSuccess()
                        deviceViewModel.resetReplaceSuccess()
                        newDeviceName = ""
                        newDeviceSn = ""
                    },
                ) {
                    Text("确定", color = Primary)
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
                    Text("确定", color = Primary)
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }
}

@Composable
private fun ProfileCard(
    relationName: String? = null,
    elderName: String? = null,
    modifier: Modifier = Modifier,
) {
    val avatarText = (relationName?.firstOrNull()?.toString() ?: elderName?.firstOrNull()?.toString() ?: "?")
    AppCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(PrimaryLight),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = avatarText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = elderName ?: "未知",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = relationName?.let { "$it · 老人" } ?: "家人",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Surface(
                color = PrimaryLight,
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = Primary,
                    )
                    Text(
                        text = relationName ?: "家人",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = Primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(
    onChangeDevice: () -> Unit,
    deviceName: String = "未绑定设备",
    deviceSn: String = "--",
    isOnline: Boolean = false,
    battery: Int? = null,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            SectionTitle(
                text = "绑定设备",
                trailing = {
                    Icon(
                        imageVector = Icons.Filled.Watch,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_device),
                    contentDescription = deviceName,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deviceName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatusDot(color = if (isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant, size = 6.dp)
                        Text(
                            text = if (isOnline) "在线" else "离线",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "电量${battery}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "SN: $deviceSn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onChangeDevice,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Primary),
            ) {
                Text(
                    text = "更换设备",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Primary,
                )
            }
        }
    }
}

@Composable
private fun HealthSummaryCard(
    onViewDetail: () -> Unit,
    heartRate: Int? = null,
    steps: Int? = null,
    sleepHours: Double? = null,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            SectionTitle(
                text = "健康概况",
                trailing = {
                    Icon(
                        imageVector = Icons.Filled.MonitorHeart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HealthGridItem(
                    icon = Icons.Filled.MonitorHeart,
                    label = "心率",
                    value = heartRate?.toString() ?: "--",
                    unit = "bpm",
                    status = if (heartRate != null) "最新" else "",
                    statusColor = StateSuccess,
                    modifier = Modifier.weight(1f),
                    onClick = onViewDetail,
                )
                HealthGridItem(
                    icon = Icons.Filled.DirectionsWalk,
                    label = "今日步数",
                    value = steps?.let { "%,d".format(it) } ?: "--",
                    unit = "步",
                    status = "",
                    statusColor = Color.Transparent,
                    modifier = Modifier.weight(1f),
                    onClick = onViewDetail,
                )
                HealthGridItem(
                    icon = Icons.Filled.Bedtime,
                    label = "睡眠",
                    value = sleepHours?.toString() ?: "--",
                    unit = "小时",
                    status = "",
                    statusColor = Color.Transparent,
                    modifier = Modifier.weight(1f),
                    onClick = onViewDetail,
                )
            }
        }
    }
}

@Composable
private fun HealthGridItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    unit: String,
    status: String,
    statusColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Primary,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
            }
            if (status.isNotEmpty()) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                )
            } else {
                Spacer(Modifier.height(12.dp))
            }
            Text(
                text = "查看",
                style = MaterialTheme.typography.labelSmall,
                color = Primary,
            )
        }
    }
}

@Composable
private fun AlertSettingsCard(
    heartRateAlert: Boolean,
    onHeartRateAlertChange: (Boolean) -> Unit,
    fallAlert: Boolean,
    onFallAlertChange: (Boolean) -> Unit,
    offlineAlert: Boolean,
    onOfflineAlertChange: (Boolean) -> Unit,
    lowBatteryAlert: Boolean,
    onLowBatteryAlertChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            SectionTitle(
                text = "告警设置",
                trailing = {
                    Icon(
                        imageVector = Icons.Filled.Alarm,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                AlertItem(
                    icon = Icons.Filled.MonitorHeart,
                    title = "心率异常告警",
                    checked = heartRateAlert,
                    onCheckedChange = onHeartRateAlertChange,
                    showDivider = true,
                )
                AlertItem(
                    icon = Icons.Filled.Warning,
                    title = "跌倒告警",
                    checked = fallAlert,
                    onCheckedChange = onFallAlertChange,
                    showDivider = true,
                )
                AlertItem(
                    icon = Icons.Filled.WifiOff,
                    title = "设备离线告警",
                    checked = offlineAlert,
                    onCheckedChange = onOfflineAlertChange,
                    showDivider = true,
                )
                AlertItem(
                    icon = Icons.Filled.BatteryAlert,
                    title = "低电量告警",
                    checked = lowBatteryAlert,
                    onCheckedChange = onLowBatteryAlertChange,
                    showDivider = false,
                )
            }
        }
    }
}

@Composable
private fun AlertItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularIconBox(
                    icon = icon,
                    tint = MaterialTheme.colorScheme.onBackground,
                    size = 36.dp,
                    iconSize = 18.dp,
                    backgroundAlpha = 0.08f,
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (checked) "已开启" else "已关闭",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (checked) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            AppSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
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

@Composable
private fun DangerZoneCard(
    onUnbind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onUnbind),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, StateError),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "解除绑定",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = StateError,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "解除后将无法查看健康数据",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = StateError,
            )
        }
    }
}

@Composable
private fun TimelineCard(
    items: List<TimelineItem>,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column {
            Text(
                text = "最近动态",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                Text(
                    text = "暂无动态记录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    textAlign = TextAlign.Center,
                )
            } else {
                items.take(8).forEach { item ->
                    TimelineRow(item = item)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun TimelineRow(
    item: TimelineItem,
    modifier: Modifier = Modifier,
) {
    val tint = when (item.level) {
        "DANGER" -> StateError
        "WARNING" -> StateWarning
        else -> StateInfo
    }
    val icon = when (item.type) {
        "MEDICATION" -> Icons.Filled.MonitorHeart
        "DEVICE" -> Icons.Filled.Watch
        "HEALTH" -> Icons.Filled.Favorite
        else -> Icons.Filled.Warning
    }
    Row(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title ?: "动态",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!item.detail.isNullOrBlank()) {
                Text(
                    text = item.detail ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = (item.time ?: "").replace("T", " ").take(16),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
