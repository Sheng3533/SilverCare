package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.components.StatusDot
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.MessageViewModel

@Composable
fun FamilyContactScreen(
    onBack: () -> Unit,
    familyViewModel: FamilyViewModel,
    messageViewModel: MessageViewModel,
    authViewModel: com.example.silvercareapp.viewmodel.AuthViewModel? = null,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var showGreetingDialog by remember { mutableStateOf(false) }
    var selectedGreeting by remember { mutableStateOf("") }
    var showMessageDialog by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }
    var selectedChildUserId by remember { mutableStateOf(0L) }
    var showSuccessToast by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    val greetings = listOf(
        "你好，今天感觉怎么样？",
        "记得按时吃药哦",
        "多运动，保持健康",
        "注意休息，别太累了",
    )

    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val messages by messageViewModel.messages.collectAsStateWithLifecycle()

    // 加载家庭成员与最近消息
    LaunchedEffect(Unit) {
        familyViewModel.loadFamilyMembers()
        messageViewModel.loadMessages()
    }

    val context = LocalContext.current
    fun callPhone(phone: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (e: Exception) {
            successMessage = "无法拨打电话：${e.message}"
            showSuccessToast = true
        }
    }

    if (showGreetingDialog) {
        AlertDialog(
            onDismissRequest = { showGreetingDialog = false },
            title = { Text("发送问候") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    greetings.forEach { greeting ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedGreeting = greeting
                                    showGreetingDialog = false
                                    familyMembers.forEach { member ->
                                        if (member.childUserId != 0L) {
                                            messageViewModel.sendMessage(member.childUserId, greeting)
                                        }
                                    }
                                    successMessage = "问候已发送给所有家人"
                                    showSuccessToast = true
                                },
                            color = if (selectedGreeting == greeting)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedGreeting == greeting)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showGreetingDialog = false }) {
                    Text("关闭", color = MaterialTheme.colorScheme.primary)
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showMessageDialog) {
        AlertDialog(
            onDismissRequest = { showMessageDialog = false },
            title = { Text("发送消息") },
            text = {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("请输入消息内容...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMessageDialog = false
                        if (selectedChildUserId != 0L && messageText.isNotBlank()) {
                            messageViewModel.sendMessage(selectedChildUserId, messageText)
                            successMessage = "消息已发送"
                        } else {
                            successMessage = "请先选择家人并输入内容"
                        }
                        showSuccessToast = true
                        messageText = ""
                    },
                ) {
                    Text("发送", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMessageDialog = false }) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showSuccessToast) {
        AlertDialog(
            onDismissRequest = { showSuccessToast = false },
            title = { Text("提示") },
            text = { Text(successMessage) },
            confirmButton = {
                TextButton(onClick = { showSuccessToast = false }) {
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
        BackTopBar(title = "家人联络", onBack = onBack)

        // 家人列表
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (familyMembers.isNotEmpty()) {
                familyMembers.forEachIndexed { index, member ->
                    val displayName = member.childName?.takeIf { it.isNotBlank() }
                        ?: member.relationName.takeIf { it.isNotBlank() }
                        ?: "家人"
                    val displayRelation = member.relationName.takeIf { it.isNotBlank() } ?: ""
                    val avatarTint = if (index % 2 == 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        StateInfo
                    }
                    FamilyMemberCard(
                        name = displayName,
                        relation = displayRelation,
                        avatarTint = avatarTint,
                        showCallOnly = false,
                        onSendMessage = {
                            selectedChildUserId = member.childUserId
                            showMessageDialog = true
                        },
                        onCall = {
                            val phone = member.childPhone?.takeIf { it.isNotBlank() }
                            if (phone != null) {
                                callPhone(phone)
                            } else {
                                successMessage = "$displayName 未关联电话号码"
                                showSuccessToast = true
                            }
                        },
                    )
                }
            } else {
                // 暂无关联家人
                FamilyMemberCard(
                    name = "暂无关联家人",
                    relation = "",
                    avatarTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    showCallOnly = true,
                    onSendMessage = {},
                    onCall = {},
                )
            }
        }

        // 最近消息
        Text(
            text = "最近消息",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(0.dp),
        ) {
            if (messages.isNotEmpty()) {
                Column {
                    messages.take(10).forEachIndexed { index, msg ->
                        val isMe = msg.fromUserId == authViewModel?.user?.value?.userId
                        RecentMessageRow(
                            sender = if (isMe == true) "我" else "家人",
                            content = msg.content,
                            time = msg.createdAt.formatMsgTime(),
                            avatarTint = if (isMe == true) MaterialTheme.colorScheme.primary else StateInfo,
                            showDivider = index < messages.size - 1 && index < 9,
                        )
                    }
                }
            } else {
                Column {
                    RecentMessageRow(
                        sender = "系统",
                        content = "暂无消息记录",
                        time = "",
                        avatarTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        showDivider = false,
                    )
                }
            }
        }

        // 发送问候
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .clickable { showGreetingDialog = true },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primary,
        ) {
            Box(
                modifier = Modifier.padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "发送问候",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun FamilyMemberCard(
    name: String,
    relation: String,
    avatarTint: Color,
    showCallOnly: Boolean,
    onSendMessage: () -> Unit,
    onCall: () -> Unit,
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularIconBox(
                    icon = Icons.Filled.Person,
                    tint = avatarTint,
                    size = 48.dp,
                    iconSize = 24.dp,
                    backgroundAlpha = 0.15f,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "（$relation）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!showCallOnly) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onSendMessage),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "发送消息",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onCall),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "拨打电话",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentMessageRow(
    sender: String,
    content: String,
    time: String,
    avatarTint: Color,
    showDivider: Boolean,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircularIconBox(
                icon = Icons.Filled.Person,
                tint = avatarTint,
                size = 32.dp,
                iconSize = 16.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$sender: $content",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 56.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline),
            )
        }
    }
}

private fun String.formatMsgTime(): String {
    return try {
        val trimmed = this.trim()
        if (trimmed.contains("T")) {
            trimmed.substringAfter("T").substringBefore(".").substringBeforeLast(":")
        } else {
            trimmed
        }
    } catch (e: Exception) {
        ""
    }
}
