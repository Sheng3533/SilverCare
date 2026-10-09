package com.example.silvercareapp.ui.screens

import com.example.silvercareapp.BuildConfig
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.AppSettings
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.platform.LocalContext
import com.example.silvercareapp.ui.navigation.Routes
import android.content.Context
import java.io.File

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var showAccountDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var cacheSize by remember { mutableStateOf("12.3MB") }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 40.dp),
    ) {
        BackTopBar(title = "设置", onBack = onBack)

        // 隐私与安全
        GroupLabel(text = "隐私与安全")
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(0.dp),
        ) {
            Column {
                SettingNavRow(
                    icon = Icons.Filled.Lock,
                    tint = MaterialTheme.colorScheme.primary,
                    title = "隐私安全",
                    trailingText = "数据加密传输",
                    showDivider = true,
                    onClick = { onNavigate(Routes.PRIVACY_SETTINGS) },
                )
                SettingNavRow(
                    icon = Icons.Filled.Shield,
                    tint = StateInfo,
                    title = "账号安全",
                    trailingText = null,
                    showDivider = false,
                    onClick = { showAccountDialog = true },
                )
            }
        }

        // 其他
        GroupLabel(text = "其他", modifier = Modifier.padding(top = 20.dp))
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(0.dp),
        ) {
            Column {
                SettingNavRow(
                    icon = Icons.Filled.HelpOutline,
                    tint = MaterialTheme.colorScheme.primary,
                    title = "帮助与反馈",
                    trailingText = null,
                    showDivider = true,
                    onClick = { onNavigate(Routes.HELP_FEEDBACK) },
                )
                SettingNavRow(
                    icon = Icons.Filled.Info,
                    tint = StateInfo,
                    title = "关于银龄",
                    trailingText = null,
                    showDivider = true,
                    onClick = { onNavigate(Routes.ABOUT) },
                )
                SettingNavRow(
                    icon = Icons.Filled.Wifi,
                    tint = Primary,
                    title = "网络配置",
                    trailingText = null,
                    showDivider = true,
                    onClick = { onNavigate(Routes.NETWORK_CONFIG) },
                )
                SettingNavRow(
                    icon = Icons.Filled.Delete,
                    tint = StateError,
                    title = "清除缓存",
                    trailingText = cacheSize,
                    showDivider = false,
                    onClick = { showClearCacheDialog = true },
                )
            }
        }

        // 无障碍（适老化）
        GroupLabel(text = "无障碍", modifier = Modifier.padding(top = 20.dp))
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(0.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularIconBox(
                    icon = Icons.Filled.FormatSize,
                    tint = Primary,
                    size = 36.dp,
                    iconSize = 18.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "大字模式",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "放大全局字体，方便长辈阅读",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = AppSettings.largeTextScale > 1.0f,
                    onCheckedChange = { AppSettings.setLargeText(context, it) },
                )
            }
        }

        // 版本号
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "银龄伴侣 v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text("账号安全") },
            text = { Text("您的账号已通过手机号验证，账号安全等级：高") },
            confirmButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("确定")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text("清除缓存") },
            text = { Text("确定要清除所有缓存数据吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showClearCacheDialog = false
                    clearAppCache(context)
                    cacheSize = formatCacheSize(getCacheSize(context))
                }) {
                    Text("清除", color = StateError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }
}

@Composable
private fun GroupLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp),
    )
}

@Composable
private fun SettingNavRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    trailingText: String?,
    showDivider: Boolean,
    onClick: () -> Unit = {},
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 64.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline),
            )
        }
    }
}

/** 真实删除应用缓存目录 */
private fun clearAppCache(context: Context) {
    context.cacheDir?.let { deleteRecursively(it) }
}

/** 计算缓存目录大小（字节） */
private fun getCacheSize(context: Context): Long {
    return context.cacheDir?.let { dirSize(it) } ?: 0L
}

private fun dirSize(dir: File): Long {
    var size = 0L
    dir.listFiles()?.forEach { f ->
        size += if (f.isDirectory) dirSize(f) else f.length()
    }
    return size
}

private fun deleteRecursively(file: File) {
    file.listFiles()?.forEach { f ->
        if (f.isDirectory) deleteRecursively(f) else f.delete()
    }
    file.delete()
}

private fun formatCacheSize(bytes: Long): String {
    return when {
        bytes >= 1024 * 1024 -> String.format("%.1fMB", bytes / (1024.0 * 1024.0))
        bytes >= 1024 -> String.format("%.1fKB", bytes / 1024.0)
        bytes > 0 -> "${bytes}B"
        else -> "0MB"
    }
}
