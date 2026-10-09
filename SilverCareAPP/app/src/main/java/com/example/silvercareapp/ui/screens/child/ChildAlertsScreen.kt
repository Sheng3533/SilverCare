package com.example.silvercareapp.ui.screens.child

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.data.model.Alert
import com.example.silvercareapp.ui.components.CenterTitleTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.AlertViewModel

enum class AlertTab(val title: String) {
    ALL("全部"),
    UNREAD("未处理")
}

@Composable
fun ChildAlertsScreen(
    onNavigate: (String) -> Unit,
    alertViewModel: AlertViewModel,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(AlertTab.ALL) }
    var showReadAllDialog by remember { mutableStateOf(false) }
    val alerts by alertViewModel.alerts.collectAsStateWithLifecycle()
    val isLoading by alertViewModel.isLoading.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        alertViewModel.loadAlerts()
    }

    val unreadCount = alerts.count { !it.isRead }
    val displayAlerts = when (selectedTab) {
        AlertTab.ALL -> alerts
        AlertTab.UNREAD -> alerts.filter { !it.isRead }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        CenterTitleTopBar(
            title = "告警中心",
            onRightClick = { showReadAllDialog = true },
        )

        AlertTabs(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            unreadCount = unreadCount,
        )

        if (isLoading && alerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "加载中...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (alerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "暂无告警",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(displayAlerts, key = { it.id }) { alert ->
                    AlertListItem(
                        alert = alert,
                        onClick = { onNavigate("${Routes.CHILD_ALERT_DETAIL}?alertId=${alert.id}") },
                    )
                }
            }
        }
    }
    if (showReadAllDialog) {
        AlertDialog(
            onDismissRequest = { showReadAllDialog = false },
            title = { Text("全部已读") },
            text = { Text("确定要将所有告警标记为已读吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        alertViewModel.markAllRead()
                        showReadAllDialog = false
                    },
                ) {
                    Text("确定", color = Primary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showReadAllDialog = false },
                ) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }
}

@Composable
private fun AlertTabs(
    selectedTab: AlertTab,
    onTabSelected: (AlertTab) -> Unit,
    unreadCount: Int,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TabItem(
                text = AlertTab.ALL.title,
                isSelected = selectedTab == AlertTab.ALL,
                onClick = { onTabSelected(AlertTab.ALL) },
                modifier = Modifier.weight(1f),
            )
            TabItem(
                text = AlertTab.UNREAD.title,
                isSelected = selectedTab == AlertTab.UNREAD,
                onClick = { onTabSelected(AlertTab.UNREAD) },
                badgeCount = unreadCount,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TabItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int? = null,
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = textColor,
            )
            if (badgeCount != null && badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(StateError),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 10.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertListItem(
    alert: Alert,
    onClick: () -> Unit,
) {
    val (icon, iconTint, barColor) = when (alert.alertType) {
        "SOS" -> Triple(Icons.Filled.PriorityHigh, StateError, StateError)
        "HEART_RATE" -> Triple(Icons.Filled.Favorite, StateError, StateError)
        "BLOOD_PRESSURE" -> Triple(Icons.Filled.Favorite, StateError, StateError)
        "BLOOD_OXYGEN" -> Triple(Icons.Filled.Air, StateWarning, StateWarning)
        "BLOOD_GLUCOSE" -> Triple(Icons.Filled.Description, StateWarning, StateWarning)
        "FALL" -> Triple(Icons.Filled.Shield, StateError, StateError)
        "LOW_BATTERY" -> Triple(Icons.Filled.BatteryAlert, StateWarning, StateWarning)
        "DEVICE_OFFLINE" -> Triple(Icons.Filled.WifiOff, StateWarning, StateWarning)
        "MISSING_CHECKIN" -> Triple(Icons.Filled.Schedule, StateWarning, StateWarning)
        else -> Triple(Icons.Filled.Description, StateInfo, Color.Transparent)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(modifier = Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
            if (barColor != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxSize()
                        .background(barColor),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularIconBox(
                    icon = icon,
                    tint = iconTint,
                    size = 44.dp,
                    iconSize = 22.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = alert.createdAt.formatAlertTime(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = alert.content ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (!alert.isRead) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(StateError),
                    )
                }
            }
        }
    }
}

private fun String.formatAlertTime(): String {
    return try {
        val parts = this.split("T", " ")
        if (parts.size >= 2) {
            val date = parts[0]
            val hour = parts[1].substringBefore(":")
            "今天 $hour"
        } else {
            "刚刚"
        }
    } catch (e: Exception) {
        "刚刚"
    }
}
