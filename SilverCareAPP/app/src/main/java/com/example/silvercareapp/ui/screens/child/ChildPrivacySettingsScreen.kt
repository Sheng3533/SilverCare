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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.silvercareapp.data.preferences.rememberSetting
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.theme.Primary

@Composable
fun ChildPrivacySettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val (locationEnabled, setLocationEnabled) = rememberSetting("privacy_location", true)
    val (healthDataEnabled, setHealthDataEnabled) = rememberSetting("privacy_health_data", true)
    val (dataSharingEnabled, setDataSharingEnabled) = rememberSetting("privacy_data_sharing", false)
    var showPrivacyDialog by remember { mutableStateOf(false) }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("隐私政策") },
            text = {
                Text("我们重视您的隐私：\n\n1. 我们仅收集必要的用户信息用于提供服务。\n2. 健康数据采用加密方式存储和传输。\n3. 我们不会向第三方出售您的个人信息。\n4. 您可以随时查看、修改或删除您的个人信息。")
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("我知道了", color = Primary)
                }
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(
            title = "隐私安全",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppCard(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    PrivacyToggleItem(
                        icon = Icons.Filled.LocationOn,
                        title = "位置信息权限",
                        subtitle = "管理位置信息的访问权限",
                        checked = locationEnabled,
                        onCheckedChange = setLocationEnabled,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 64.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                    PrivacyToggleItem(
                        icon = Icons.Filled.Lock,
                        title = "健康数据存储",
                        subtitle = "健康数据本地加密存储",
                        checked = healthDataEnabled,
                        onCheckedChange = setHealthDataEnabled,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 64.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                    PrivacyToggleItem(
                        icon = Icons.Filled.Share,
                        title = "第三方数据共享",
                        subtitle = "管理第三方数据共享授权",
                        checked = dataSharingEnabled,
                        onCheckedChange = setDataSharingEnabled,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 64.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                    PrivacyMenuItem(
                        icon = Icons.Filled.PrivacyTip,
                        title = "隐私政策",
                        subtitle = "查看完整隐私政策内容",
                        onClick = { showPrivacyDialog = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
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
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = Primary,
                checkedTrackColor = Primary.copy(alpha = 0.3f),
            ),
        )
    }
}

@Composable
private fun PrivacyMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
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
        androidx.compose.material3.Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
