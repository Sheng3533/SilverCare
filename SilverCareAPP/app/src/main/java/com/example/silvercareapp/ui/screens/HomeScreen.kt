package com.example.silvercareapp.ui.screens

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.R
import com.example.silvercareapp.data.model.Device
import com.example.silvercareapp.data.model.HealthData
import com.example.silvercareapp.data.model.Alert
import com.example.silvercareapp.sms.SmsHelper
import com.example.silvercareapp.ui.components.CheckInCard
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.components.FamilyCareCard
import com.example.silvercareapp.ui.components.LeftBarCard
import com.example.silvercareapp.ui.components.StatusDot
import com.example.silvercareapp.ui.components.buildDialIntent
import com.example.silvercareapp.ui.components.matchContactPhone
import com.example.silvercareapp.ui.components.rememberTts
import com.example.silvercareapp.ui.components.rememberVoiceRecognizer
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import kotlinx.coroutines.delay
import com.example.silvercareapp.viewmodel.AlertViewModel
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.CheckInViewModel
import com.example.silvercareapp.viewmodel.DeviceViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.HealthViewModel
import com.example.silvercareapp.viewmodel.MessageViewModel

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    healthViewModel: HealthViewModel,
    deviceViewModel: DeviceViewModel,
    onNavigate: (String) -> Unit,
    alertViewModel: AlertViewModel = viewModel(),
    checkInViewModel: CheckInViewModel = viewModel(),
    familyViewModel: FamilyViewModel = viewModel(),
    messageViewModel: MessageViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val tts = rememberTts()
    val user by authViewModel.user.collectAsState()
    val latestHealth by healthViewModel.latestHealth.collectAsState()
    val devices by deviceViewModel.devices.collectAsState()
    val alerts by alertViewModel.alerts.collectAsState()
    val checkInStatus by checkInViewModel.today.collectAsState()
    val checkInLoading by checkInViewModel.isLoading.collectAsState()
    val checkInSuccess by checkInViewModel.checkInSuccess.collectAsState()
    val familyMembers by familyViewModel.familyMembers.collectAsState()
    val careMessages by messageViewModel.messages.collectAsState()

    var isRefreshing by remember { mutableStateOf(false) }
    var voiceHint by remember { mutableStateOf<String?>(null) }

    val myUserId = user?.userId
    // 家人发给「我」的最近一条留言（家人关怀卡大字展示 + 语音播报）
    val latestCareMessage = careMessages.firstOrNull { it.toUserId == myUserId }
    val careSenderName = latestCareMessage?.let { msg ->
        familyMembers.firstOrNull { it.childUserId == msg.fromUserId }?.childName
    }

    // 语音拨号：系统语音识别（免费、无需录音权限）→ 匹配家人 → 调起拨号盘
    val startVoiceInput = rememberVoiceRecognizer(
        onResult = { spoken ->
            val candidates = familyMembers.flatMap { member ->
                val phone = member.childPhone
                if (phone.isNullOrBlank()) {
                    emptyList()
                } else {
                    listOfNotNull(
                        member.relationName.takeIf { it.isNotBlank() }?.let { it to phone },
                        member.childName?.takeIf { it.isNotBlank() }?.let { it to phone },
                    )
                }
            }
            val phone = matchContactPhone(spoken, candidates)
            if (phone != null) {
                val target = candidates.firstOrNull { it.second == phone }?.first ?: "家人"
                voiceHint = "正在呼叫「$target」"
                tts.speak("好的，正在为您呼叫$target")
                runCatching { context.startActivity(buildDialIntent(phone)) }
            } else {
                voiceHint = "没听清要打给谁，请再说一次，例如「给儿子打电话」"
                tts.speak("没有听清您要打给谁，请再说一次")
            }
        },
        onUnavailable = {
            voiceHint = "当前设备没有可用的语音识别服务"
            tts.speak("当前设备没有可用的语音识别服务")
        },
    )

    LaunchedEffect(Unit) {
        val elderId = user?.userId ?: 1L
        healthViewModel.loadLatestHealth(elderId)
        deviceViewModel.loadDevices()
        alertViewModel.loadAlerts()
        checkInViewModel.loadMyToday()
        familyViewModel.loadFamilyMembers()
        messageViewModel.loadMessages()
    }

    // 报平安成功 → 语音反馈
    LaunchedEffect(checkInSuccess) {
        if (checkInSuccess) {
            tts.speak("已经为您报平安，家人放心了")
            checkInViewModel.resetCheckInSuccess()
        }
    }

    // 下拉刷新：重新拉取最新健康数据与设备状态
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            delay(800)
            isRefreshing = false
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            val elderId = user?.userId ?: 1L
            healthViewModel.loadLatestHealth(elderId)
            deviceViewModel.loadDevices()
        },
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 16.dp),
        ) {
        // 顶部 — Logo + 标题 + 通知
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.img_logo),
                    contentDescription = "银龄伴侣",
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "银龄伴侣",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "通知",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                    StatusDot(
                        color = StateError,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 8.dp),
                        size = 8.dp,
                    )
                }
            }
        }

        // 用户问候 — 横幅
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp)),
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.img_banner),
                contentDescription = "首页横幅",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.2f)),
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    text = "早上好，${user?.name ?: "王秀兰"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "今天状态良好",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                )
            }
        }

        // 每日平安打卡（老人端最高频动作，放首屏最显眼处）
        CheckInCard(
            status = checkInStatus,
            isSubmitting = checkInLoading,
            onCheckIn = { checkInViewModel.checkIn() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        )

        // 语音拨号（说「给儿子打电话」即可唤起拨号盘）
        VoiceCallButton(
            hint = voiceHint,
            onClick = startVoiceInput,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

        // 家人关怀留言 — 大字展示 + 语音朗读
        if (latestCareMessage != null) {
            FamilyCareCard(
                senderName = careSenderName,
                content = latestCareMessage.content,
                isRead = latestCareMessage.isRead,
                onSpeak = {
                    val prefix = careSenderName?.let { "$it 说：" } ?: "家人留言："
                    tts.speak(prefix + latestCareMessage.content)
                },
                onOpen = { onNavigate(Routes.ELDER_MESSAGES) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            )
        }

        // 健康概览 — 2×2 网格
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "健康概览",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "查看全部",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onNavigate(Routes.HEALTH_DATA) },
            )
        }
        HealthMetricGrid(
            latestHealth = latestHealth,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            onNavigate = onNavigate,
        )

        // 我的设备
        Text(
            text = "我的设备",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp),
        )
        DeviceStatusCard(
            device = devices.firstOrNull(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            onNavigate = onNavigate,
        )

        // 快捷操作
        Text(
            text = "快捷操作",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 12.dp),
        )
        QuickActionsGrid(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            onNavigate = onNavigate,
            onSimulateFall = {
                devices.firstOrNull()?.id?.let { deviceId ->
                    deviceViewModel.reportFall(deviceId)
                    alertViewModel.loadAlerts()
                }
            },
        )
    }

    // 跌倒确认倒计时弹窗：设备检测到跌倒后，给老人 30 秒确认；超时未确认则自动 SOS
    val currentElderId = user?.userId ?: 0L
    val fallAlert = alerts.firstOrNull {
        it.alertType == "FALL" && it.isHandled != true && it.elderUserId == currentElderId
    }
    if (fallAlert != null) {
        FallConfirmDialog(
            alertId = fallAlert.id,
            alertViewModel = alertViewModel,
            elderUserId = currentElderId,
            elderName = user?.name?.takeIf { it.isNotBlank() } ?: "家中老人",
            contactPhones = familyMembers.mapNotNull { it.childPhone?.takeIf { p -> p.isNotBlank() } },
            onCallHelp = { onNavigate(Routes.EMERGENCY_CALL) },
            onNavigate = onNavigate,
        )
    }
}

}

/**
 * 语音拨号入口：老人点一下即可说话，App 用系统语音识别匹配家人并调起拨号盘。
 * 图标用 emoji（🎤）以避开 material-icons-extended 依赖。
 */
@Composable
private fun VoiceCallButton(
    hint: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StateInfo.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, StateInfo.copy(alpha = 0.30f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "🎤",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "语音拨号",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "点一下，直接说「给儿子打电话」",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (hint != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun HealthMetricGrid(
    latestHealth: HealthData?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val metrics = listOf(
        HealthMetric("${latestHealth?.heartRate ?: "--"}", "bpm 心率", StateSuccess, Icons.Filled.MonitorHeart),
        HealthMetric("${latestHealth?.steps ?: "--"}", "步", MaterialTheme.colorScheme.primary, Icons.Filled.DirectionsWalk),
        HealthMetric("${latestHealth?.bloodOxygen?.let { "$it%" } ?: "--"}", "血氧", StateInfo, Icons.Filled.Air),
        HealthMetric("${latestHealth?.sleepHours ?: "--"}", "小时 睡眠", MaterialTheme.colorScheme.onSurfaceVariant, Icons.Filled.Bedtime),
    )
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        metrics.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { metric ->
                    LeftBarCard(
                        barColor = metric.color,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CircularIconBox(
                                icon = metric.icon,
                                tint = metric.color,
                                size = 32.dp,
                                iconSize = 16.dp,
                            )
                            Text(
                                text = metric.value,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = metric.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class HealthMetric(
    val value: String,
    val label: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Composable
private fun DeviceStatusCard(
    device: Device?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isOnline = device?.isOnline == true
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onNavigate(Routes.DEVICE_SETTINGS) },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.img_device),
                contentDescription = device?.deviceName ?: "暂无设备",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = device?.deviceName ?: "暂无设备",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(6.dp))
                    StatusDot(color = if (isOnline) StateSuccess else StateError, size = 6.dp)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isOnline) "已连接" else "未连接",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) StateSuccess else StateError,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.BatteryFull,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "电量 ${device?.batteryLevel ?: 0}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = "查看详情",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun QuickActionsGrid(
    onNavigate: (String) -> Unit,
    onSimulateFall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actions = listOf(
        QuickAction("紧急呼叫", StateError, Icons.Filled.Call, Routes.EMERGENCY_CALL),
        QuickAction("健康报告", MaterialTheme.colorScheme.primary, Icons.Filled.Description, Routes.HEALTH_REPORT),
        QuickAction("用药提醒", StateInfo, Icons.Filled.Schedule, Routes.MEDICATION_REMINDER),
        QuickAction("就医复诊", StateWarning, Icons.Filled.Medication, Routes.MEDICAL_RECORDS),
        QuickAction("认知游戏", StateSuccess, Icons.Filled.Psychology, Routes.COGNITIVE_GAME),
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        actions.chunked(4).forEach { rowActions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                rowActions.forEach { action ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigate(action.route) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CircularIconBox(
                            icon = action.icon,
                            tint = action.color,
                            size = 48.dp,
                            iconSize = 20.dp,
                        )
                        Text(
                            text = action.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                // 末行不足 4 个时补空位，保持与上一行列对齐
                repeat(4 - rowActions.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
    // 跌倒检测演示入口（真实场景由手环自动上报，此处用于体验联动 SOS 流程）
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clickable(onClick = onSimulateFall),
        shape = RoundedCornerShape(16.dp),
        color = StateError.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, StateError.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = StateError,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "模拟跌倒检测（演示联动 SOS）",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = StateError,
            )
        }
    }
}

private data class QuickAction(
    val label: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String,
)

/**
 * 跌倒确认倒计时弹窗：设备检测到跌倒后，给老人 30 秒确认窗口。
 * - 「我安全」：标记该跌倒告警为已处理，关闭弹窗。
 * - 「立即呼叫家属」：标记已处理并跳转到紧急呼叫页发起 SOS。
 * - 倒计时归零仍未操作：自动标记已处理并发起 SOS 告警。
 */
@Composable
private fun FallConfirmDialog(
    alertId: Long,
    alertViewModel: AlertViewModel,
    elderUserId: Long,
    elderName: String,
    contactPhones: List<String>,
    onCallHelp: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val context = LocalContext.current
    var countdown by remember { mutableStateOf(30) }
    var autoTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(alertId) {
        while (countdown > 0) {
            delay(1000)
            countdown -= 1
        }
        if (!autoTriggered) {
            autoTriggered = true
            alertViewModel.markAlertHandled(alertId)
            alertViewModel.createAlert(
                elderUserId = elderUserId,
                childUserId = null,
                alertType = "SOS",
                title = "跌倒自动求助",
                content = "检测到跌倒且未及时确认，已自动向家属发起 SOS 求助",
            )
            // 老人没响应时，子女端 App 大概率也没人盯着 —— 这时短信才是唯一可靠的通道
            SmsHelper.sendToAll(context, contactPhones, SmsHelper.fallMessage(elderName))
            onCallHelp()
        }
    }

    AlertDialog(
        onDismissRequest = { /* 必须由用户主动选择，不能误触关闭 */ },
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "检测到跌倒",
                color = StateError,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "系统检测到您可能跌倒。请确认您是否安全？",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "$countdown",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = StateError,
                    )
                    Text(
                        text = "秒后若未操作，将自动向家属发起 SOS 求助",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!SmsHelper.hasPermission(context)) {
                    Text(
                        text = "短信通知未开启，本次求助只能通过 App 推送给家人（可在「紧急呼叫」页开启）",
                        style = MaterialTheme.typography.bodySmall,
                        color = StateError,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    alertViewModel.markAlertHandled(alertId)
                    onNavigate(Routes.EMERGENCY_CALL)
                },
            ) {
                Text("立即呼叫家属", color = StateError, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = { alertViewModel.markAlertHandled(alertId) },
            ) {
                Text("我安全", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}
