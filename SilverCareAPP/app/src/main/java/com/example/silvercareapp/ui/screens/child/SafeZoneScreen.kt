package com.example.silvercareapp.ui.screens.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.min
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.silvercareapp.data.model.SafeZone
import com.example.silvercareapp.data.model.SafeZoneRequest
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.DeviceViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.SafeZoneViewModel
import kotlin.math.PI
import kotlin.math.cos

@Composable
fun SafeZoneScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
    safeZoneViewModel: SafeZoneViewModel = viewModel(),
    familyViewModel: FamilyViewModel = viewModel(),
    deviceViewModel: DeviceViewModel = viewModel(),
    elderId: Long = 0L,
) {
    val safeZones by safeZoneViewModel.safeZones.collectAsStateWithLifecycle()
    val isLoading by safeZoneViewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by safeZoneViewModel.errorMessage.collectAsStateWithLifecycle()
    val saveSuccess by safeZoneViewModel.saveSuccess.collectAsStateWithLifecycle()
    val deleteSuccess by safeZoneViewModel.deleteSuccess.collectAsStateWithLifecycle()
    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val devices by deviceViewModel.devices.collectAsStateWithLifecycle()

    // 解析目标老人 ID：优先用传入，否则取关联的第一位老人
    val effectiveElderId = remember(elderId, familyMembers) {
        if (elderId > 0L) elderId else familyMembers.firstOrNull()?.elderUserId ?: 0L
    }

    var showEditor by remember { mutableStateOf(false) }
    var editingZone by remember { mutableStateOf<SafeZone?>(null) }

    LaunchedEffect(Unit) {
        familyViewModel.loadFamilyMembers()
    }
    LaunchedEffect(effectiveElderId) {
        if (effectiveElderId > 0L) safeZoneViewModel.loadSafeZones(effectiveElderId)
    }
    LaunchedEffect(effectiveElderId) {
        if (effectiveElderId > 0L) deviceViewModel.loadDevices(effectiveElderId)
    }
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            safeZoneViewModel.resetSaveSuccess()
            showEditor = false
        }
    }
    LaunchedEffect(deleteSuccess) {
        if (deleteSuccess) safeZoneViewModel.resetDeleteSuccess()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
    ) {
        BackTopBar(title = "电子围栏", onBack = onBack)

        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = Primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                    )
                }
                Column {
                    Text(
                        text = "为老人设定安全活动范围",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "设备上报位置超出围栏范围时，将自动向家属推送越界告警",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }

        if (effectiveElderId <= 0L) {
            Text(
                text = "尚未关联老人，请先在「家人」中添加",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
            )
        } else if (safeZones.isEmpty() && !isLoading) {
            Text(
                text = "还没有设置安全区域，点击下方按钮添加",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                safeZones.forEach { zone ->
                    val deviceLoc = devices.firstOrNull()?.let { d ->
                        if (d.latitude != null && d.longitude != null) d.latitude!! to d.longitude!! else null
                    }
                    SafeZoneCard(
                        zone = zone,
                        deviceLocation = deviceLoc,
                        onToggle = { enabled ->
                            safeZoneViewModel.updateSafeZone(
                                id = zone.id,
                                request = SafeZoneRequest(
                                    elderUserId = zone.elderUserId,
                                    name = zone.name,
                                    latitude = zone.latitude,
                                    longitude = zone.longitude,
                                    radiusMeters = zone.radiusMeters,
                                    address = zone.address,
                                    enabled = enabled,
                                ),
                                elderId = effectiveElderId,
                            )
                        },
                        onEdit = {
                            editingZone = zone
                            showEditor = true
                        },
                        onDelete = {
                            safeZoneViewModel.deleteSafeZone(zone.id, effectiveElderId)
                        },
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .clickable { editingZone = null; showEditor = true },
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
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
                    text = "添加安全区域",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        errorMessage?.let {
            Text(
                text = it,
                color = StateError,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }

    if (showEditor && effectiveElderId > 0L) {
        SafeZoneEditorDialog(
            zone = editingZone,
            elderId = effectiveElderId,
            onDismiss = { showEditor = false },
            onSave = { request ->
                if (editingZone != null) {
                    safeZoneViewModel.updateSafeZone(editingZone!!.id, request, effectiveElderId)
                } else {
                    safeZoneViewModel.addSafeZone(request, effectiveElderId)
                }
            },
        )
    }
}

@Composable
private fun SafeZoneCard(
    zone: SafeZone,
    deviceLocation: Pair<Double, Double>? = null,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val enabled = zone.enabled != false
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (enabled) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = zone.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "编辑",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "删除",
                            tint = StateError,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "半径 ${zone.radiusMeters ?: 500} 米" + (zone.address?.let { " · $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (zone.latitude != null && zone.longitude != null) {
                Text(
                    text = "圆心：%.5f, %.5f".format(zone.latitude, zone.longitude),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            ZoneMap(zone = zone, deviceLocation = deviceLocation, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (enabled) "已启用" else "已停用",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) StateSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Switch(checked = enabled, onCheckedChange = onToggle)
            }
        }
    }
}

/**
 * 自绘电子围栏示意图（不引入任何地图 SDK，纯 Canvas 绘制）。
 * - 绿色圆圈：安全区域（圆心 + 半径），半径映射为画布内约 40% 半幅。
 * - 圆点：设备当前 GPS 位置；圈内绿色、圈外红色。
 * - 下方文字显示与圆心的直线距离及是否越界。
 */
@Composable
private fun ZoneMap(
    zone: SafeZone,
    deviceLocation: Pair<Double, Double>?,
    modifier: Modifier = Modifier,
) {
    val radiusMeters = (zone.radiusMeters ?: 500).toDouble().coerceAtLeast(1.0)
    val hasCenter = zone.latitude != null && zone.longitude != null

    val distanceText = if (hasCenter && deviceLocation != null) {
        val d = haversine(zone.latitude!!, zone.longitude!!, deviceLocation.first, deviceLocation.second)
        val outside = d > radiusMeters
        "设备距圆心 %.0f 米 · %s".format(d, if (outside) "已越界" else "安全区域内")
    } else if (!hasCenter) {
        "尚未设定圆心，无法绘制地图"
    } else {
        "设备暂无定位数据"
    }

    val statusColor = when {
        !hasCenter -> MaterialTheme.colorScheme.onSurfaceVariant
        deviceLocation == null -> MaterialTheme.colorScheme.onSurfaceVariant
        haversine(zone.latitude!!, zone.longitude!!, deviceLocation.first, deviceLocation.second) > radiusMeters -> StateError
        else -> StateSuccess
    }

    Column(modifier = modifier) {
        // CompositionLocal 只能在 Composable 上下文中读取，需提到 Canvas 绘制 lambda 之外
        val bgColor = MaterialTheme.colorScheme.surfaceVariant
        val gridColor = MaterialTheme.colorScheme.outline
        val surfaceColor = MaterialTheme.colorScheme.surface
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val minDim = min(w, h)
            val pixelsPerMeter = (minDim * 0.4f) / radiusMeters.toFloat()

            // 背景
            drawRect(
                color = bgColor.copy(alpha = 0.35f),
                size = size,
            )
            // 网格
            val step = w / 8f
            for (i in 1 until 8) {
                drawLine(
                    color = gridColor.copy(alpha = 0.25f),
                    start = Offset(i * step, 0f),
                    end = Offset(i * step, h),
                    strokeWidth = 1f,
                )
            }
            val stepY = h / 8f
            for (i in 1 until 8) {
                drawLine(
                    color = gridColor.copy(alpha = 0.25f),
                    start = Offset(0f, i * stepY),
                    end = Offset(w, i * stepY),
                    strokeWidth = 1f,
                )
            }

            if (hasCenter) {
                val circleR = radiusMeters.toFloat() * pixelsPerMeter
                // 安全区域填充 + 边框
                drawCircle(
                    color = StateSuccess.copy(alpha = 0.12f),
                    radius = circleR,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = StateSuccess,
                    radius = circleR,
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f),
                )
                // 圆心
                drawCircle(
                    color = StateSuccess,
                    radius = 4f,
                    center = Offset(cx, cy),
                )

                if (deviceLocation != null) {
                    val dLat = (deviceLocation.first - zone.latitude!!) * 111320.0
                    val dLng = (deviceLocation.second - zone.longitude!!) * 111320.0 *
                        cos(zone.latitude!! * PI / 180.0)
                    var px = cx + (dLng * pixelsPerMeter).toFloat()
                    var py = cy - (dLat * pixelsPerMeter).toFloat()
                    val margin = 12f
                    px = px.coerceIn(margin, w - margin)
                    py = py.coerceIn(margin, h - margin)
                    val outside = haversine(zone.latitude!!, zone.longitude!!, deviceLocation.first, deviceLocation.second) > radiusMeters
                    val dotColor = if (outside) StateError else StateSuccess
                    // 连线
                    drawLine(
                        color = dotColor.copy(alpha = 0.5f),
                        start = Offset(cx, cy),
                        end = Offset(px, py),
                        strokeWidth = 1.5f,
                    )
                    drawCircle(color = dotColor, radius = 7f, center = Offset(px, py))
                    drawCircle(
                        color = surfaceColor,
                        radius = 3f,
                        center = Offset(px, py),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = distanceText,
            style = MaterialTheme.typography.labelMedium,
            color = statusColor,
        )
    }
}

/** 两点间直线距离（米），标准 haversine 公式 */
private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
        kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
        kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
    return r * 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
}

@Composable
private fun SafeZoneEditorDialog(
    zone: SafeZone?,
    elderId: Long,
    onDismiss: () -> Unit,
    onSave: (SafeZoneRequest) -> Unit,
) {
    var name by remember { mutableStateOf(zone?.name ?: "") }
    var address by remember { mutableStateOf(zone?.address ?: "") }
    var radius by remember { mutableStateOf((zone?.radiusMeters ?: 500).toString()) }
    var latitude by remember { mutableStateOf(zone?.latitude?.toString() ?: "") }
    var longitude by remember { mutableStateOf(zone?.longitude?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text(zone?.let { "编辑安全区域" } ?: "添加安全区域") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("区域名称 *（如：家 / 小区）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("地址备注") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = radius,
                    onValueChange = { radius = it.filter { c -> c.isDigit() } },
                    label = { Text("半径（米，默认 500）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = latitude,
                    onValueChange = { latitude = it },
                    label = { Text("圆心纬度（可选）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = longitude,
                    onValueChange = { longitude = it },
                    label = { Text("圆心经度（可选）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                Text(
                    text = "经纬度留空时，可先保存，后续由设备定位自动绑定圆心。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) return@Button
                    onSave(
                        SafeZoneRequest(
                            elderUserId = elderId,
                            name = name,
                            address = address.ifBlank { null },
                            radiusMeters = radius.toIntOrNull() ?: 500,
                            latitude = latitude.toDoubleOrNull(),
                            longitude = longitude.toDoubleOrNull(),
                            enabled = true,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}
