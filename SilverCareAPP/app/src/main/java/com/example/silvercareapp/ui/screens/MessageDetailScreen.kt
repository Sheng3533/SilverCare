package com.example.silvercareapp.ui.screens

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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.content.Intent
import android.net.Uri
import com.example.silvercareapp.data.model.FamilyMember
import com.example.silvercareapp.data.model.Message
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.components.SectionTitle
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.MessageViewModel

@Composable
fun MessageDetailScreen(
    onBack: () -> Unit,
    onMessageSettings: () -> Unit,
    messageViewModel: MessageViewModel,
    familyViewModel: FamilyViewModel,
    authViewModel: AuthViewModel,
    messageId: Long? = null,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    val messages by messageViewModel.messages.collectAsStateWithLifecycle()
    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val currentUser by authViewModel.user.collectAsStateWithLifecycle()

    var showCallDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    val message = messages.find { it.id == messageId }

    // 进入详情即标记已读
    LaunchedEffect(Unit) {
        familyViewModel.loadFamilyMembers()
        if (messageId != null) {
            val msg = messages.find { it.id == messageId }
            if (msg != null && !msg.isRead) {
                messageViewModel.markMessageRead(messageId)
            }
        }
    }

    // 解析发送方 / 接收方
    val currentUserId = currentUser?.userId
    val (sender, recipient) = resolveParticipants(message, familyMembers, currentUserId)
    val isVoice = message?.type?.equals("VOICE", ignoreCase = true) == true

    fun callPhone(phone: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (e: Exception) {
            successMessage = "无法拨打电话：${e.message}"
            showSuccessDialog = true
        }
    }

    if (showCallDialog) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            title = { Text("联系对方") },
            text = {
                Text(
                    if (sender.phone.isNullOrBlank())
                        "未获取到对方联系电话"
                    else
                        "确定要拨打 ${sender.name} 的电话吗？"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCallDialog = false
                        if (!sender.phone.isNullOrBlank()) {
                            callPhone(sender.phone)
                        } else {
                            successMessage = "未获取到对方联系电话"
                            showSuccessDialog = true
                        }
                    },
                ) {
                    Text("拨打", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallDialog = false }) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("提示") },
            text = { Text(successMessage) },
            confirmButton = {
                TextButton(onClick = { showSuccessDialog = false }) {
                    Text("确定", color = MaterialTheme.colorScheme.primary)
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
            .padding(bottom = 24.dp),
    ) {
        BackTopBar(title = "消息详情", onBack = onBack)

        if (message == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 64.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "未找到该消息",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 头部：图标 + 发送方 + 类型/状态
            MessageHeader(
                sender = sender,
                isVoice = isVoice,
                isRead = message.isRead,
                time = formatMessageTime(message.createdAt),
            )

            // 发送方信息卡
            SenderCard(
                sender = sender,
                isSelf = sender.isSelf,
                onCall = { if (!sender.phone.isNullOrBlank()) showCallDialog = true },
            )

            // 消息内容卡
            ContentCard(message = message, isVoice = isVoice)

            // 操作按钮
            ActionButtons(
                sender = sender,
                isRead = message.isRead,
                onContact = { showCallDialog = true },
                onMarkRead = { messageViewModel.markMessageRead(message.id) },
            )

            // 此类提醒设置入口
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onMessageSettings() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "此类提醒设置",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

private data class Participant(
    val name: String,
    val role: String,
    val phone: String?,
    val isSelf: Boolean,
)

private fun formatMessageTime(raw: String): String {
    // 2026-09-12T13:41:30 -> 2026-09-12 13:41
    val normalized = raw.replace('T', ' ')
    return normalized.take(16)
}

private fun resolveParticipants(
    message: Message?,
    familyMembers: List<FamilyMember>,
    currentUserId: Long?,
): Pair<Participant, Participant> {
    if (message == null) {
        return Participant("未知", "未知", null, false) to
            Participant("未知", "未知", null, false)
    }
    val isSelf = message.fromUserId == currentUserId

    fun match(userId: Long?): FamilyMember? =
        familyMembers.firstOrNull {
            userId != null && (it.elderUserId == userId || it.childUserId == userId)
        }

    fun nameOf(member: FamilyMember?, userId: Long?): String = when {
        member == null -> "系统通知"
        member.elderUserId == userId -> member.elderName.ifBlank { member.relationName }
        else -> (member.childName ?: member.relationName).ifBlank { "系统通知" }
    }

    fun roleOf(member: FamilyMember?, userId: Long?): String = when {
        member == null -> "系统"
        member.elderUserId == userId -> "老人"
        else -> "家属"
    }

    fun phoneOf(member: FamilyMember?, userId: Long?): String? = when {
        member == null -> null
        member.elderUserId == userId -> member.elderPhone
        else -> member.childPhone
    }

    val senderMember = match(message.fromUserId)
    val recipientMember = match(message.toUserId)

    val sender = if (isSelf) {
        Participant("我", "自己", null, true)
    } else {
        Participant(
            name = nameOf(senderMember, message.fromUserId),
            role = roleOf(senderMember, message.fromUserId),
            phone = phoneOf(senderMember, message.fromUserId),
            isSelf = false,
        )
    }

    val recipient = if (isSelf) {
        Participant(
            name = nameOf(recipientMember, message.toUserId),
            role = roleOf(recipientMember, message.toUserId),
            phone = phoneOf(recipientMember, message.toUserId),
            isSelf = false,
        )
    } else {
        Participant("我", "自己", null, true)
    }

    return sender to recipient
}

@Composable
private fun MessageHeader(
    sender: Participant,
    isVoice: Boolean,
    isRead: Boolean,
    time: String,
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularIconBox(
                icon = if (isVoice) Icons.Filled.Mic else Icons.Filled.Email,
                tint = Primary,
                size = 64.dp,
                iconSize = 32.dp,
                backgroundAlpha = 0.1f,
            )
            Text(
                text = if (sender.isSelf) "我发送的消息" else sender.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Primary,
                ) {
                    Text(
                        text = if (isVoice) "语音消息" else "文本消息",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isRead) StateInfo.copy(alpha = 0.15f) else StateWarning.copy(alpha = 0.15f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = if (isRead) StateInfo else StateWarning,
                        )
                        Text(
                            text = if (isRead) "已读" else "未读",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isRead) StateInfo else StateWarning,
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = time,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SenderCard(
    sender: Participant,
    isSelf: Boolean,
    onCall: () -> Unit,
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelf) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(24.dp),
                    )
                } else {
                    Text(
                        text = sender.name.firstOrNull()?.toString() ?: "?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Primary,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sender.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isSelf) "来自：我自己" else "身份：${sender.role}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!isSelf && !sender.phone.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "电话：${sender.phone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!isSelf && !sender.phone.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onCall() },
                    shape = CircleShape,
                    color = Primary,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "拨打电话",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp).padding(0.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ContentCard(
    message: Message,
    isVoice: Boolean,
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(
                text = "消息内容",
                trailing = {
                    CircularIconBox(
                        icon = if (isVoice) Icons.Filled.Mic else Icons.Filled.Email,
                        tint = Primary,
                        size = 20.dp,
                        iconSize = 12.dp,
                        backgroundAlpha = 0.1f,
                    )
                },
            )
            if (isVoice) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp),
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "语音消息",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (message.content.isNotBlank()) {
                    Text(
                        text = "语音转文字：${message.content}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = message.content.ifBlank { "（无内容）" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun ActionButtons(
    sender: Participant,
    isRead: Boolean,
    onContact: () -> Unit,
    onMarkRead: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!sender.isSelf && !sender.phone.isNullOrBlank()) {
            Button(
                onClick = onContact,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "联系${sender.name}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        if (!isRead) {
            OutlinedButton(
                onClick = onMarkRead,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, Primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "标记为已读",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        if (sender.isSelf || sender.phone.isNullOrBlank()) {
            Text(
                text = if (sender.isSelf) "这是您自己发送的消息" else "对方未提供联系电话",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
    }
}
