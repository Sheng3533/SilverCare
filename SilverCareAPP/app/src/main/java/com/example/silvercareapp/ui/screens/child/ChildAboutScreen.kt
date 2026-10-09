package com.example.silvercareapp.ui.screens.child

import com.example.silvercareapp.BuildConfig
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryLight

@Composable
fun ChildAboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var showAgreementDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }

    if (showAgreementDialog) {
        AlertDialog(
            onDismissRequest = { showAgreementDialog = false },
            title = { Text("用户协议") },
            text = {
                Text("欢迎使用银龄伴侣应用。使用本应用即表示您同意以下条款：\n\n1. 本应用旨在帮助用户关爱家人健康，提供健康监测、告警通知等功能。\n2. 用户应确保提供的信息真实有效。\n3. 本应用不对健康数据的准确性做出绝对保证，仅供参考。\n4. 请勿将本应用用于任何违法用途。")
            },
            confirmButton = {
                TextButton(onClick = { showAgreementDialog = false }) {
                    Text("我知道了", color = Primary)
                }
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("隐私政策") },
            text = {
                Text("我们重视您的隐私：\n\n1. 我们仅收集必要的用户信息用于提供服务。\n2. 健康数据采用加密方式存储和传输。\n3. 我们不会向第三方出售您的个人信息。\n4. 您可以随时查看、修改或删除您的个人信息。\n5. 如有疑问，请联系客服：400-123-4567")
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("我知道了", color = Primary)
                }
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        )
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            title = { Text("版本更新") },
            text = { Text("当前版本：v${BuildConfig.VERSION_NAME}\n\n已是最新版本，无需更新。") },
            confirmButton = {
                TextButton(onClick = { showUpdateDialog = false }) {
                    Text("确定", color = Primary)
                }
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        )
    }

    if (showRatingDialog) {
        AlertDialog(
            onDismissRequest = { showRatingDialog = false },
            title = { Text("给我们评分") },
            text = { Text("感谢您使用银龄伴侣！\n\n如果您觉得应用不错，请到应用商店给我们评分，您的支持是我们前进的动力！") },
            confirmButton = {
                TextButton(onClick = { showRatingDialog = false }) {
                    Text("去评分", color = Primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRatingDialog = false }) {
                    Text("以后再说")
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
            title = "关于银龄",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppCard(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                        color = PrimaryLight,
                        modifier = Modifier.size(72.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "银",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Primary,
                            )
                        }
                    }
                    Text(
                        text = "银龄伴侣",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            AppCard(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    AboutMenuItem(
                        icon = Icons.Filled.Description,
                        title = "用户协议",
                        onClick = { showAgreementDialog = true },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 64.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                    AboutMenuItem(
                        icon = Icons.Filled.PrivacyTip,
                        title = "隐私政策",
                        onClick = { showPrivacyDialog = true },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 64.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                    AboutMenuItem(
                        icon = Icons.Filled.SystemUpdate,
                        title = "版本更新",
                        onClick = { showUpdateDialog = true },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 64.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                    AboutMenuItem(
                        icon = Icons.Filled.Star,
                        title = "给我们评分",
                        onClick = { showRatingDialog = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutMenuItem(
    icon: ImageVector,
    title: String,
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
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
