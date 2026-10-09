package com.example.silvercareapp.ui.screens.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.silvercareapp.data.model.FamilyMember
import com.example.silvercareapp.data.model.HealthData
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.components.StatusPill
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryDark
import com.example.silvercareapp.ui.theme.PrimaryLight
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.AiViewModel
import com.example.silvercareapp.viewmodel.DeviceViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.HealthViewModel

enum class HealthTab(val title: String) {
    HEART_RATE("心率"),
    STEPS("步数"),
    BLOOD_OXYGEN("血氧"),
    SLEEP("睡眠")
}

data class BarData(
    val label: String,
    val value: Int,
    val isCurrent: Boolean = false
)

@Composable
fun ChildHealthDetailScreen(
    onBack: () -> Unit,
    healthViewModel: HealthViewModel,
    familyViewModel: FamilyViewModel,
    deviceViewModel: DeviceViewModel,
    aiViewModel: AiViewModel = viewModel(),
    elderId: Long? = null,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(HealthTab.HEART_RATE) }
    val scrollState = rememberScrollState()

    val latestHealth by healthViewModel.latestHealth.collectAsStateWithLifecycle()
    val healthHistory by healthViewModel.healthHistory.collectAsStateWithLifecycle()
    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val devices by deviceViewModel.devices.collectAsStateWithLifecycle()

    // 健康异常 AI 解读状态（本地 ollama 模型）
    val aiResult by aiViewModel.interpretation.collectAsStateWithLifecycle()
    val aiLoading by aiViewModel.isLoading.collectAsStateWithLifecycle()
    val aiError by aiViewModel.error.collectAsStateWithLifecycle()
    var showAiDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        familyViewModel.loadFamilyMembers()
    }

    LaunchedEffect(elderId) {
        elderId?.let {
            healthViewModel.loadLatestHealth(it)
            healthViewModel.loadHealthHistory(it)
            deviceViewModel.loadDevices(it)
        }
    }

    val deviceOnline = devices.firstOrNull()?.isOnline == true

    val member: FamilyMember? = familyMembers.firstOrNull { it.elderUserId == elderId }
    val relationName = member?.relationName ?: "家人"
    val elderName = member?.elderName ?: "未知"
    val heartRate = latestHealth?.heartRate
    val steps = latestHealth?.steps
    val sleepHours = latestHealth?.sleepHours

    val currentValue = when (selectedTab) {
        HealthTab.HEART_RATE -> heartRate?.toString() ?: "--"
        HealthTab.STEPS -> steps?.toString() ?: "--"
        HealthTab.BLOOD_OXYGEN -> latestHealth?.bloodOxygen?.toString() ?: "--"
        HealthTab.SLEEP -> sleepHours?.toString() ?: "--"
    }
    val currentUnit = when (selectedTab) {
        HealthTab.HEART_RATE -> "bpm"
        HealthTab.STEPS -> "步"
        HealthTab.BLOOD_OXYGEN -> "%"
        HealthTab.SLEEP -> "小时"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        DetailTopBar(
            title = "健康详情",
            subtitle = "$relationName · $elderName",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PersonInfoBar(
                relationName = relationName,
                elderName = elderName,
                isOnline = deviceOnline,
            )

            HealthTabs(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )

            CurrentValueCard(
                value = currentValue,
                unit = currentUnit,
                label = "${selectedTab.title} · 最新",
                statusText = if (heartRate != null) "正常" else "暂无数据",
                statusColor = if (heartRate != null) StateSuccess else StateWarning,
            )

            TrendChartCard(history = healthHistory, tab = selectedTab)

            WeeklySummaryCard(history = healthHistory)

            // AI 健康异常解读入口（后端转发本地 ollama 模型，免费）
            AiInterpretCard(
                loading = aiLoading,
                onClick = {
                    aiViewModel.clear()
                    aiViewModel.interpret(
                        "健康异常",
                        buildHealthContext(elderName, relationName, latestHealth, healthHistory),
                    )
                    showAiDialog = true
                },
            )

            HealthTipsCard(relationName = relationName)
        }
    }

    if (showAiDialog) {
        AiInterpretDialog(
            loading = aiLoading,
            result = aiResult,
            error = aiError,
            onDismiss = {
                showAiDialog = false
                aiViewModel.clear()
            },
        )
    }
}

/** 组装用于 AI 解读的健康数据文本 */
private fun buildHealthContext(
    elderName: String,
    relationName: String,
    latest: HealthData?,
    history: List<HealthData>,
): String {
    val sb = StringBuilder()
    sb.append("老人：$elderName（$relationName）。\n")
    if (latest == null) {
        sb.append("暂无最新健康数据。\n")
    } else {
        sb.append("最新心率：${latest.heartRate ?: "无"} bpm；")
        sb.append("步数：${latest.steps ?: "无"}；")
        sb.append("血氧：${latest.bloodOxygen ?: "无"}%；")
        sb.append("睡眠：${latest.sleepHours ?: "无"} 小时；")
        sb.append("血压：${latest.bloodPressureHigh ?: "无"}/${latest.bloodPressureLow ?: "无"} mmHg；")
        sb.append("血糖：${latest.bloodGlucose ?: "无"} mmol/L。\n")
    }
    val hrs = history.mapNotNull { it.heartRate }
    if (hrs.isNotEmpty()) {
        val abnormal = hrs.count { it > 100 || it < 50 }
        sb.append("近${hrs.size}次心率记录中，异常（高于100或低于50）共${abnormal}次。")
    }
    return sb.toString()
}

/** AI 解读入口卡片 */
@Composable
private fun AiInterpretCard(
    loading: Boolean,
    onClick: () -> Unit,
) {
    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !loading, onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CircularIconBox(
                icon = Icons.Filled.Lightbulb,
                tint = Primary,
                size = 40.dp,
                iconSize = 20.dp,
                backgroundAlpha = 0.1f,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (loading) "正在生成 AI 解读…" else "AI 智能解读",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "结合本次健康数据，用大白话解读异常并给出建议",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = if (loading) "稍候" else "查看",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Primary,
            )
        }
    }
}

/** AI 解读结果对话框 */
@Composable
private fun AiInterpretDialog(
    loading: Boolean,
    result: String?,
    error: String?,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "AI 健康解读",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            when {
                loading -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "正在分析健康数据，请稍候…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                error != null -> Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StateError,
                )
                result != null -> Text(
                    text = result,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp,
                )
                else -> Text(
                    text = "暂无解读结果。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "知道了")
            }
        },
    )
}

@Composable
private fun DetailTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PersonInfoBar(
    relationName: String,
    elderName: String,
    isOnline: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryLight),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = (relationName.firstOrNull()?.toString() ?: "?"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Primary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$relationName · $elderName",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant),
                )
                Icon(
                    imageVector = Icons.Filled.Watch,
                    contentDescription = null,
                    tint = if (isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = if (isOnline) "手环在线" else "手环离线",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (isOnline) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HealthTabs(
    selectedTab: HealthTab,
    onTabSelected: (HealthTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HealthTab.values().forEach { tab ->
            val isSelected = selectedTab == tab
            val backgroundColor = if (isSelected) {
                Primary
            } else {
                MaterialTheme.colorScheme.surface
            }
            val textColor = if (isSelected) {
                androidx.compose.ui.graphics.Color.White
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            val borderColor = if (isSelected) {
                Primary
            } else {
                MaterialTheme.colorScheme.outline
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onTabSelected(tab) },
                color = backgroundColor,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, borderColor),
            ) {
                Text(
                    text = tab.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun CurrentValueCard(
    value: String,
    unit: String,
    label: String,
    statusText: String,
    statusColor: androidx.compose.ui.graphics.Color,
) {
    AppCard(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(28.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Primary,
                    fontSize = 56.sp,
                    lineHeight = 56.sp,
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    color = Primary,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            StatusPill(
                text = statusText,
                color = statusColor,
            )
        }
    }
}

@Composable
private fun TrendChartCard(
    history: List<HealthData>,
    tab: HealthTab,
) {
    val metricValue: (HealthData) -> Int? = { data ->
        when (tab) {
            HealthTab.HEART_RATE -> data.heartRate
            HealthTab.STEPS -> data.steps
            HealthTab.BLOOD_OXYGEN -> data.bloodOxygen
            HealthTab.SLEEP -> data.sleepHours?.toInt()
        }
    }

    val barData = history.mapIndexed { index, data ->
        BarData(
            label = data.recordedAt.toHourLabel(),
            value = metricValue(data) ?: 0,
            isCurrent = index == history.lastIndex,
        )
    }

    // 以指标合理上限为基准，避免单条数据撑满整个图表
    val baseMax = when (tab) {
        HealthTab.HEART_RATE -> 160
        HealthTab.STEPS -> 8000
        HealthTab.BLOOD_OXYGEN -> 100
        HealthTab.SLEEP -> 12
    }
    val dataMax = barData.maxOfOrNull { it.value } ?: 0
    val maxValue = (if (dataMax > baseMax) dataMax else baseMax).coerceAtLeast(1)

    AppCard {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "历史趋势（${tab.title}）",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (barData.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "暂无历史数据",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .width(36.dp)
                            .fillMaxHeight()
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End,
                    ) {
                        Text(
                            text = maxValue.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                        )
                        Text(
                            text = (maxValue / 2).toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                        )
                        Text(
                            text = "0",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.5f)
                                .align(Alignment.BottomCenter)
                                .clip(RoundedCornerShape(16.dp))
                                .background(StateSuccess.copy(alpha = 0.05f)),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            barData.forEach { data ->
                                BarChartColumn(
                                    label = data.label,
                                    value = data.value,
                                    maxValue = maxValue,
                                    color = if (data.isCurrent) PrimaryDark else Primary,
                                    modifier = Modifier.width(36.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun String.toHourLabel(): String {
    return try {
        val timePart = this.split("T", " ").getOrNull(1) ?: this
        val hour = timePart.substringBefore(":").toIntOrNull()
        if (hour != null) hour.toString() else timePart.take(5)
    } catch (e: Exception) {
        this.take(5)
    }
}

@Composable
private fun BarChartColumn(
    label: String,
    value: Int,
    maxValue: Int,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val fraction = value.toFloat() / maxValue.toFloat()

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp,
        )
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(120.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .fillMaxHeight(fraction.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                    .background(color),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp,
        )
    }
}

@Composable
private fun WeeklySummaryCard(
    history: List<HealthData>,
) {
    val hrs = history.mapNotNull { it.heartRate }
    val avgHr = if (hrs.isNotEmpty()) hrs.average().toInt() else 0
    val maxHr = hrs.maxOrNull() ?: 0
    val minHr = hrs.minOrNull() ?: 0
    // 心率 > 100 或 < 50 视为异常
    val abnormalCount = hrs.count { it > 100 || it < 50 }

    AppCard {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.DateRange,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "本周概览",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (hrs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "暂无心率数据",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WeeklyStatItem(
                            label = "平均心率",
                            value = avgHr.toString(),
                            unit = "bpm",
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        WeeklyStatItem(
                            label = "最高心率",
                            value = maxHr.toString(),
                            unit = "bpm",
                            valueColor = StateWarning,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WeeklyStatItem(
                            label = "最低心率",
                            value = minHr.toString(),
                            unit = "bpm",
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        WeeklyStatItem(
                            label = "异常次数",
                            value = abnormalCount.toString(),
                            unit = "次",
                            valueColor = StateError,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyStatItem(
    label: String,
    value: String,
    unit: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = valueColor,
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun HealthTipsCard(
    relationName: String,
) {
    AppCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            CircularIconBox(
                icon = Icons.Filled.Lightbulb,
                tint = Primary,
                size = 40.dp,
                iconSize = 20.dp,
                backgroundAlpha = 0.1f,
            )
            Text(
                text = "${relationName}的健康数据已同步。建议保持规律作息，注意早晚温差变化，适当散步有助于心血管健康。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp,
            )
        }
    }
}
