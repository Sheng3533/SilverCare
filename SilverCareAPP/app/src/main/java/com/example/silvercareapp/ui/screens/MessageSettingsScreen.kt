package com.example.silvercareapp.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.data.preferences.rememberSetting
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.AppSwitch
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning

@Composable
fun MessageSettingsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    // 各提醒开关状态（持久化到本地）
    val (heartRateAlert, setHeartRateAlert) = rememberSetting("msg_heart_rate", true)
    val (fallDetectAlert, setFallDetectAlert) = rememberSetting("msg_fall", true)
    val (deviceOfflineAlert, setDeviceOfflineAlert) = rememberSetting("msg_device_offline", true)
    val (lowBatteryAlert, setLowBatteryAlert) = rememberSetting("msg_low_battery", true)
    val (medicationAlert, setMedicationAlert) = rememberSetting("msg_medication", true)
    val (dailySummaryAlert, setDailySummaryAlert) = rememberSetting("msg_daily_summary", true)
    val (doNotDisturb, setDoNotDisturb) = rememberSetting("msg_dnd", true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp),
    ) {
        BackTopBar(title = "消息设置", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
                ReminderToggleCard(
                icon = Icons.Filled.Favorite,
                tint = StateError,
                title = "心率异常提醒",
                checked = heartRateAlert,
                onCheckedChange = setHeartRateAlert,
            )
            ReminderToggleCard(
                icon = Icons.Filled.Warning,
                tint = StateError,
                title = "跌倒检测提醒",
                checked = fallDetectAlert,
                onCheckedChange = setFallDetectAlert,
            )
            ReminderToggleCard(
                icon = Icons.Filled.BluetoothDisabled,
                tint = StateInfo,
                title = "设备离线提醒",
                checked = deviceOfflineAlert,
                onCheckedChange = setDeviceOfflineAlert,
            )
            ReminderToggleCard(
                icon = Icons.Filled.BatteryAlert,
                tint = StateWarning,
                title = "低电量提醒",
                checked = lowBatteryAlert,
                onCheckedChange = setLowBatteryAlert,
            )
            ReminderToggleCard(
                icon = Icons.Filled.Schedule,
                tint = MaterialTheme.colorScheme.primary,
                title = "用药提醒",
                checked = medicationAlert,
                onCheckedChange = setMedicationAlert,
            )
            ReminderToggleCard(
                icon = Icons.Filled.BarChart,
                tint = StateSuccess,
                title = "每日健康摘要",
                checked = dailySummaryAlert,
                onCheckedChange = setDailySummaryAlert,
            )
            // 免打扰时段（带副标题）
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularIconBox(
                            icon = Icons.Filled.Nightlight,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 36.dp,
                            iconSize = 18.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "免打扰时段",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "22:00 - 07:00",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        AppSwitch(checked = doNotDisturb, onCheckedChange = setDoNotDisturb)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "仅SOS不受限制",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 48.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularIconBox(
                    icon = icon,
                    tint = tint,
                    size = 36.dp,
                    iconSize = 18.dp,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                AppSwitch(checked = checked, onCheckedChange = onCheckedChange)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (checked) "已开启" else "已关闭",
                style = MaterialTheme.typography.labelSmall,
                color = if (checked) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 48.dp),
            )
        }
    }
}
