package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.R
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.data.model.HealthData
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.HealthViewModel

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit,
    healthViewModel: HealthViewModel,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val user by authViewModel.user.collectAsStateWithLifecycle()
    val updateSuccess by authViewModel.updateSuccess.collectAsStateWithLifecycle()
    val healthHistory by healthViewModel.healthHistory.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (user == null) {
            authViewModel.getCurrentUser()
        }
    }

    // 拉取健康历史，用于统计真实使用天数 / 健康评分 / 运动达标
    LaunchedEffect(user?.userId) {
        user?.userId?.let { healthViewModel.loadHealthHistory(it) }
    }

    LaunchedEffect(updateSuccess) {
        if (updateSuccess) {
            authViewModel.resetUpdateSuccess()
        }
    }

    val displayName = user?.name?.takeIf { it.isNotBlank() } ?: "未设置昵称"
    val displayPhone = user?.phone?.takeIf { it.isNotBlank() } ?: "未绑定手机号"
    val displayAge = "—"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 16.dp),
    ) {
        // 用户资料头卡
        var showEditDialog by remember { mutableStateOf(false) }
        UserProfileHeader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            name = displayName,
            idText = displayPhone,
            onEditClick = { showEditDialog = true },
        )

        if (showEditDialog) {
            EditProfileDialog(
                initialName = displayName,
                initialPhone = displayPhone,
                initialAge = displayAge,
                onDismiss = { showEditDialog = false },
                onSave = { newName, newPhone -> authViewModel.updateUser(newName, newPhone) },
            )
        }

        // 健康概览统计（基于真实健康记录计算）
        HealthSummaryStats(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            history = healthHistory,
        )

        // 设置菜单 — 3 组
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MenuGroup(
                title = "健康管理",
                items = listOf(
                    MenuItem("健康档案", Icons.Filled.Description, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) { onNavigate(Routes.HEALTH_RECORD) },
                    MenuItem("用药计划", Icons.Filled.Medication, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), MaterialTheme.colorScheme.primary) { onNavigate(Routes.MEDICATION_PLAN) },
                    MenuItem("紧急联系人", Icons.Filled.Phone, StateSuccess.copy(alpha = 0.1f), StateSuccess) { onNavigate(Routes.EMERGENCY_CONTACTS) },
                ),
            )
            MenuGroup(
                title = "设备管理",
                items = listOf(
                    MenuItem("设备设置", Icons.Filled.Settings, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) { onNavigate(Routes.DEVICE_SETTINGS) },
                    MenuItem("固件更新", Icons.Filled.Download, StateInfo.copy(alpha = 0.1f), StateInfo) { onNavigate(Routes.FIRMWARE_UPDATE) },
                ),
            )
            MenuGroup(
                title = "其他",
                items = listOf(
                    MenuItem("消息设置", Icons.Filled.Notifications, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) { onNavigate(Routes.MESSAGE_SETTINGS) },
                    MenuItem("隐私安全", Icons.Filled.Shield, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) { onNavigate(Routes.PRIVACY_SETTINGS) },
                    MenuItem("帮助与反馈", Icons.Filled.HelpOutline, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) { onNavigate(Routes.HELP_FEEDBACK) },
                    MenuItem("关于银龄", Icons.Filled.Info, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) { onNavigate(Routes.ABOUT) },
                ),
            )
        }

        // 退出登录按钮
        var showConfirmDialog by remember { mutableStateOf(false) }
        Surface(
            onClick = { showConfirmDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = StateError.copy(alpha = 0.1f),
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Logout,
                            contentDescription = null,
                            tint = StateError,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = "退出登录",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = StateError,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = { Text("确认退出") },
                text = { Text("确定要退出当前账号吗？") },
                confirmButton = {
                    TextButton(onClick = {
                        showConfirmDialog = false
                        authViewModel.logout()
                        onNavigate(Routes.LOGIN)
                    }) {
                        Text("确定", color = StateError)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) {
                        Text("取消")
                    }
                },
                shape = RoundedCornerShape(20.dp),
            )
        }
    }
}

@Composable
private fun UserProfileHeader(
    name: String,
    idText: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            // 渐变色条
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            ),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.img_logo),
                    contentDescription = "用户头像",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            CircleShape,
                        ),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "ID: $idText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                }
                Surface(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                ) {
                    Text(
                        text = "编辑资料",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialPhone: String,
    initialAge: String,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit,
) {
    var name by remember { mutableStateOf(initialName.takeIf { it.isNotBlank() } ?: "") }
    var phone by remember { mutableStateOf(initialPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑资料") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("姓名") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("手机号") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, phone.takeIf { it.isNotBlank() }) }) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        },
        shape = RoundedCornerShape(20.dp),
    )
}

@Composable
private fun HealthSummaryStats(
    modifier: Modifier = Modifier,
    history: List<HealthData>,
) {
    // 有记录的自然日天数 = 连续使用天数
    val usedDays = history.map { it.recordedAt.take(10) }.distinct().size
    // 运动达标：单日步数 >= 6000 记为达标
    val activeDays = history
        .groupBy { it.recordedAt.take(10) }
        .count { (_, items) -> (items.maxOfOrNull { it.steps ?: 0 } ?: 0) >= 6000 }
    // 健康评分：最新一条记录按心率/血氧/睡眠加权，满分 100
    val latest = history.maxByOrNull { it.recordedAt }
    val score = latest?.let { data ->
        var s = 60
        val hr = data.heartRate
        if (hr != null) s += when {
            hr in 60..100 -> 20
            hr in 50..59 || hr in 101..110 -> 10
            else -> 0
        }
        val spo2 = data.bloodOxygen
        if (spo2 != null) s += when {
            spo2 >= 95 -> 12
            spo2 in 90..94 -> 6
            else -> 0
        }
        val sleep = data.sleepHours
        if (sleep != null) s += when {
            sleep in 7.0..9.0 -> 8
            sleep in 6.0..7.0 || sleep in 9.0..10.0 -> 4
            else -> 0
        }
        s.coerceIn(0, 100)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StatColumn(
                icon = Icons.Filled.CalendarMonth,
                value = if (usedDays > 0) "${usedDays}天" else "—",
                label = "记录天数",
                valueColor = MaterialTheme.colorScheme.onSurface,
                iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.outline),
            )
            StatColumn(
                icon = Icons.Filled.Favorite,
                value = if (score != null) "${score}分" else "—",
                label = "健康评分",
                valueColor = MaterialTheme.colorScheme.primary,
                iconColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.outline),
            )
            StatColumn(
                icon = Icons.Filled.DirectionsRun,
                value = if (activeDays > 0) "${activeDays}天" else "—",
                label = "运动达标",
                valueColor = StateSuccess,
                iconColor = StateSuccess,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StatColumn(
    icon: ImageVector,
    value: String,
    label: String,
    valueColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class MenuItem(
    val label: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val onClick: () -> Unit,
)

@Composable
private fun MenuGroup(
    title: String,
    items: List<MenuItem>,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 60.dp)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { item.onClick() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = item.iconBg,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = item.iconTint,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
