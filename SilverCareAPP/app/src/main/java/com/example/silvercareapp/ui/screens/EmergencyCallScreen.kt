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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.sms.SmsHelper
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.PulsingRing
import com.example.silvercareapp.ui.components.SectionTitle
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AlertViewModel
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel

@Composable
fun EmergencyCallScreen(
    onBack: () -> Unit,
    familyViewModel: FamilyViewModel,
    authViewModel: AuthViewModel,
    alertViewModel: AlertViewModel,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var showSOSDialog by remember { mutableStateOf(false) }
    var showCallDialog by remember { mutableStateOf(false) }
    var callName by remember { mutableStateOf("") }
    var showCallingDialog by remember { mutableStateOf(false) }
    var callingName by remember { mutableStateOf("") }
    var pendingPhone by remember { mutableStateOf("") }
    var callPhoneMissing by remember { mutableStateOf(false) }

    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val user by authViewModel.user.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var smsResult by remember { mutableStateOf<SmsHelper.BatchResult?>(null) }
    var smsGranted by remember { mutableStateOf(SmsHelper.hasPermission(context)) }

    val contactPhones = remember(familyMembers) {
        familyMembers.mapNotNull { it.childPhone?.takeIf { p -> p.isNotBlank() } }
    }
    val elderName = user?.name?.takeIf { it.isNotBlank() } ?: "家中老人"

    fun sendSosSms() {
        smsResult = SmsHelper.sendToAll(context, contactPhones, SmsHelper.sosMessage(elderName))
    }

    // 短信权限：仅在与后端告警同时触发时申请，不打断日常使用
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        smsGranted = granted
        if (granted) {
            sendSosSms()
        } else {
            smsResult = SmsHelper.BatchResult(0, listOf("未授予发送短信权限"))
        }
    }

    fun callPhone(phone: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (e: Exception) {
            pendingPhone = phone
            callPhoneMissing = true
            showCallDialog = true
        }
    }

    // 加载家庭成员（子女）列表
    LaunchedEffect(Unit) {
        familyViewModel.loadFamilyMembers()
    }

    if (showSOSDialog) {
        AlertDialog(
            onDismissRequest = { showSOSDialog = false },
            title = { Text("紧急呼叫") },
            text = { Text("确定要发起紧急呼叫吗？将同时通知所有紧急联系人并发送您的位置信息。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSOSDialog = false
                        // 通道一：推送 SOS 告警到后端，子女端 App 在线时可实时收到
                        user?.userId?.let { elderId ->
                            alertViewModel.createAlert(
                                elderUserId = elderId,
                                childUserId = null,
                                alertType = "SOS",
                                title = "紧急 SOS 呼叫",
                                content = "用户发起了紧急呼叫，请尽快联系并关注其位置信息",
                            )
                        }
                        // 通道二：短信兜底 —— 子女端没开 App / 没装 App 时只有这条能必达
                        if (SmsHelper.hasPermission(context)) {
                            smsGranted = true
                            sendSosSms()
                        } else {
                            smsPermissionLauncher.launch(SmsHelper.PERMISSION)
                        }
                        val target = familyMembers.firstOrNull { it.childPhone?.isNotBlank() == true }
                        if (target != null) {
                            callPhone(target.childPhone!!)
                        } else {
                            callingName = "所有紧急联系人"
                            showCallingDialog = true
                        }
                    },
                ) {
                    Text("确认呼叫", color = StateError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSOSDialog = false }) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showCallDialog) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            title = { Text(if (callPhoneMissing) "无法拨号" else "拨打电话") },
            text = {
                Text(
                    if (callPhoneMissing) "$callName 未关联电话号码，请在「家人联络」中添加"
                    else "确定要拨打 $callName 的电话吗？"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCallDialog = false
                        if (!callPhoneMissing) callPhone(pendingPhone)
                    },
                ) {
                    Text(if (callPhoneMissing) "确定" else "拨打", color = MaterialTheme.colorScheme.primary)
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

    if (showCallingDialog) {
        AlertDialog(
            onDismissRequest = { showCallingDialog = false },
            title = { Text("正在呼叫") },
            text = { Text("正在呼叫 $callingName，请稍候...") },
            confirmButton = {
                TextButton(onClick = { showCallingDialog = false }) {
                    Text("挂断", color = StateError)
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    smsResult?.let { result ->
        SmsReportDialog(
            result = result,
            onDismiss = { smsResult = null },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 16.dp),
    ) {
        BackTopBar(title = "紧急呼叫", onBack = onBack)

        // SOS 按钮区
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                PulsingRing(color = StateError, initialSize = 176.dp)
                Surface(
                    shape = CircleShape,
                    color = StateError,
                    modifier = Modifier
                        .size(144.dp)
                        .clickable { showSOSDialog = true },
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "紧急呼叫",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "紧急呼叫",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "长按手环 SOS 按钮 3 秒即可触发紧急呼叫",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // 短信通道未开启时的引导：紧急求助光靠 App 推送不够，家人在线才能收到
        if (!smsGranted) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                color = StateError.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, StateError.copy(alpha = 0.30f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sms,
                        contentDescription = null,
                        tint = StateError,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "短信通知未开启",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "开启后，紧急呼叫会同时给家属发短信，家人即使没装 App 也能收到",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { smsPermissionLauncher.launch(SmsHelper.PERMISSION) }) {
                        Text("开启", color = StateError, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // 紧急联系人快捷列表
        SectionTitle(
            text = "紧急联系人",
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (familyMembers.isNotEmpty()) {
                familyMembers.forEachIndexed { index, member ->
                    val avatarColor = if (index % 2 == 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val displayName = member.childName?.takeIf { it.isNotBlank() }
                        ?: member.relationName.takeIf { it.isNotBlank() } ?: "家人"
                    val displayPhone = member.childPhone?.takeIf { it.isNotBlank() } ?: "未关联电话"
                    QuickCallContactItem(
                        name = displayName,
                        relation = "",
                        phone = displayPhone,
                        avatarColor = avatarColor,
                        outlined = index % 2 != 0,
                        onCall = {
                            callName = displayName
                            val phone = member.childPhone?.takeIf { it.isNotBlank() }
                            if (phone != null) {
                                callPhone(phone)
                            } else {
                                callPhoneMissing = true
                                showCallDialog = true
                            }
                        },
                    )
                }
            } else {
                // 暂无关联家人，保留占位提示
                QuickCallContactItem(
                    name = "暂无关联家人",
                    relation = "",
                    phone = "请在「家人联络」中添加",
                    avatarColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    outlined = true,
                )
            }
        }

        // 温馨提示
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = StateInfo.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, StateInfo.copy(alpha = 0.2f)),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(StateInfo.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = StateInfo,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "温馨提示",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "紧急呼叫将通知所有联系人并发送您的位置信息",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCallContactItem(
    name: String,
    relation: String,
    phone: String,
    avatarColor: Color,
    outlined: Boolean,
    onCall: (() -> Unit)? = null,
) {
    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(avatarColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = avatarColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = relation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        if (onCall != null) {
            if (outlined) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.clickable(onClick = onCall),
                ) {
                    Text(
                        text = "拨打",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onCall),
                ) {
                    Text(
                        text = "拨打",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}
}

/**
 * 短信结果对话框：如实展示每个号码的投递状态。
 * 刚发出时是「已提交，等待模块回执」，运营商回执到达后由 SmsSentReceiver 更新为最终结果。
 */
@Composable
private fun SmsReportDialog(
    result: SmsHelper.BatchResult,
    onDismiss: () -> Unit,
) {
    val batch by SmsHelper.lastBatch.collectAsStateWithLifecycle()
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (result.ok) "已通知家属" else "短信未能发出",
                color = if (result.ok) StateSuccess else StateError,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (result.ok) {
                        "已通过短信通道向 ${result.submitted} 位家属发送紧急求助："
                    } else {
                        "短信通道未能工作，请直接打电话联系家人："
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                batch.forEach { dispatch ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = SmsHelper.mask(dispatch.phone),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = dispatch.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = when (dispatch.status) {
                                SmsHelper.Status.SENT -> StateSuccess
                                SmsHelper.Status.FAILED -> StateError
                                SmsHelper.Status.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
                result.problems.forEach { problem ->
                    Text(
                        text = problem,
                        style = MaterialTheme.typography.bodySmall,
                        color = StateError,
                    )
                }
                if (result.ok) {
                    Text(
                        text = "提示：短信只代表已提交给手机短信模块，能否送达取决于运营商网络。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("知道了", color = MaterialTheme.colorScheme.primary)
            }
        },
    )
}
