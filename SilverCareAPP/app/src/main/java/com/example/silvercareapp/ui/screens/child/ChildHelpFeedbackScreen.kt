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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.FeedbackViewModel

@Composable
fun ChildHelpFeedbackScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    feedbackViewModel: FeedbackViewModel,
) {
    val scrollState = rememberScrollState()
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf("") }
    var contactText by remember { mutableStateOf("") }
    var showHotlineDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val feedbacks by feedbackViewModel.feedbacks.collectAsState()
    val isSubmitting by feedbackViewModel.isSubmitting.collectAsState()
    val submitSuccess by feedbackViewModel.submitSuccess.collectAsState()
    val errorMessage by feedbackViewModel.errorMessage.collectAsState()

    LaunchedEffect(Unit) {
        feedbackViewModel.loadMyFeedbacks()
    }

    LaunchedEffect(submitSuccess) {
        if (submitSuccess) {
            showFeedbackDialog = false
            feedbackText = ""
            contactText = ""
            showSuccessDialog = true
            feedbackViewModel.resetSubmitSuccess()
        }
    }

    if (showFeedbackDialog) {
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("意见反馈") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        placeholder = { Text("请输入您的建议或问题...") },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                    )
                    OutlinedTextField(
                        value = contactText,
                        onValueChange = { contactText = it },
                        placeholder = { Text("手机号或微信（选填，便于我们回复您）") },
                        enabled = !isSubmitting,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = StateError,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSubmitting,
                    onClick = {
                        feedbackViewModel.submitFeedback(feedbackText, contactText)
                    },
                ) {
                    Text(if (isSubmitting) "提交中..." else "提交", color = Primary)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSubmitting,
                    onClick = { showFeedbackDialog = false },
                ) {
                    Text("取消")
                }
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        )
    }

    if (showHotlineDialog) {
        AlertDialog(
            onDismissRequest = { showHotlineDialog = false },
            title = { Text("客服热线") },
            text = { Text("客服电话：400-123-4567\n\n工作时间：工作日 9:00-18:00\n\n您可以直接拨打或添加客服微信咨询。") },
            confirmButton = {
                TextButton(onClick = { showHotlineDialog = false }) {
                    Text("确定", color = Primary)
                }
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("提交成功") },
            text = { Text("感谢您的反馈，我们会尽快处理！") },
            confirmButton = {
                TextButton(onClick = { showSuccessDialog = false }) {
                    Text("确定", color = Primary)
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
            title = "帮助与反馈",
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
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                    ) {
                        Text(
                            text = "常见问题",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    FaqItem(
                        question = "如何绑定家人设备？",
                        answer = "进入家人管理页面，点击添加家人，按照提示扫描设备二维码或手动输入设备编号即可绑定。",
                    )
                    FaqItem(
                        question = "健康数据多久更新一次？",
                        answer = "设备正常连接时，健康数据每5分钟自动同步一次。您也可以手动下拉刷新获取最新数据。",
                    )
                    FaqItem(
                        question = "收不到告警通知怎么办？",
                        answer = "请检查：1. 通知设置是否开启 2. 手机系统通知权限是否开启 3. 设备是否正常联网",
                    )
                    FaqItem(
                        question = "如何修改紧急联系人？",
                        answer = "进入家人管理 - 紧急联系人管理，可以添加、编辑或删除紧急联系人。",
                    )
                }
            }

            AppCard(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    HelpMenuItem(
                        icon = Icons.Filled.Feedback,
                        title = "意见反馈",
                        subtitle = "告诉我们您的建议和问题",
                        onClick = { showFeedbackDialog = true },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 64.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                    HelpMenuItem(
                        icon = Icons.Filled.ContactPhone,
                        title = "客服热线",
                        subtitle = "400-123-4567（工作日 9:00-18:00",
                        onClick = { showHotlineDialog = true },
                    )
                }
            }

            // 我的反馈记录（真实数据）
            if (feedbacks.isNotEmpty()) {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text(
                            text = "我的反馈（${feedbacks.size}）",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                        feedbacks.forEach { item ->
                            MyFeedbackItem(
                                content = item.content,
                                status = item.status,
                                createdAt = item.createdAt,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyFeedbackItem(
    content: String,
    status: String?,
    createdAt: String,
    modifier: Modifier = Modifier,
) {
    val processed = status.equals("PROCESSED", ignoreCase = true)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = createdAt.take(10).ifBlank { "—" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Surface(
                shape = CircleShape,
                color = (if (processed) StateSuccess else StateWarning).copy(alpha = 0.12f),
            ) {
                Text(
                    text = if (processed) "已处理" else "待处理",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (processed) StateSuccess else StateWarning,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 6.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline),
        )
    }
}

@Composable
private fun FaqItem(
    question: String,
    answer: String,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.HelpOutline,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = question,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        if (expanded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 44.dp, bottom = 12.dp),
            ) {
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 44.dp)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline),
        )
    }
}

@Composable
private fun HelpMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
