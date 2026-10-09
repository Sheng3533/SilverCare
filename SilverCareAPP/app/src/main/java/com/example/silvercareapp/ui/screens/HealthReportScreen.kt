package com.example.silvercareapp.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.silvercareapp.data.model.HealthData
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.BarChartItem
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.components.ProgressBar
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.HealthViewModel
import com.example.silvercareapp.viewmodel.MessageViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HealthReportScreen(
    onBack: () -> Unit,
    messageViewModel: MessageViewModel,
    familyViewModel: FamilyViewModel,
    authViewModel: AuthViewModel,
    healthViewModel: HealthViewModel,
    elderId: Long? = null,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var showShareDialog by remember { mutableStateOf(false) }
    var showDownloadDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }
    var showSharePicker by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val user by authViewModel.user.collectAsState()
    val familyMembers by familyViewModel.familyMembers.collectAsState()
    val latestHealth by healthViewModel.latestHealth.collectAsState()
    val healthHistory by healthViewModel.healthHistory.collectAsState()
    val weeklyReport by healthViewModel.weeklyReport.collectAsState()

    val userId = elderId ?: user?.userId ?: 1L
    LaunchedEffect(userId) {
        healthViewModel.loadLatestHealth(userId)
        healthViewModel.loadHealthHistory(userId)
        healthViewModel.loadWeeklyReport(userId)
        familyViewModel.loadFamilyMembers()
    }

    // 基于真实健康数据计算报告
    val report = remember(healthHistory, latestHealth) {
        computeHealthReport(healthHistory, latestHealth)
    }

    fun reportText(): String {
        val sb = StringBuilder()
        sb.append("=== 银龄健康报告 ===\n\n")
        sb.append("报告周期: ${report.period}\n")
        sb.append(
            if (report.overall != null) "综合评分: ${report.overall}分 - ${report.overallLabel}\n\n"
            else "综合评分: 暂无数据（请先同步健康数据）\n\n"
        )
        sb.append("【评分详情】\n")
        sb.append("- 心血管: ${report.cardiovascular?.toString() ?: "--"}分\n")
        sb.append("- 运动量: ${report.activity?.toString() ?: "--"}分\n")
        sb.append("- 睡眠: ${report.sleep?.toString() ?: "--"}分\n")
        sb.append("- 生活规律: ${report.regularity?.toString() ?: "--"}分\n\n")
        sb.append("【健康概览】\n")
        sb.append("- 平均心率: ${report.avgHeartRate?.toString() ?: "--"} bpm\n")
        sb.append("- 日均步数: ${report.avgSteps?.toString() ?: "--"} 步\n")
        sb.append("- 平均睡眠: ${report.avgSleep?.toString() ?: "--"} 小时\n\n")
        sb.append("【主要发现】\n")
        if (report.findings.isEmpty()) {
            sb.append("1. 暂无健康数据，请先在「健康数据」页同步设备数据\n")
        } else {
            report.findings.forEachIndexed { i, f -> sb.append("${i + 1}. ${f.title}：${f.desc}\n") }
        }
        sb.append("\n生成时间: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(java.util.Date())}")
        return sb.toString()
    }

    fun downloadReport() {
        try {
            val text = reportText()
            val fileName = "SilverCare_HealthReport_${System.currentTimeMillis()}.txt"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)
            file.writeText(text, Charsets.UTF_8)
            successMessage = "报告已下载到：\nDownload/$fileName"
            showSuccessDialog = true
        } catch (e: Exception) {
            try {
                val text = reportText()
                val fileName = "SilverCare_HealthReport_${System.currentTimeMillis()}.txt"
                val file = File(context.getExternalFilesDir(null), fileName)
                file.writeText(text, Charsets.UTF_8)
                successMessage = "报告已保存到：\n${file.absolutePath}"
                showSuccessDialog = true
            } catch (e2: Exception) {
                successMessage = "下载失败：${e2.message}"
                showSuccessDialog = true
            }
        }
    }

    fun shareReport() {
        try {
            val text = reportText()
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
                putExtra(Intent.EXTRA_SUBJECT, "银龄健康报告")
            }
            context.startActivity(Intent.createChooser(intent, "分享健康报告"))
            successMessage = "已调起分享面板"
            showSuccessDialog = true
        } catch (e: Exception) {
            successMessage = "分享失败：${e.message}"
            showSuccessDialog = true
        }
    }

    fun sendToFamily(childUserId: Long, familyName: String) {
        scope.launch {
            val summary = if (report.overall != null) {
                "综合评分: ${report.overall}分 - ${report.overallLabel}\n" +
                    "平均心率: ${report.avgHeartRate ?: "--"} bpm，日均步数: ${report.avgSteps ?: "--"}，平均睡眠: ${report.avgSleep ?: "--"} 小时"
            } else {
                "暂无健康数据，请提醒老人同步设备数据"
            }
            val text = "【银龄健康报告】\n\n$summary\n\n查看完整报告请打开App"
            messageViewModel.sendMessage(childUserId, text)
            successMessage = "健康报告已发送给$familyName"
            showSuccessDialog = true
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(title = "健康报告", onBack = onBack)

        // 报告头卡
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "健康报告",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = report.period,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (report.overall != null) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = report.overall.toString(),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "分",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Text(
                            text = "暂无数据",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (report.overall != null) {
                    Surface(
                        color = StateSuccess.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = StateSuccess,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = report.overallLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = StateSuccess,
                            )
                        }
                    }
                }
            }
        }

        // 本周概览（后端按自然周真实聚合）
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            contentPadding = PaddingValues(20.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "本周概览",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = weeklyReport?.let { "${it.weekStart ?: ""} ~ ${it.weekEnd ?: ""}" } ?: "—",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(12.dp))
                if (weeklyReport?.hasData != true) {
                    Text(
                        text = "本周暂无健康数据记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                    )
                } else {
                    val wr = weeklyReport
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WeeklyMetric(
                            label = "平均心率",
                            value = wr?.avgHeartRate?.toString() ?: "—",
                            unit = "bpm",
                            modifier = Modifier.weight(1f),
                        )
                        WeeklyMetric(
                            label = "日均步数",
                            value = wr?.avgSteps?.toString() ?: "—",
                            unit = "步",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WeeklyMetric(
                            label = "平均睡眠",
                            value = wr?.avgSleepHours?.toString() ?: "—",
                            unit = "小时",
                            modifier = Modifier.weight(1f),
                        )
                        WeeklyMetric(
                            label = "心率异常",
                            value = wr?.anomalyCount?.toString() ?: "—",
                            unit = "次",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WeeklyMetric(
                            label = "平均血压",
                            value = if (wr?.avgBloodPressureHigh == null && wr?.avgBloodPressureLow == null) {
                                "—"
                            } else {
                                "${wr?.avgBloodPressureHigh ?: "--"}/${wr?.avgBloodPressureLow ?: "--"}"
                            },
                            unit = "mmHg",
                            modifier = Modifier.weight(1f),
                        )
                        WeeklyMetric(
                            label = "平均血糖",
                            value = wr?.avgBloodGlucose?.toString() ?: "—",
                            unit = "mmol/L",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "本周有 ${wr?.recordDays ?: 0} 天记录，共 ${wr?.totalRecords ?: 0} 条数据",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 评分详情
        Text(
            text = "评分详情",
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
                ScoreCard(label = "心血管", score = report.cardiovascular, color = StateSuccess, modifier = Modifier.weight(1f))
                ScoreCard(label = "运动量", score = report.activity, color = StateSuccess, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ScoreCard(label = "睡眠", score = report.sleep, color = StateSuccess, modifier = Modifier.weight(1f))
                ScoreCard(label = "生活规律", score = report.regularity, color = StateSuccess, modifier = Modifier.weight(1f))
            }
        }

        // 每日步数
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Column {
                Text(
                    text = "每日步数",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(16.dp))
                if (report.stepSeries.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        report.stepSeries.forEach { item ->
                            BarChartItem(
                                label = item.first,
                                fraction = item.second,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Text(
                        text = "暂无步数数据",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 每日睡眠
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column {
                Text(
                    text = "每日睡眠",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(16.dp))
                if (report.sleepSeries.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        report.sleepSeries.forEach { item ->
                            BarChartItem(
                                label = item.first,
                                fraction = item.second,
                                color = StateInfo,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Text(
                        text = "暂无睡眠数据",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 主要发现
        Text(
            text = "主要发现",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (report.findings.isEmpty()) {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        CircularIconBox(
                            icon = Icons.Filled.MonitorHeart,
                            tint = StateInfo,
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                        Text(
                            text = "暂无健康数据，请先在「健康数据」页同步设备数据后生成报告",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                report.findings.forEach { f ->
                    FindingCard(icon = f.icon, tint = f.color, title = f.title, desc = f.desc)
                }
            }
        }

        // 操作按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 分享给家人 — 描边按钮
            Surface(
                onClick = { showShareDialog = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "分享给家人",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            // 下载报告 — 实心按钮
            Surface(
                onClick = { showDownloadDialog = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "下载报告",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }
        }
    }

    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text("分享报告") },
            text = { Text("请选择分享方式") },
            confirmButton = {
                TextButton(onClick = {
                    showShareDialog = false
                    if (familyMembers.isNotEmpty()) {
                        showSharePicker = true
                    } else {
                        shareReport()
                    }
                }) {
                    Text("发送给家人")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showShareDialog = false
                        shareReport()
                    }) {
                        Text("其他方式")
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { showShareDialog = false }) {
                        Text("取消")
                    }
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showSharePicker) {
        AlertDialog(
            onDismissRequest = { showSharePicker = false },
            title = { Text("选择家人") },
            text = {
                Column {
                    if (familyMembers.isEmpty()) {
                        Text("暂未添加家人")
                    } else {
                        familyMembers.forEach { member ->
                            Surface(
                                onClick = {
                                    showSharePicker = false
                                    sendToFamily(member.childUserId, member.relationName)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    text = member.relationName,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSharePicker = false }) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    if (showDownloadDialog) {
        AlertDialog(
            onDismissRequest = { showDownloadDialog = false },
            title = { Text("下载报告") },
            text = { Text("健康报告将保存到本地，确认下载吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showDownloadDialog = false
                    downloadReport()
                }) {
                    Text("下载")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDownloadDialog = false }) {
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
}

// ---------------- 报告计算 ----------------

private data class Finding(
    val icon: ImageVector,
    val color: Color,
    val title: String,
    val desc: String,
)

private data class HealthReport(
    val period: String,
    val overall: Int?,
    val overallLabel: String,
    val cardiovascular: Int?,
    val activity: Int?,
    val sleep: Int?,
    val regularity: Int?,
    val avgHeartRate: Int?,
    val avgSteps: Int?,
    val avgSleep: String?,
    val stepSeries: List<Pair<String, Float>>,
    val sleepSeries: List<Pair<String, Float>>,
    val findings: List<Finding>,
)

private fun computeHealthReport(
    history: List<HealthData>,
    latest: HealthData?,
): HealthReport {
    val recent = history.takeLast(7)
    val valid = recent.isNotEmpty()

    val avgHr = if (valid) recent.mapNotNull { it.heartRate }.average().takeIf { !it.isNaN() } else null
    val avgSteps = if (valid) recent.mapNotNull { it.steps }.average().takeIf { !it.isNaN() } else null
    val avgSleep = if (valid) recent.mapNotNull { it.sleepHours }.average().takeIf { !it.isNaN() } else null

    val cardiovascular = avgHr?.let { hr ->
        when {
            hr in 60.0..100.0 -> 95
            hr in 100.0..110.0 -> 82
            hr < 60.0 -> 80
            else -> 70
        }
    }
    val activity = avgSteps?.let { s ->
        when {
            s < 3000 -> 60
            s < 6000 -> 75
            s < 8000 -> 85
            else -> 92
        }.toInt()
    }
    val sleep = avgSleep?.let { sl ->
        when {
            sl in 7.0..9.0 -> 92
            sl in 6.0..10.0 -> 80
            else -> 65
        }.toInt()
    }
    val regularity = if (valid) {
        val complete = recent.count { it.heartRate != null && it.steps != null && it.sleepHours != null }
        (complete * 100 / recent.size).coerceIn(0, 100)
    } else null

    val scores = listOfNotNull(cardiovascular, activity, sleep, regularity)
    val overall = if (scores.isNotEmpty()) scores.average().toInt() else null
    val overallLabel = when {
        overall == null -> "暂无数据"
        overall >= 90 -> "健康良好"
        overall >= 75 -> "基本健康"
        overall >= 60 -> "需要关注"
        else -> "风险偏高"
    }

    val stepSeries = recent.map {
        dayLabel(it.recordedAt) to ((it.steps ?: 0).coerceAtMost(12000) / 12000f)
    }
    val sleepSeries = recent.map {
        dayLabel(it.recordedAt) to ((it.sleepHours ?: 0.0).toFloat().coerceAtMost(12f) / 12f)
    }

    val period = if (valid) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        try {
            "${recent.first().recordedAt.take(10)} - ${recent.last().recordedAt.take(10)}"
        } catch (e: Exception) {
            "近7天"
        }
    } else "近7天"

    val findings = buildList {
        if (!valid) {
            add(Finding(Icons.Filled.MonitorHeart, StateInfo, "暂无健康数据", "请先在「健康数据」页同步设备数据"))
        } else {
            avgSteps?.toInt()?.let { s ->
                val trend = if (s >= 6000) StateSuccess else StateWarning
                val icon = if (s >= 6000) Icons.AutoMirrored.Filled.TrendingUp else Icons.Filled.Warning
                val title = if (s >= 6000) "运动量达标" else "运动量偏低"
                val desc = "近7天日均步数 $s 步" + if (s < 6000) "，建议适当增加活动" else "，保持得不错"
                add(Finding(icon, trend, title, desc))
            }
            avgSleep?.let { sl ->
                if (sl < 6.5) {
                    add(Finding(Icons.Filled.Warning, StateWarning, "睡眠不足", "平均睡眠 ${"%.1f".format(sl)} 小时，建议早睡早起"))
                } else {
                    add(Finding(Icons.Filled.CheckCircle, StateSuccess, "睡眠良好", "平均睡眠 ${"%.1f".format(sl)} 小时，节律正常"))
                }
            }
            avgHr?.let { hr ->
                val finding = if (hr in 60.0..100.0) {
                    Finding(Icons.Filled.CheckCircle, StateSuccess, "心血管指标优秀", "平均心率 ${hr.toInt()} bpm，处于健康范围")
                } else {
                    Finding(Icons.Filled.Warning, StateWarning, "心率需关注", "平均心率 ${hr.toInt()} bpm，建议留意")
                }
                add(finding)
            }
        }
    }

    return HealthReport(
        period = period,
        overall = overall,
        overallLabel = overallLabel,
        cardiovascular = cardiovascular,
        activity = activity,
        sleep = sleep,
        regularity = regularity,
        avgHeartRate = avgHr?.toInt(),
        avgSteps = avgSteps?.toInt(),
        avgSleep = avgSleep?.let { "%.1f".format(it) },
        stepSeries = stepSeries,
        sleepSeries = sleepSeries,
        findings = findings,
    )
}

private fun dayLabel(recordedAt: String): String {
    return try {
        val datePart = recordedAt.take(10)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val d = fmt.parse(datePart) ?: return "·"
        val cal = Calendar.getInstance()
        cal.time = d
        val names = arrayOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")
        names[cal.get(Calendar.DAY_OF_WEEK) - 1]
    } catch (e: Exception) {
        "·"
    }
}

@Composable
private fun ScoreCard(
    label: String,
    score: Int?,
    color: Color,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = score?.toString() ?: "--",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (score != null) color else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            ProgressBar(
                fraction = (score ?: 0) / 100f,
                color = if (score != null) color else MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun FindingCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    desc: String,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            CircularIconBox(
                icon = icon,
                tint = tint,
                size = 40.dp,
                iconSize = 20.dp,
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WeeklyMetric(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
