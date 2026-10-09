package com.example.silvercareapp.ui.screens.child

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.silvercareapp.data.preferences.rememberSetting
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess

@Composable
fun ChildPermissionSettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (healthDataEnabled, setHealthDataEnabled) = rememberSetting("perm_health_data", true)
    val (alertNotificationEnabled, setAlertNotificationEnabled) = rememberSetting("perm_alert_notification", true)
    val (remoteControlEnabled, setRemoteControlEnabled) = rememberSetting("perm_remote_control", false)
    val (dailyReportEnabled, setDailyReportEnabled) = rememberSetting("perm_daily_report", true)
    val (emergencySosEnabled, setEmergencySosEnabled) = rememberSetting("perm_emergency_sos", true)
    val (locationShareEnabled, setLocationShareEnabled) = rememberSetting("perm_location_share", true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BackTopBar(title = "家人权限设置", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PermissionCard(
                icon = Icons.Filled.Visibility,
                iconBg = StateSuccess.copy(alpha = 0.1f),
                iconTint = StateSuccess,
                title = "查看健康数据",
                description = "允许家人查看您的健康监测数据，包括心率、血压、步数等",
                enabled = healthDataEnabled,
                onToggle = { setHealthDataEnabled(!healthDataEnabled) },
            )

            PermissionCard(
                icon = Icons.Filled.Notifications,
                iconBg = StateInfo.copy(alpha = 0.1f),
                iconTint = StateInfo,
                title = "接收告警通知",
                description = "当您的健康指标异常或触发紧急呼叫时，及时通知家人",
                enabled = alertNotificationEnabled,
                onToggle = { setAlertNotificationEnabled(!alertNotificationEnabled) },
            )

            PermissionCard(
                icon = Icons.Filled.Watch,
                iconBg = MaterialTheme.colorScheme.surfaceVariant,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                title = "远程控制设备",
                description = "允许家人远程设置设备参数和提醒事项",
                enabled = remoteControlEnabled,
                onToggle = { setRemoteControlEnabled(!remoteControlEnabled) },
            )

            PermissionCard(
                icon = Icons.Filled.Check,
                iconBg = Primary.copy(alpha = 0.1f),
                iconTint = Primary,
                title = "每日健康报告",
                description = "每日自动生成健康报告并发送给家人",
                enabled = dailyReportEnabled,
                onToggle = { setDailyReportEnabled(!dailyReportEnabled) },
            )

            PermissionCard(
                icon = Icons.Filled.Lock,
                iconBg = Color(0xFFFF6B6B).copy(alpha = 0.1f),
                iconTint = Color(0xFFFF6B6B),
                title = "紧急呼叫通知",
                description = "触发紧急呼叫时立即通知所有紧急联系人",
                enabled = emergencySosEnabled,
                onToggle = { setEmergencySosEnabled(!emergencySosEnabled) },
            )

            PermissionCard(
                icon = Icons.Filled.Notifications,
                iconBg = Color(0xFF4ECDC4).copy(alpha = 0.1f),
                iconTint = Color(0xFF4ECDC4),
                title = "位置共享",
                description = "允许家人查看您的实时位置信息",
                enabled = locationShareEnabled,
                onToggle = { setLocationShareEnabled(!locationShareEnabled) },
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PermissionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    description: String,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = iconBg,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = { onToggle() },
                modifier = Modifier.size(48.dp, 28.dp),
            )
        }
    }
}
