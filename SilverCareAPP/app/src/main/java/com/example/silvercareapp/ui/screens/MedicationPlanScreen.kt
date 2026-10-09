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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Warning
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.silvercareapp.data.model.MedicationRequest
import com.example.silvercareapp.reminder.ReminderScheduler
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.AppSwitch
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.ProgressBar
import com.example.silvercareapp.ui.components.StatusDot
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.MedicationViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MedicationPlanScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    medicationViewModel: MedicationViewModel = viewModel(),
    authViewModel: AuthViewModel,
    elderId: Long? = null,
    onAddMedication: () -> Unit = {},
    onEditMedication: (Long) -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val user by authViewModel.user.collectAsState()
    val addSuccess by medicationViewModel.addSuccess.collectAsState()
    val apiError by medicationViewModel.error.collectAsState()
    val apiMedications by medicationViewModel.medications.collectAsState()
    val adherence by medicationViewModel.adherence.collectAsState()

    // 加载用药数据 + 依从率统计（子女端传入 elderId 查看老人用药）
    val userId = elderId ?: user?.userId
    LaunchedEffect(userId) {
        userId?.let { uid ->
            medicationViewModel.loadMedications(uid)
            medicationViewModel.loadAdherence(uid)
        }
    }

    // 用药列表加载完成后，登记每日用药提醒闹钟（按后端启用状态与提醒时间）
    val context = LocalContext.current
    LaunchedEffect(apiMedications) {
        if (apiMedications.isNotEmpty()) {
            ReminderScheduler.rescheduleAll(context, apiMedications)
        }
    }

    // 近 7 天服药情况由后端依从率统计驱动，无记录时为空（不再写死周一~周日）
    val days = remember(adherence) {
        val dateParser = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val weekdayFormat = SimpleDateFormat("E", Locale.CHINA)
        adherence?.daily?.map { item ->
            val label = item.date?.let { raw ->
                try {
                    val parsed = dateParser.parse(raw.take(10))
                    if (parsed != null) weekdayFormat.format(parsed) else "—"
                } catch (e: Exception) {
                    "—"
                }
            } ?: "—"
            val state = when {
                (item.taken ?: 0) > 0 -> DayState.COMPLETED
                (item.missed ?: 0) > 0 -> DayState.MISSED
                else -> DayState.NONE
            }
            DayStatus(label, state)
        } ?: emptyList()
    }
    val adherenceRateText = adherence?.adherenceRate?.let { "${it.toInt()}%" } ?: "—"
    
    // 将API数据转换为用药计划数据
    val plans = apiMedications.mapIndexed { index, med ->
        val accent = when (index % 3) {
            0 -> PlanAccent.Primary
            1 -> PlanAccent.Info
            else -> PlanAccent.Muted
        }
        PlanItem(
            id = med.id?.toString() ?: "plan${index + 1}",
            name = med.name,
            frequency = med.frequency ?: "每日1次",
            indication = med.indication ?: "",
            remainingDays = "${med.remainingDays ?: 30}天",
            remainingDoses = med.remainingDoses,
            lowStockThreshold = med.lowStockThreshold,
            lastModifiedByName = med.lastModifiedByName,
            updatedAt = med.updatedAt,
            accent = accent
        )
    }
    
    // 真实用药计划（不再注入示例数据）
    val displayPlans = plans
    // 提醒开关状态
    var switchStates by remember {
        mutableStateOf(mapOf("plan1" to true, "plan2" to true, "plan3" to false))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp),
    ) {
        BackTopBar(title = "用药计划", onBack = onBack)

        // 本周服药情况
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
                        text = "近 7 天服药情况",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = adherenceRateText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(16.dp))
                if (days.isEmpty()) {
                    Text(
                        text = "暂无服药打卡记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        days.forEach { day ->
                            DayCircle(
                                label = day.label,
                                state = day.state,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                val takenTotal = adherence?.takenDoses ?: 0
                val missedTotal = adherence?.missedDoses ?: 0
                Text(
                    text = "已服 $takenTotal 次，漏服 $missedTotal 次",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
                // 图例
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendItem(color = StateSuccess, label = "已服")
                    Spacer(Modifier.width(16.dp))
                    LegendItem(color = MaterialTheme.colorScheme.surfaceVariant, label = "未到")
                    Spacer(Modifier.width(16.dp))
                    LegendItem(color = StateError, label = "漏服")
                }
            }
        }

        // 药品计划列表
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (displayPlans.isEmpty()) {
                Text(
                    text = "暂无用药计划，点击下方按钮添加",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                )
            } else {
                displayPlans.forEach { plan ->
                    val checked = switchStates[plan.id] ?: false
                    val medicationId = plan.id.toLongOrNull()
                    PlanCard(
                        name = plan.name,
                        frequency = plan.frequency,
                        indication = plan.indication,
                        remainingDays = plan.remainingDays,
                        remainingDoses = plan.remainingDoses,
                        lowStockThreshold = plan.lowStockThreshold,
                        lastModifiedByName = plan.lastModifiedByName,
                        updatedAt = plan.updatedAt,
                        accent = plan.accent,
                        checked = checked,
                        onCheckedChange = { v ->
                            switchStates = switchStates.toMutableMap().apply { put(plan.id, v) }
                        },
                        onClick = {
                            medicationId?.let { onEditMedication(it) }
                        },
                    )
                }
            }
        }

        // 添加用药按钮
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onAddMedication() },
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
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

        // 用药计划概览（基于真实数据）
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
                        text = "用药计划",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${plans.size} 项",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = StateSuccess,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (plans.isEmpty()) "尚未设置任何用药计划" else "共 ${plans.size} 项用药计划，请按时服用",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DayCircle(
    label: String,
    state: DayState,
    modifier: Modifier = Modifier,
) {
    val containerColor = when (state) {
        DayState.COMPLETED -> StateSuccess
        DayState.MISSED -> StateError
        DayState.NONE -> MaterialTheme.colorScheme.surfaceVariant
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                DayState.COMPLETED -> Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                DayState.MISSED -> Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                DayState.NONE -> Text(
                    text = "-",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StatusDot(color = color, size = 12.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PlanCard(
    name: String,
    frequency: String,
    indication: String,
    remainingDays: String,
    remainingDoses: Int?,
    lowStockThreshold: Int?,
    lastModifiedByName: String?,
    updatedAt: String?,
    accent: PlanAccent,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lowStock = remainingDoses != null && lowStockThreshold != null && remainingDoses <= lowStockThreshold
    val remainingText = when {
        remainingDoses != null -> "$remainingDoses 片"
        else -> remainingDays
    }
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PlanIconBox(accent = accent)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = frequency,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AppSwitch(checked = checked, onCheckedChange = onCheckedChange)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "主治: $indication",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (lowStock) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = StateError,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "药量偏低",
                            style = MaterialTheme.typography.labelSmall,
                            color = StateError,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = "剩余: $remainingText",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (lowStock) StateError else MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
            if (lastModifiedByName != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "由 $lastModifiedByName${updatedAt?.let { " 于 " + it.formatPlanTime() } ?: ""} 修改",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PlanIconBox(accent: PlanAccent, modifier: Modifier = Modifier) {
    val (tint, bg) = when (accent) {
        PlanAccent.Primary -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        PlanAccent.Info -> StateInfo to StateInfo.copy(alpha = 0.10f)
        PlanAccent.Muted -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
    }
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Medication,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

private data class DayStatus(
    val label: String,
    val state: DayState,
)

private enum class DayState { COMPLETED, MISSED, NONE }

private data class PlanItem(
    val id: String,
    val name: String,
    val frequency: String,
    val indication: String,
    val remainingDays: String,
    val remainingDoses: Int?,
    val lowStockThreshold: Int?,
    val lastModifiedByName: String?,
    val updatedAt: String?,
    val accent: PlanAccent,
)

private enum class PlanAccent { Primary, Info, Muted }

private fun String.formatPlanTime(): String {
    return try {
        val parts = this.split("T", " ")
        if (parts.size >= 2) {
            "${parts[0]} ${parts[1].substringBefore(".").substringBefore("+")}"
        } else {
            this
        }
    } catch (e: Exception) {
        this
    }
}
