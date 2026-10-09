package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.BarChartItem
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.HealthViewModel

@Composable
fun HealthDataScreen(
    authViewModel: AuthViewModel,
    healthViewModel: HealthViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableStateOf(0) }
    var showRecordDialog by remember { mutableStateOf(false) }

    val user by authViewModel.user.collectAsState()
    val latestHealth by healthViewModel.latestHealth.collectAsState()
    val healthHistory by healthViewModel.healthHistory.collectAsState()

    LaunchedEffect(Unit) {
        val elderId = user?.userId ?: 1L
        healthViewModel.loadLatestHealth(elderId)
        healthViewModel.loadHealthHistory(elderId)
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(title = "健康数据", onBack = onBack)

        // 手动录入体征
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { showRecordDialog = true },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "录入体征",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }
        }

        // Tab Pills（6 个指标总宽超出屏宽，改为可左右滑动，避免「血糖」被裁切/折行）
        val tabs = listOf("心率", "步数", "血氧", "睡眠", "血压", "血糖")
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedTab
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { selectedTab = index },
                ) {
                    Text(
                        text = tab,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // 当前值卡
        val currentValue: String = when (selectedTab) {
            0 -> latestHealth?.heartRate?.toString() ?: "--"
            1 -> latestHealth?.steps?.toString() ?: "--"
            2 -> latestHealth?.bloodOxygen?.toString() ?: "--"
            3 -> latestHealth?.sleepHours?.toString() ?: "--"
            4 -> {
                val high = latestHealth?.bloodPressureHigh
                val low = latestHealth?.bloodPressureLow
                if (high == null && low == null) "--" else "${high ?: "--"}/${low ?: "--"}"
            }
            else -> latestHealth?.bloodGlucose?.toString() ?: "--"
        }
        val currentUnit: String = when (selectedTab) {
            0 -> "bpm"
            1 -> "步"
            2 -> "%"
            3 -> "h"
            4 -> "mmHg"
            else -> "mmol/L"
        }
        val currentLabel: String = when (selectedTab) {
            0 -> "当前心率"
            1 -> "当前步数"
            2 -> "当前血氧"
            3 -> "当前睡眠"
            4 -> "当前血压（高压/低压）"
            else -> "当前血糖"
        }
        val statusText: String
        val statusColor: Color
        val statusIcon: androidx.compose.ui.graphics.vector.ImageVector
        when (selectedTab) {
            0 -> {
                val hr = latestHealth?.heartRate
                if (hr == null) {
                    statusText = "--"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else if (hr in 60..100) {
                    statusText = "正常"
                    statusColor = StateSuccess
                    statusIcon = Icons.Filled.CheckCircle
                } else if (hr > 100) {
                    statusText = "偏高"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else {
                    statusText = "偏低"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                }
            }
            2 -> {
                val spo2 = latestHealth?.bloodOxygen
                if (spo2 == null) {
                    statusText = "--"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else if (spo2 >= 95) {
                    statusText = "正常"
                    statusColor = StateSuccess
                    statusIcon = Icons.Filled.CheckCircle
                } else {
                    statusText = "偏低"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                }
            }
            4 -> {
                val high = latestHealth?.bloodPressureHigh
                val low = latestHealth?.bloodPressureLow
                if (high == null && low == null) {
                    statusText = "--"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else if ((high != null && high >= 140) || (low != null && low >= 90)) {
                    statusText = "偏高"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else if ((high != null && high < 90) || (low != null && low < 60)) {
                    statusText = "偏低"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else {
                    statusText = "正常"
                    statusColor = StateSuccess
                    statusIcon = Icons.Filled.CheckCircle
                }
            }
            5 -> {
                val glucose = latestHealth?.bloodGlucose
                if (glucose == null) {
                    statusText = "--"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else if (glucose > 7.0) {
                    statusText = "偏高"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else if (glucose < 3.9) {
                    statusText = "偏低"
                    statusColor = StateWarning
                    statusIcon = Icons.Filled.Warning
                } else {
                    statusText = "正常"
                    statusColor = StateSuccess
                    statusIcon = Icons.Filled.CheckCircle
                }
            }
            else -> {
                statusText = "正常"
                statusColor = StateSuccess
                statusIcon = Icons.Filled.CheckCircle
            }
        }
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = currentValue,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = currentUnit,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = currentLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusBadge(text = statusText, color = statusColor, icon = statusIcon)
            }
        }

        // 近期趋势（按所选指标切换）
        val trendTitle = when (selectedTab) {
            0 -> "近期心率趋势"
            1 -> "近期步数趋势"
            2 -> "近期血氧趋势"
            3 -> "近期睡眠趋势"
            4 -> "近期血压趋势"
            else -> "近期血糖趋势"
        }
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Column {
                Text(
                    text = trendTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(16.dp))
                val trendData: List<TrendBar> = if (healthHistory.isNotEmpty()) {
                    healthHistory
                        .take(7)
                        .reversed()
                        .mapIndexed { index, data ->
                            val point: Pair<Float?, Float> = when (selectedTab) {
                                0 -> (data.heartRate?.toFloat() to 120f)
                                1 -> (data.steps?.toFloat() to 10000f)
                                2 -> (data.bloodOxygen?.toFloat() to 100f)
                                3 -> (data.sleepHours?.toFloat() to 10f)
                                4 -> (data.bloodPressureHigh?.toFloat() to 180f)
                                else -> (data.bloodGlucose?.toFloat() to 15f)
                            }
                            val value = point.first
                            val fraction = if (value != null) (value / point.second).coerceIn(0f, 1f) else 0f
                            val color = when (selectedTab) {
                                0 -> when {
                                    value == null -> StateWarning
                                    value in 60f..100f -> StateSuccess
                                    else -> StateWarning
                                }
                                2 -> if (value == null) StateWarning else if (value >= 95f) StateSuccess else StateWarning
                                4 -> if (value == null) StateWarning else if (value in 90f..139f) StateSuccess else StateWarning
                                5 -> if (value == null) StateWarning else if (value in 3.9f..7.0f) StateSuccess else StateWarning
                                else -> StateSuccess
                            }
                            TrendBar("${index + 1}", fraction, color)
                        }
                } else {
                    emptyList()
                }

                if (trendData.isEmpty()) {
                    Text(
                        text = "暂无健康数据，请先同步手环数据",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        textAlign = TextAlign.Center,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        trendData.forEach { item ->
                            BarChartItem(
                                label = item.label,
                                fraction = item.fraction,
                                color = item.color,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // 本周统计
        val heartRates = healthHistory.mapNotNull { it.heartRate }
        val avgHeartRateText =
            if (heartRates.isNotEmpty()) heartRates.average().toInt().toString() else "--"
        val maxHeartRateText = heartRates.maxOrNull()?.toString() ?: "--"
        val minHeartRateText = heartRates.minOrNull()?.toString() ?: "--"
        val anomalyCount = heartRates.count { it !in 60..100 }
        val anomalyText = if (heartRates.isNotEmpty()) anomalyCount.toString() else "--"
        Text(
            text = "本周统计",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    label = "平均心率",
                    value = avgHeartRateText,
                    unit = "bpm",
                    valueColor = MaterialTheme.colorScheme.onBackground,
                    unitColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                SummaryCard(
                    label = "最高心率",
                    value = maxHeartRateText,
                    unit = "bpm 偏高",
                    valueColor = StateWarning,
                    unitColor = StateWarning,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    label = "最低心率",
                    value = minHeartRateText,
                    unit = "bpm 正常",
                    valueColor = MaterialTheme.colorScheme.onBackground,
                    unitColor = StateSuccess,
                    modifier = Modifier.weight(1f),
                )
                SummaryCard(
                    label = "异常次数",
                    value = anomalyText,
                    unit = "次 需关注",
                    valueColor = StateError,
                    unitColor = StateError,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 健康提示卡
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularIconBox(
                    icon = Icons.Filled.Lightbulb,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                Column {
                    Text(
                        text = "健康提示",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "今日心率平稳，继续保持良好作息",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (showRecordDialog) {
            RecordHealthDialog(
                onDismiss = { showRecordDialog = false },
                onConfirm = { hr, steps, spo2, sleep, bpHigh, bpLow, glucose ->
                    showRecordDialog = false
                    val elderId = user?.userId ?: 1L
                    healthViewModel.recordHealth(elderId, hr, steps, spo2, sleep, bpHigh, bpLow, glucose)
                },
            )
        }
    }
}

@Composable
private fun RecordHealthDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        heartRate: Int?,
        steps: Int?,
        bloodOxygen: Int?,
        sleepHours: Double?,
        bloodPressureHigh: Int?,
        bloodPressureLow: Int?,
        bloodGlucose: Double?
    ) -> Unit,
) {
    var heartRateText by remember { mutableStateOf("") }
    var stepsText by remember { mutableStateOf("") }
    var spo2Text by remember { mutableStateOf("") }
    var sleepText by remember { mutableStateOf("") }
    var bpHighText by remember { mutableStateOf("") }
    var bpLowText by remember { mutableStateOf("") }
    var glucoseText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("录入体征") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = heartRateText,
                    onValueChange = { heartRateText = it.filter { c -> c.isDigit() } },
                    label = { Text("心率 (bpm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bpHighText,
                        onValueChange = { bpHighText = it.filter { c -> c.isDigit() } },
                        label = { Text("高压 mmHg") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = bpLowText,
                        onValueChange = { bpLowText = it.filter { c -> c.isDigit() } },
                        label = { Text("低压 mmHg") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = glucoseText,
                    onValueChange = { glucoseText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("血糖 (mmol/L)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = spo2Text,
                    onValueChange = { spo2Text = it.filter { c -> c.isDigit() } },
                    label = { Text("血氧 (%)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it.filter { c -> c.isDigit() } },
                    label = { Text("步数") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = sleepText,
                    onValueChange = { sleepText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("睡眠 (小时)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        heartRateText.toIntOrNull(),
                        stepsText.toIntOrNull(),
                        spo2Text.toIntOrNull(),
                        sleepText.toDoubleOrNull(),
                        bpHighText.toIntOrNull(),
                        bpLowText.toIntOrNull(),
                        glucoseText.toDoubleOrNull(),
                    )
                },
            ) {
                Text("保存", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        },
    )
}

@Composable
private fun StatusBadge(
    text: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(50),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
        }
    }
}

@Composable
private fun SummaryCard(
    label: String,
    value: String,
    unit: String,
    valueColor: Color,
    unitColor: Color,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor,
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = unitColor,
            )
        }
    }
}

internal data class TrendBar(
    val label: String,
    val fraction: Float,
    val color: Color,
)
