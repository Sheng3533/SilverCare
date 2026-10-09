package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.data.model.Message
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.MessageViewModel

@Composable
fun MessagesScreen(
    authViewModel: AuthViewModel,
    messageViewModel: MessageViewModel,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableStateOf(0) }
    val primary = MaterialTheme.colorScheme.primary

    val user by authViewModel.user.collectAsState()
    val messages by messageViewModel.messages.collectAsState()
    val isLoading by messageViewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        messageViewModel.loadMessages()
    }

    val currentUserId = user?.userId
    val allMessages = messages.map { msg ->
        val isSelf = msg.fromUserId == currentUserId
        MessageItem(
            id = msg.id,
            title = msg.type ?: if (isSelf) "我发送的消息" else "系统消息",
            description = msg.content,
            time = msg.createdAt.take(16),
            icon = Icons.Filled.Notifications,
            iconColor = if (isSelf) StateSuccess else if (msg.isRead) StateInfo else primary,
            read = msg.isRead,
        )
    }
    val visibleMessages = if (selectedTab == 0) allMessages else allMessages.filter { !it.read }
    var showAllReadDialog by remember { mutableStateOf(false) }

    if (showAllReadDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAllReadDialog = false },
            title = { Text("全部已读") },
            text = { Text("确定要将所有消息标记为已读吗？") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        messageViewModel.markAllRead()
                        showAllReadDialog = false
                    },
                ) {
                    Text("确定", color = primary)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showAllReadDialog = false }) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 16.dp),
    ) {
        // 顶部栏 — 居中标题 + 全部已读
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(Modifier.width(64.dp))
            Text(
                text = "消息中心",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "全部已读",
                style = MaterialTheme.typography.bodyMedium,
                color = if (allMessages.any { !it.read })
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .width(64.dp)
                    .clickable {
                        if (allMessages.any { !it.read }) {
                            showAllReadDialog = true
                        }
                    },
            )
        }

        // Tab — 全部 / 未读
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MessageTab(
                label = "全部",
                selected = selectedTab == 0,
                badge = null,
                onClick = { selectedTab = 0 },
            )
            MessageTab(
                label = "未读",
                selected = selectedTab == 1,
                badge = allMessages.count { !it.read },
                onClick = { selectedTab = 1 },
            )
        }

        // 消息列表
        if (visibleMessages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "暂无消息",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                visibleMessages.forEach { msg ->
                    MessageItem(
                        message = msg,
                        onClick = { onNavigate("${Routes.MESSAGE_DETAIL}?messageId=${msg.id}") },
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageTab(
    label: String,
    selected: Boolean,
    badge: Int?,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (badge != null && badge > 0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        text = badge.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
        }
    }
}

private data class MessageItem(
    val id: Long,
    val title: String,
    val description: String,
    val time: String,
    val icon: ImageVector,
    val iconColor: Color,
    val read: Boolean,
)

@Composable
private fun MessageItem(
    message: MessageItem,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 未读 — 左侧色条
            if (!message.read) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
            CircularIconBox(
                icon = message.icon,
                tint = message.iconColor,
                size = 40.dp,
                iconSize = 20.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = message.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (message.read) FontWeight.SemiBold else FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = message.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = message.time,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
