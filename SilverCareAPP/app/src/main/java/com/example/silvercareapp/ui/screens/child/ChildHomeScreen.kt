package com.example.silvercareapp.ui.screens.child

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.silvercareapp.R
import com.example.silvercareapp.data.model.Alert
import com.example.silvercareapp.data.model.FamilyOverviewItem
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.components.StatusDot
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryLight
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AlertViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.MessageViewModel

@Composable
fun ChildHomeScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    familyViewModel: FamilyViewModel = viewModel(),
    alertViewModel: AlertViewModel = viewModel(),
) {
    val overview by familyViewModel.overview.collectAsStateWithLifecycle()
    val alerts by alertViewModel.alerts.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        familyViewModel.loadOverview()
        alertViewModel.loadAlerts()
    }

    val firstElderId = overview.firstOrNull()?.elderUserId

    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 16.dp),
    ) {
        ChildHomeHeader(
            onNavigate = onNavigate,
            alertCount = alerts.filter { !it.isRead }.size,
            elderCount = overview.size,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ElderOverviewSection(
                overviewItems = overview,
                onNavigate = onNavigate,
            )

            RecentAlertsSection(
                alerts = alerts.take(3),
                onNavigate = onNavigate,
                onAlertClick = { alertId -> onNavigate("${Routes.CHILD_ALERT_DETAIL}?alertId=$alertId") },
                onDeviceListClick = { onNavigate(elderIdRoute(Routes.CHILD_DEVICE_LIST, firstElderId)) },
            )

            QuickActionsSection(
                onNavigate = onNavigate,
                onDeviceListClick = { onNavigate(elderIdRoute(Routes.CHILD_DEVICE_LIST, firstElderId)) },
                elderUserId = firstElderId,
                messageViewModel = viewModel(),
            )
        }
    }
}

@Composable
private fun ChildHomeHeader(
    onNavigate: (String) -> Unit,
    alertCount: Int,
    elderCount: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.img_logo),
                contentDescription = "银龄伴侣",
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = "银龄伴侣",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (elderCount > 0) {
                    Text(
                        text = "守护 $elderCount 位老人",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onNavigate(Routes.CHILD_ALERTS) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "通知",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onBackground,
            )
            if (alertCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(StateError),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (alertCount > 9) "9+" else alertCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ElderOverviewSection(
    overviewItems: List<com.example.silvercareapp.data.model.FamilyOverviewItem>,
    onNavigate: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "老人健康总览",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (overviewItems.isEmpty()) {
            EmptyHintCard(text = "暂无关联老人，请在「家人」中添加")
        } else {
            overviewItems.forEach { item ->
                ElderOverviewCard(
                    item = item,
                    onClick = { onNavigate("${Routes.CHILD_HEALTH_DETAIL}?elderId=${item.elderUserId}") },
                )
            }
        }
    }
}

@Composable
private fun ElderOverviewCard(
    item: FamilyOverviewItem,
    onClick: () -> Unit,
) {
    val online = item.deviceOnline == true
    val abnormal = item.hasAbnormal == true
    val unhandled = item.unhandledAlerts ?: 0
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = (item.relationName?.first() ?: item.elderName?.first() ?: "?").toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${item.relationName ?: ""}（${item.elderName ?: "—"}）",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            StatusDot(
                                color = if (online) StateSuccess else StateError,
                                size = 6.dp,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (online) "设备在线" else "设备离线",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (online) StateSuccess else StateError,
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (abnormal) {
                        Surface(
                            color = StateError.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "异常",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = StateError,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                    }
                    if (unhandled > 0) {
                        Surface(
                            color = Primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "$unhandled 条待处理",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HealthMetricCard(
                    value = item.heartRate?.toString() ?: "--",
                    unit = "bpm",
                    label = "心率",
                    icon = Icons.Filled.Favorite,
                    tint = StateSuccess,
                    onClick = onClick,
                    modifier = Modifier.weight(1f),
                )
                HealthMetricCard(
                    value = item.steps?.toString()?.formatNumber() ?: "--",
                    unit = "步",
                    label = "今日步数",
                    icon = Icons.Filled.DirectionsWalk,
                    tint = Primary,
                    onClick = onClick,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HealthMetricCard(
                    value = item.bloodOxygen?.toString() ?: "--",
                    unit = "%",
                    label = "血氧",
                    icon = Icons.Filled.Air,
                    tint = StateInfo,
                    onClick = onClick,
                    modifier = Modifier.weight(1f),
                )
                HealthMetricCard(
                    value = if (online) "在线" else "离线",
                    unit = "",
                    label = "设备状态",
                    icon = Icons.Filled.Watch,
                    tint = if (online) StateSuccess else StateError,
                    onClick = onClick,
                    modifier = Modifier.weight(1f),
                )
            }

            // 今日平安打卡状态（后端未返回该字段时不显示，避免误报）
            if (item.checkInToday != null) {
                val checkedIn = item.checkInToday == true
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusDot(
                        color = if (checkedIn) StateSuccess else StateError,
                        size = 6.dp,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (checkedIn) {
                            val streak = item.checkInStreak ?: 0
                            if (streak > 1) "今日已报平安 · 连续 $streak 天" else "今日已报平安"
                        } else {
                            "今日还未报平安"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (checkedIn) StateSuccess else StateError,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHintCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun elderIdRoute(base: String, elderId: Long?): String {
    return if (elderId != null) "$base?elderId=$elderId" else base
}

@Composable
private fun HealthMetricCard(
    value: String,
    unit: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularIconBox(
                icon = icon,
                tint = tint,
                size = 40.dp,
                iconSize = 20.dp,
            )
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun RecentAlertsSection(
    alerts: List<Alert>,
    onNavigate: (String) -> Unit,
    onAlertClick: (Long) -> Unit,
    onDeviceListClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "近期动态",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onNavigate(Routes.CHILD_ALERTS) },
            ) {
                Text(
                    text = "查看全部",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Primary,
                    fontWeight = FontWeight.Medium,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outline,
            ),
        ) {
            Column {
                if (alerts.isNotEmpty()) {
                    alerts.forEachIndexed { index, alert ->
                        AlertItem(
                            alert = alert,
                            onClick = { onAlertClick(alert.id) },
                        )
                        if (index < alerts.size - 1) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outline),
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "暂无动态",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertItem(
    alert: Alert,
    onClick: () -> Unit,
) {
    val icon = when (alert.alertType) {
        "HEART_RATE" -> Icons.Filled.Favorite
        "FALL" -> Icons.Filled.Shield
        "SOS" -> Icons.Filled.Notifications
        "GEOFENCE" -> Icons.Filled.LocationOn
        "LOW_MEDICATION" -> Icons.Filled.Description
        else -> Icons.Filled.Shield
    }
    val tint = when (alert.alertType) {
        "HEART_RATE", "FALL", "SOS", "DEVICE_OFFLINE", "LOW_BATTERY", "GEOFENCE", "LOW_MEDICATION" -> StateError
        else -> StateSuccess
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularIconBox(
            icon = icon,
            tint = tint,
            size = 36.dp,
            iconSize = 18.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = alert.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = alert.content ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
        Text(
            text = alert.createdAt.formatTime(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun QuickActionsSection(
    onNavigate: (String) -> Unit,
    onDeviceListClick: () -> Unit,
    elderUserId: Long? = null,
    messageViewModel: MessageViewModel = viewModel(),
) {
    val context = LocalContext.current
    var showGreetingDialog by remember { mutableStateOf(false) }
    var selectedGreeting by remember { mutableStateOf("") }

    if (showGreetingDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {
                showGreetingDialog = false
                selectedGreeting = ""
            },
            title = { Text("发送问候") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("你好，今天感觉怎么样？", "记得按时吃药哦", "多运动，保持健康", "注意休息，别太累了").forEach { greeting ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedGreeting = greeting
                                },
                            color = if (selectedGreeting == greeting) Primary.copy(alpha = 0.1f)
                                else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedGreeting == greeting) Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (selectedGreeting.isNotEmpty()) {
                    androidx.compose.material3.TextButton(onClick = {
                        elderUserId?.let { uid ->
                            messageViewModel.sendMessage(uid, selectedGreeting)
                        }
                        selectedGreeting = ""
                        showGreetingDialog = false
                        Toast.makeText(context, "问候已发送给老人", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("发送", color = Primary)
                    }
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showGreetingDialog = false
                    selectedGreeting = ""
                }) {
                    Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "快捷操作",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionButton(
                icon = Icons.Filled.Chat,
                label = "发送问候",
                bgColor = Primary,
                textColor = Color.White,
                onClick = { showGreetingDialog = true },
                modifier = Modifier.weight(1f),
            )
            QuickActionButton(
                icon = Icons.Filled.Description,
                label = "查看报告",
                bgColor = StateInfo.copy(alpha = 0.12f),
                textColor = StateInfo,
                onClick = { onNavigate(elderIdRoute(Routes.HEALTH_REPORT, elderUserId)) },
                modifier = Modifier.weight(1f),
            )
            QuickActionButton(
                icon = Icons.Filled.LocationOn,
                label = "电子围栏",
                bgColor = PrimaryLight,
                textColor = Primary,
                onClick = { onNavigate(elderIdRoute(Routes.SAFE_ZONE, elderUserId)) },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionButton(
                icon = Icons.Filled.Watch,
                label = "设备管理",
                bgColor = MaterialTheme.colorScheme.surfaceVariant,
                textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onDeviceListClick,
                modifier = Modifier.weight(1f),
            )
            QuickActionButton(
                icon = Icons.Filled.Shield,
                label = "告警中心",
                bgColor = StateError.copy(alpha = 0.1f),
                textColor = StateError,
                onClick = { onNavigate(Routes.CHILD_ALERTS) },
                modifier = Modifier.weight(1f),
            )
            QuickActionButton(
                icon = Icons.Filled.Medication,
                label = "就医复诊",
                bgColor = StateInfo.copy(alpha = 0.12f),
                textColor = StateInfo,
                onClick = { onNavigate(elderIdRoute(Routes.MEDICAL_RECORDS, elderUserId)) },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionButton(
                icon = Icons.Filled.Schedule,
                label = "用药计划",
                bgColor = StateInfo.copy(alpha = 0.12f),
                textColor = StateInfo,
                onClick = { onNavigate(elderIdRoute(Routes.MEDICATION_PLAN, elderUserId)) },
                modifier = Modifier.weight(1f),
            )
            QuickActionButton(
                icon = Icons.Filled.Psychology,
                label = "认知训练",
                bgColor = StateSuccess.copy(alpha = 0.12f),
                textColor = StateSuccess,
                onClick = { onNavigate(elderIdRoute(Routes.CHILD_COGNITIVE, elderUserId)) },
                modifier = Modifier.weight(1f),
            )
            Box(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    bgColor: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = textColor,
        )
    }
}

private fun String.formatNumber(): String {
    return try {
        val num = this.toInt()
        if (num >= 10000) {
            "%.1f万".format(num / 10000.0)
        } else if (num >= 1000) {
            "%,d".format(num)
        } else {
            num.toString()
        }
    } catch (e: Exception) {
        this
    }
}

private fun String.formatTime(): String {
    return try {
        val parts = this.split("T", " ")
        if (parts.size >= 2) {
            val timePart = parts[1].substringBefore(":")
            "今天 $timePart"
        } else {
            "刚刚"
        }
    } catch (e: Exception) {
        "刚刚"
    }
}
