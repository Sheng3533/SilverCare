package com.example.silvercareapp.ui.screens.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.silvercareapp.data.preferences.rememberSetting
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.AppSwitch
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.theme.Primary

@Composable
fun ChildNotificationSettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (healthAlertEnabled, setHealthAlertEnabled) = rememberSetting("notify_health", true)
    val (deviceStatusEnabled, setDeviceStatusEnabled) = rememberSetting("notify_device_status", true)
    val (weeklyReportEnabled, setWeeklyReportEnabled) = rememberSetting("notify_weekly_report", false)
    val (nightDndEnabled, setNightDndEnabled) = rememberSetting("notify_night_dnd", false)

    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(
            title = "通知设置",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            NotificationSwitchItem(
                icon = Icons.Filled.HealthAndSafety,
                title = "健康告警通知",
                subtitle = "接收心率、血压等健康异常提醒",
                checked = healthAlertEnabled,
                onCheckedChange = setHealthAlertEnabled,
            )
            NotificationSwitchItem(
                icon = Icons.Filled.Watch,
                title = "设备状态通知",
                subtitle = "设备离线、低电量等状态提醒",
                checked = deviceStatusEnabled,
                onCheckedChange = setDeviceStatusEnabled,
            )
            NotificationSwitchItem(
                icon = Icons.Filled.EventNote,
                title = "周报提醒",
                subtitle = "每周推送健康周报通知",
                checked = weeklyReportEnabled,
                onCheckedChange = setWeeklyReportEnabled,
            )
            NotificationSwitchItem(
                icon = Icons.Filled.Bedtime,
                title = "夜间免打扰",
                subtitle = "22:00 - 07:00 不响铃提醒",
                checked = nightDndEnabled,
                onCheckedChange = setNightDndEnabled,
            )
        }
    }
}

@Composable
private fun NotificationSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularIconBox(
                icon = icon,
                tint = Primary,
                size = 40.dp,
                iconSize = 20.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AppSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        }
    }
}
