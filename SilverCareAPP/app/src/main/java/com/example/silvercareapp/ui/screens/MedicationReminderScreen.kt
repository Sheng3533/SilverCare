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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.TtsState
import com.example.silvercareapp.ui.components.rememberTts
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.ProgressBar
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.MedicationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MedicationReminderScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    medicationViewModel: MedicationViewModel = viewModel(),
    authViewModel: AuthViewModel,
    elderId: Long? = null,
    onAddMedication: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val user by authViewModel.user.collectAsStateWithLifecycle()
    val apiMedications by medicationViewModel.medications.collectAsStateWithLifecycle()
    // 今日服药打卡记录（真实落库，子女端可见）
    val todayLogs by medicationViewModel.todayLogs.collectAsStateWithLifecycle()

    // 系统 TTS（本地语音播报，免费）
    val tts = rememberTts()
    // 用药确认对话框所针对的用药项
    var confirmMed by remember { mutableStateOf<MedItem?>(null) }

    // 加载用药数据 + 今日打卡 + 依从率（子女端传入 elderId 查看老人用药）
    val userId = elderId ?: user?.userId
    LaunchedEffect(userId) {
        userId?.let { uid ->
            medicationViewModel.loadMedications(uid)
            medicationViewModel.loadTodayLogs(uid)
            medicationViewModel.loadAdherence(uid)
        }
    }

    // 将API数据转换为显示数据
    val medications = apiMedications.map { med ->
        MedItem(
            id = med.id?.toString() ?: "",
            name = med.name,
            time = med.reminderTime ?: "08:00",
            dose = med.dose ?: "1片"
        )
    }

    // 真实用药提醒（不再注入示例数据）
    val displayMedications = medications

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(title = "用药提醒", onBack = onBack)

        // 今日用药计划
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentPadding = PaddingValues(20.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "今日用药计划",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = SimpleDateFormat("M月d日 EEEE", Locale.CHINA).format(Date()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (displayMedications.isEmpty()) {
                        Text(
                            text = "暂无用药提醒，点击下方按钮添加",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                        )
                    } else {
                        displayMedications.forEach { med ->
                            val medId = med.id.toLongOrNull()
                            val isTaken = todayLogs.any { it.medicationId == medId && it.status == "TAKEN" }
                            MedicationRow(
                                name = med.name,
                                time = med.time,
                                dose = med.dose,
                                isTaken = isTaken,
                                onClick = { confirmMed = med },
                                onSpeak = {
                                    // 语音播报单条用药
                                    tts.speak("请服用${med.name}，每次${med.dose}，时间${med.time}。")
                                },
                            )
                        }
                    }
                }
            }
        }

        // 语音播报今日用药（系统 TTS，本地免费）
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp)
                .clickable(enabled = tts.isReady) {
                    tts.speak(buildBroadcastText(displayMedications))
                },
            shape = RoundedCornerShape(50),
            color = if (tts.isReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Row(
                modifier = Modifier.padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "🔊 语音播报今日用药",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (tts.isReady) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 添加用药按钮
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .clickable { onAddMedication() },
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        ) {
            Row(
                modifier = Modifier.padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "添加用药",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // 今日服药完成率（基于真实已服状态计算）
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            contentPadding = PaddingValues(20.dp),
        ) {
            val totalCount = displayMedications.size
            val takenCount = displayMedications.count { med ->
                todayLogs.any { it.medicationId == med.id.toLongOrNull() && it.status == "TAKEN" }
            }
            val rate = if (totalCount > 0) takenCount * 100 / totalCount else 0
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "今日服药完成率",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "$rate%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(12.dp))
                ProgressBar(fraction = rate / 100f, height = 12.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "今日共 $totalCount 次用药提醒，已服用 $takenCount 次",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 服药语音播报 + 确认：点击某条用药后弹出，自动语音播报并等待确认
        confirmMed?.let { med ->
            MedicationConfirmDialog(
                med = med,
                tts = tts,
                onConfirm = {
                    med.id.toLongOrNull()?.let { medId ->
                        medicationViewModel.logDose(
                            userId = userId,
                            medicationId = medId,
                            status = "TAKEN"
                        )
                    }
                    confirmMed = null
                },
                onDismiss = { confirmMed = null },
            )
        }
    }
}

/**
 * 用药确认对话框：打开时用系统 TTS 语音播报用药信息，并提供「已服用 / 稍后提醒」确认。
 */
@Composable
private fun MedicationConfirmDialog(
    med: MedItem,
    tts: TtsState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    // 每次打开针对新的用药项时自动播报一次
    LaunchedEffect(med.id) {
        tts.speak("请服用${med.name}，每次${med.dose}，时间${med.time}。是否已服用？")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "用药确认",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "药物：${med.name}", style = MaterialTheme.typography.bodyLarge)
                Text(text = "剂量：${med.dose}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "时间：${med.time}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "是否已服用该药物？",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                tts.speak("已记录服用${med.name}。")
                onConfirm()
            }) {
                Text(text = "已服用", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "稍后提醒")
            }
        },
    )
}

/** 组装「今日用药」整段播报文本 */
private fun buildBroadcastText(meds: List<MedItem>): String {
    if (meds.isEmpty()) return "您今天没有需要服用的药物。"
    val sb = StringBuilder("今天共有${meds.size}项用药提醒。")
    meds.forEachIndexed { index, med ->
        sb.append("第${index + 1}项，${med.name}，每次${med.dose}，时间${med.time}。")
    }
    sb.append("请按时服用。")
    return sb.toString()
}

@Composable
private fun MedicationRow(
    name: String,
    time: String,
    dose: String,
    isTaken: Boolean,
    onClick: () -> Unit,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val success = StateSuccess
    val containerColor = if (isTaken) success.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
    val borderColor = if (isTaken) success.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outline
    val iconBg = if (isTaken) success.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
    val rowAlpha = if (isTaken) 1f else 0.6f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isTaken) Icons.Filled.Check else Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = if (isTaken) success else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (isTaken) "已服用" else "未服用",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isTaken) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isTaken) success else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = time,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = dose,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            // 单条用药语音播报按钮（点击朗读该条用药）
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg)
                    .clickable(onClick = onSpeak),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "🔊", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private data class MedItem(
    val id: String,
    val name: String,
    val time: String,
    val dose: String,
)
