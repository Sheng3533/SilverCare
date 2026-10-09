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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.data.model.MedicalRecord
import com.example.silvercareapp.data.model.MedicalRecordRequest
import com.example.silvercareapp.ui.components.CenterTitleTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryDark
import com.example.silvercareapp.ui.theme.PrimaryLight
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.MedicalRecordViewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val MILLIS_PER_DAY = 86_400_000L
private val NeutralGray = Color(0xFF9AA0A6)

/** 就诊日期 / 复诊日期 两个输入位（用于日期选择器定位） */
private enum class DateFieldTarget { VISIT, NEXT_VISIT }

/** 解析 "yyyy-MM-dd" 为 UTC 当日 0 点的毫秒（DatePicker 使用 UTC 语义） */
private fun dateToUtcMillis(raw: String): Long? =
    runCatching { LocalDate.parse(raw.trim()).toEpochDay() * MILLIS_PER_DAY }.getOrNull()

/** UTC 毫秒 → "yyyy-MM-dd" */
private fun utcMillisToDate(millis: Long): String = LocalDate.ofEpochDay(millis / MILLIS_PER_DAY).toString()

/** 距离复诊还有多少天；无法解析返回 null */
private fun daysUntil(raw: String?): Long? {
    if (raw.isNullOrBlank()) return null
    return runCatching { ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(raw.trim())) }.getOrNull()
}

/** 复诊徽标的文案 + 颜色：临期(≤7天)用红、远期用橙、已过用灰 */
private fun nextVisitBadge(dateStr: String): Pair<String, Color> {
    val days = daysUntil(dateStr)
    return when {
        days == null -> "复诊 $dateStr" to StateWarning
        days > 7 -> "复诊 $dateStr · 还有 $days 天" to StateWarning
        days > 0 -> "复诊 $dateStr · 还有 $days 天" to StateError
        days == 0L -> "今天复诊" to StateError
        else -> "复诊 $dateStr · 已过期" to NeutralGray
    }
}

@Composable
fun MedicalRecordsScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel,
    viewModel: MedicalRecordViewModel,
    targetElderId: Long? = null,
    modifier: Modifier = Modifier,
) {
    val user by authViewModel.user.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val saveSuccess by viewModel.saveSuccess.collectAsStateWithLifecycle()

    val elderId = targetElderId ?: user?.userId ?: 0L

    var showAddDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<MedicalRecord?>(null) }
    var pendingDelete by remember { mutableStateOf<MedicalRecord?>(null) }
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(elderId) {
        viewModel.loadRecords(elderId)
    }
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            viewModel.resetSaveSuccess()
            showAddDialog = false
            editingRecord = null
        }
    }
    LaunchedEffect(errorMessage) {
        showError = errorMessage != null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        CenterTitleTopBar(
            title = "就医复诊记录",
            rightAction = {
                IconButton(onClick = { editingRecord = null; showAddDialog = true }) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "新增",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            },
        )

        if (showError && errorMessage != null) {
            Surface(
                color = StateError.copy(alpha = 0.08f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Text(
                    text = errorMessage ?: "",
                    color = StateError,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }

        if (isLoading && records.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Primary.copy(alpha = 0.1f),
                        modifier = Modifier.size(36.dp),
                    ) {}
                    Spacer(Modifier.height(12.dp))
                    Text(text = "加载中...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(120.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryLight.copy(alpha = 0.5f),
                            modifier = Modifier.size(120.dp),
                        ) {}
                        Surface(
                            shape = CircleShape,
                            color = Primary.copy(alpha = 0.15f),
                            modifier = Modifier.size(90.dp),
                        ) {}
                        CircularIconBox(
                            icon = Icons.Filled.LocalHospital,
                            tint = Primary,
                            size = 64.dp,
                            iconSize = 32.dp,
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "还没有就医记录",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "记录每次就诊和复诊信息\n方便追踪健康状况",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                        )
                    }

                    Button(
                        onClick = { editingRecord = null; showAddDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = Color.White,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "添加就诊记录",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        EmptyHintChip(icon = Icons.Filled.LocalHospital, label = "医院科室")
                        EmptyHintChip(icon = Icons.Filled.Medication, label = "诊断用药")
                        EmptyHintChip(icon = Icons.Filled.Event, label = "复诊提醒")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { SummaryCard(recordCount = records.size, records = records) }
                items(records, key = { it.id }) { record ->
                    RecordItem(
                        record = record,
                        onClick = { editingRecord = record; showAddDialog = true },
                        onDelete = { pendingDelete = record },
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        RecordEditDialog(
            elderId = elderId,
            initial = editingRecord,
            onDismiss = { showAddDialog = false },
            onSave = { request -> viewModel.createRecord(request) },
            onUpdate = { id, request -> viewModel.updateRecord(id, request) },
        )
    }

    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            title = null,
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularIconBox(icon = Icons.Filled.Delete, tint = StateError, size = 54.dp, iconSize = 26.dp)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "删除这条记录？",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "「${pendingDelete?.hospital ?: ""}」的就诊记录将被永久删除，无法恢复。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rec = pendingDelete ?: return@Button
                        viewModel.deleteRecord(rec.id, elderId)
                        pendingDelete = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StateError),
                ) {
                    Icon(Icons.Filled.Delete, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("确认删除", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingDelete = null },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }
}

// ==================== 辅助组件 ====================

@Composable
private fun EmptyHintChip(icon: ImageVector, label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SummaryCard(recordCount: Int, records: List<MedicalRecord>) {
    // 最近一次即将到来的复诊（未过期、日期最近）
    val upcoming = records
        .mapNotNull { r -> r.nextVisitDate?.takeIf { it.isNotBlank() }?.let { date -> date to daysUntil(date) } }
        .filter { it.second != null && it.second!! >= 0 }
        .minByOrNull { it.second!! }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Primary.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularIconBox(icon = Icons.Filled.LocalHospital, tint = Primary, size = 44.dp, iconSize = 22.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("共 $recordCount 条记录", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = PrimaryDark)
                    Text("点击卡片可编辑，右上角 + 新增", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (upcoming != null) {
                Spacer(Modifier.height(12.dp))
                val date = upcoming.first
                val days = upcoming.second
                val urgent = days != null && days <= 7
                val tint = if (urgent) StateError else StateWarning
                Surface(
                    color = tint.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Event, null, tint = tint, modifier = Modifier.size(15.dp))
                        Text(
                            text = if (days == 0L) "今天有复诊安排（$date）" else "下次复诊 $date · 还有 $days 天",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = tint,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordItem(record: MedicalRecord, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = Primary.copy(alpha = 0.12f), modifier = Modifier.size(10.dp)) {}
                    Text(record.hospital, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                        Text(record.visitDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.Delete, "删除", tint = StateError.copy(alpha = 0.7f), modifier = Modifier.size(17.dp))
                    }
                }
            }
            val sub = listOfNotNull(record.department, record.doctor).joinToString(" \u00B7 ")
            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))

            if (!record.diagnosis.isNullOrBlank()) {
                Surface(color = StateInfo.copy(alpha = 0.07f), shape = RoundedCornerShape(10.dp), modifier = Modifier.padding(top = 10.dp).fillMaxWidth()) {
                    Row(Modifier.padding(12.dp)) {
                        Surface(shape = RoundedCornerShape(3.dp), color = StateInfo.copy(alpha = 0.3f), modifier = Modifier.width(3.dp).align(Alignment.CenterVertically)) {}
                        Spacer(Modifier.width(10.dp))
                        Text("诊断：${record.diagnosis}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, lineHeight = 18.sp)
                    }
                }
            }
            if (!record.note.isNullOrBlank()) Text(record.note!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp), lineHeight = 16.sp)

            if (!record.nextVisitDate.isNullOrBlank()) {
                val (badgeText, badgeColor) = nextVisitBadge(record.nextVisitDate!!)
                Surface(color = badgeColor.copy(alpha = 0.1f), shape = RoundedCornerShape(50.dp), modifier = Modifier.padding(top = 10.dp)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Event, null, tint = badgeColor, modifier = Modifier.size(14.dp))
                        Text(badgeText, style = MaterialTheme.typography.labelSmall, color = badgeColor, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

// ==================== 表单分区标题 / 表单字段（必须在 RecordEditDialog 前定义） ====================

@Composable
private fun FormSectionHeader(icon: ImageVector, label: String, tint: Color) {
    Row(
        modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Surface(shape = CircleShape, color = tint.copy(alpha = 0.12f), modifier = Modifier.size(22.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(12.dp)) }
        }
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    required: Boolean = false,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    isError: Boolean = false,
    leadingIcon: ImageVector? = null,
    onPickDate: (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = buildAnnotatedString {
                    append(label)
                    if (required) {
                        withStyle(SpanStyle(color = StateError, fontWeight = FontWeight.Bold)) { append(" *") }
                    }
                },
                maxLines = 1,
                softWrap = false,
            )
        },
        placeholder = { if (placeholder.isNotBlank()) Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = singleLine,
        isError = isError,
        colors = androidx.compose.material3.TextFieldDefaults.colors(
            focusedIndicatorColor = Primary,
            errorIndicatorColor = StateError,
            cursorColor = Primary,
        ),
        leadingIcon = leadingIcon?.let { { Icon(imageVector = it, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp)) } },
        trailingIcon = onPickDate?.let { cb ->
            {
                IconButton(onClick = cb) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = "选择日期", tint = Primary, modifier = Modifier.size(18.dp))
                }
            }
        },
    )
}

// ==================== 编辑弹窗（精美表单 + 日期选择器） ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordEditDialog(
    elderId: Long,
    initial: MedicalRecord?,
    onDismiss: () -> Unit,
    onSave: (MedicalRecordRequest) -> Unit,
    onUpdate: (Long, MedicalRecordRequest) -> Unit,
) {
    var hospital by remember { mutableStateOf(initial?.hospital ?: "") }
    var department by remember { mutableStateOf(initial?.department ?: "") }
    var doctor by remember { mutableStateOf(initial?.doctor ?: "") }
    var diagnosis by remember { mutableStateOf(initial?.diagnosis ?: "") }
    var visitDate by remember { mutableStateOf(initial?.visitDate ?: LocalDate.now().toString()) }
    var nextVisitDate by remember { mutableStateOf(initial?.nextVisitDate ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var showDateHint by remember { mutableStateOf(false) }
    var pickerTarget by remember { mutableStateOf<DateFieldTarget?>(null) }
    val isEdit = initial != null

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        title = null,
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                // ===== 头部 =====
                Box(Modifier.fillMaxWidth()) {
                    Surface(
                        Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                        color = Primary.copy(alpha = 0.08f),
                    ) {}
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularIconBox(icon = if (isEdit) Icons.Filled.LocalHospital else Icons.Filled.Add, tint = Primary, size = 38.dp, iconSize = 19.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(if (isEdit) "编辑就医记录" else "新增就医记录", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("填写就诊信息，方便追踪健康", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.weight(1f))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(32.dp).clickable(onClick = onDismiss),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Close, contentDescription = "关闭", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // ===== 表单区域 =====
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    FormSectionHeader(Icons.Filled.LocalHospital, "就诊信息", Primary)
                    FormField(hospital, { hospital = it }, "就诊医院", "例如：海口市人民医院", true, leadingIcon = Icons.Filled.LocalHospital)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormField(department, { department = it }, "科室", "如：心血管内科", modifier = Modifier.weight(1f))
                        FormField(doctor, { doctor = it }, "医生", "医生姓名", modifier = Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(4.dp))
                    FormSectionHeader(Icons.Filled.Medication, "诊断与日期", StateInfo)
                    FormField(diagnosis, { diagnosis = it }, "诊断结论", "如：高血压二级", leadingIcon = Icons.Filled.Medication)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormField(visitDate, { visitDate = it; showDateHint = false }, "就诊日期", "", true, Modifier.weight(1f), isError = showDateHint, onPickDate = { pickerTarget = DateFieldTarget.VISIT })
                        FormField(nextVisitDate, { nextVisitDate = it }, "复诊日期", "选填", modifier = Modifier.weight(1f), onPickDate = { pickerTarget = DateFieldTarget.NEXT_VISIT })
                    }
                    if (showDateHint) {
                        Surface(color = StateError.copy(alpha = 0.06f), shape = RoundedCornerShape(8.dp), modifier = Modifier.padding(top = 4.dp).fillMaxWidth()) {
                            Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Surface(shape = CircleShape, color = StateError.copy(alpha = 0.15f), modifier = Modifier.size(18.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Text("!", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("日期格式：yyyy-MM-dd，例如 2026-09-11；也可点右侧日历选择", style = MaterialTheme.typography.labelSmall, color = StateError)
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    FormSectionHeader(Icons.Filled.Medication, "备注信息", MaterialTheme.colorScheme.onSurfaceVariant)
                    FormField(note, { note = it }, "用药 / 医嘱备注", "用药说明、医嘱建议等...", singleLine = false, leadingIcon = Icons.Filled.Medication)
                    Spacer(Modifier.height(8.dp))
                }

                // ===== 底部按钮 =====
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text("取消", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            if (hospital.isBlank()) return@Button
                            if (visitDate.isBlank()) { showDateHint = true; return@Button }
                            val dateRe = Regex("^\\d{4}-\\d{2}-\\d{2}$")
                            if (!visitDate.matches(dateRe) || (nextVisitDate.isNotBlank() && !nextVisitDate.matches(dateRe))) { showDateHint = true; return@Button }
                            val request = MedicalRecordRequest(
                                elderUserId = elderId, hospital = hospital.trim(), department = department.ifBlank { null },
                                doctor = doctor.ifBlank { null }, diagnosis = diagnosis.ifBlank { null },
                                visitDate = visitDate.trim(), nextVisitDate = nextVisitDate.ifBlank { null }, note = note.ifBlank { null },
                            )
                            if (initial == null) onSave(request) else onUpdate(initial.id, request)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        modifier = Modifier.weight(1.5f).height(48.dp),
                    ) {
                        Icon(if (isEdit) Icons.Filled.Edit else Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEdit) "保存修改" else "保存记录", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
        },
    )

    // ===== 日期选择器 =====
    val target = pickerTarget
    if (target != null) {
        val initialMillis = dateToUtcMillis(if (target == DateFieldTarget.VISIT) visitDate else nextVisitDate)
            ?: (LocalDate.now().toEpochDay() * MILLIS_PER_DAY)
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { pickerTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { ms ->
                        val picked = utcMillisToDate(ms)
                        if (target == DateFieldTarget.VISIT) visitDate = picked else nextVisitDate = picked
                        showDateHint = false
                    }
                    pickerTarget = null
                }) { Text("确定", color = Primary, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { pickerTarget = null }) { Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            },
        ) {
            DatePicker(state = pickerState, showModeToggle = false, title = null)
        }
    }
}
