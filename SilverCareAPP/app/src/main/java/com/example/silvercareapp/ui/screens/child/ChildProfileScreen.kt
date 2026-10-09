package com.example.silvercareapp.ui.screens.child

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryLight
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.viewmodel.AlertViewModel
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel

@Composable
fun ChildProfileScreen(
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit,
    familyViewModel: FamilyViewModel,
    alertViewModel: AlertViewModel,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    val user by authViewModel.user.collectAsStateWithLifecycle()
    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val alerts by alertViewModel.alerts.collectAsStateWithLifecycle()

    // 进入页面时拉取真实家人与告警数据
    LaunchedEffect(Unit) {
        familyViewModel.loadFamilyMembers()
        alertViewModel.loadAlerts()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 16.dp),
    ) {
        UserProfileHeader(
            userName = user?.name ?: "用户",
            userPhone = user?.phone ?: "",
            onEditClick = {
                onNavigate(Routes.CHILD_EDIT_PROFILE)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )

        GuardStatsCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            familyCount = familyMembers.size,
            alertCount = alerts.size,
            guardDays = familyMembers
                .mapNotNull { it.createdAt?.take(10) }
                .minOrNull()
                ?.let { firstDay ->
                    try {
                        val start = java.time.LocalDate.parse(firstDay)
                        java.time.temporal.ChronoUnit.DAYS.between(start, java.time.LocalDate.now()).coerceAtLeast(0)
                    } catch (e: Exception) {
                        null
                    }
                },
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MenuGroup(
                title = "家人管理",
                items = listOf(
                    MenuItem(
                        "紧急联系人管理",
                        Icons.Filled.Phone,
                        StateSuccess.copy(alpha = 0.1f),
                        StateSuccess,
                    ) { onNavigate(Routes.EMERGENCY_CONTACTS) },
                    MenuItem(
                        "家人权限设置",
                        Icons.Filled.Security,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        MaterialTheme.colorScheme.primary,
                    ) { onNavigate(Routes.CHILD_PERMISSION_SETTINGS) },
                ),
            )
            MenuGroup(
                title = "设备管理",
                items = listOf(
                    MenuItem(
                        "设备列表",
                        Icons.Filled.Watch,
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    ) { onNavigate(Routes.CHILD_DEVICE_LIST) },
                    MenuItem(
                        "固件更新",
                        Icons.Filled.Download,
                        StateInfo.copy(alpha = 0.1f),
                        StateInfo,
                    ) { onNavigate(Routes.CHILD_FIRMWARE_UPDATE) },
                ),
            )
            MenuGroup(
                title = "通知与隐私",
                items = listOf(
                    MenuItem(
                        "通知设置",
                        Icons.Filled.Notifications,
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    ) { onNavigate(Routes.CHILD_NOTIFICATION_SETTINGS) },
                    MenuItem(
                        "隐私安全",
                        Icons.Filled.Lock,
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    ) { onNavigate(Routes.CHILD_PRIVACY_SETTINGS) },
                ),
            )
            MenuGroup(
                title = "其他",
                items = listOf(
                    MenuItem(
                        "帮助与反馈",
                        Icons.Filled.HelpOutline,
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    ) { onNavigate(Routes.CHILD_HELP_FEEDBACK) },
                    MenuItem(
                        "关于银龄",
                        Icons.Filled.Info,
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    ) { onNavigate(Routes.CHILD_ABOUT) },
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
    userName: String,
    userPhone: String,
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(
                                Primary,
                                Primary,
                                Primary.copy(alpha = 0.3f),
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
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PrimaryLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = userName.firstOrNull()?.toString() ?: "我",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userName.ifEmpty { "用户" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (userPhone.length >= 8) "${userPhone.take(3)}****${userPhone.takeLast(4)}" else userPhone,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Primary),
                ) {
                    Text(
                        text = "编辑资料",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = Primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GuardStatsCard(
    modifier: Modifier = Modifier,
    familyCount: Int,
    alertCount: Int,
    guardDays: Long?,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = PrimaryLight,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StatColumn(
                icon = Icons.Filled.SupervisorAccount,
                value = if (familyCount > 0) "${familyCount}位" else "—",
                label = "守护家人",
                valueColor = MaterialTheme.colorScheme.onSurface,
                iconBg = Color.White.copy(alpha = 0.6f),
                iconTint = Primary,
                modifier = Modifier.weight(1f),
            )
            StatColumn(
                icon = Icons.Filled.CalendarMonth,
                value = if (guardDays != null) "${guardDays}天" else "—",
                label = "累计守护",
                valueColor = MaterialTheme.colorScheme.onSurface,
                iconBg = Color.White.copy(alpha = 0.6f),
                iconTint = Primary,
                modifier = Modifier.weight(1f),
            )
            StatColumn(
                icon = Icons.Filled.Notifications,
                value = if (alertCount > 0) "${alertCount}次" else "0次",
                label = "收到告警",
                valueColor = MaterialTheme.colorScheme.onSurface,
                iconBg = Color.White.copy(alpha = 0.6f),
                iconTint = Primary,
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
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = iconBg,
            modifier = Modifier.size(32.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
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
