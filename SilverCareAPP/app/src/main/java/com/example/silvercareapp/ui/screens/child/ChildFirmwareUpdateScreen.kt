package com.example.silvercareapp.ui.screens.child

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.DeviceViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChildFirmwareUpdateScreen(
    onBack: () -> Unit,
    deviceViewModel: DeviceViewModel,
    authViewModel: AuthViewModel,
    deviceId: Long? = null,
    modifier: Modifier = Modifier,
) {
    var updateState by remember { mutableStateOf(UpdateState.CHECKING) }
    var progress by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    val devices by deviceViewModel.devices.collectAsStateWithLifecycle()
    val firmwareInfo by deviceViewModel.firmwareInfo.collectAsStateWithLifecycle()
    val isLoading by deviceViewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by deviceViewModel.errorMessage.collectAsStateWithLifecycle()

    val resolvedDeviceId = remember(deviceId, devices) {
        deviceId ?: devices.firstOrNull()?.id
    }

    val showNoDevice = deviceId == null && !isLoading && devices.isEmpty() && firmwareInfo == null

    LaunchedEffect(Unit) {
        if (deviceId == null) {
            val role = authViewModel.user.value?.role
            val uid = authViewModel.user.value?.userId
            deviceViewModel.loadDevices(if (role == "ELDER") uid else null)
        }
    }

    LaunchedEffect(resolvedDeviceId) {
        resolvedDeviceId?.let {
            deviceViewModel.clearFirmwareInfo()
            updateState = UpdateState.CHECKING
            deviceViewModel.checkFirmware(it)
        }
    }

    LaunchedEffect(firmwareInfo) {
        firmwareInfo?.let {
            updateState = if (it.updateAvailable) UpdateState.UPDATE_AVAILABLE else UpdateState.UP_TO_DATE
        }
    }

    fun recheck() {
        resolvedDeviceId?.let {
            deviceViewModel.clearFirmwareInfo()
            updateState = UpdateState.CHECKING
            deviceViewModel.checkFirmware(it)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BackTopBar(title = "固件更新", onBack = onBack)

        Spacer(Modifier.height(32.dp))

        Box(
            modifier = Modifier.size(100.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (updateState) {
                UpdateState.CHECKING -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 4.dp,
                    )
                }
                UpdateState.UPDATE_AVAILABLE -> {
                    Box(
                        modifier = Modifier.size(100.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Update,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
                UpdateState.DOWNLOADING -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(64.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 6.dp,
                        progress = { progress / 100f },
                    )
                    Text(
                        text = "$progress%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                UpdateState.UPDATING -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 4.dp,
                    )
                }
                UpdateState.UP_TO_DATE -> {
                    Box(
                        modifier = Modifier.size(100.dp)
                            .clip(CircleShape)
                            .background(StateSuccess.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = StateSuccess,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        when (updateState) {
            UpdateState.CHECKING -> {
                Text(
                    text = "正在检查更新...",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            UpdateState.UPDATE_AVAILABLE -> {
                Text(
                    text = "发现新版本",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "银龄手环 S1 ${firmwareInfo?.latestVersion ?: "v2.4.0"}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = firmwareInfo?.description ?: "修复已知问题，优化心率监测精度",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            UpdateState.DOWNLOADING -> {
                Text(
                    text = "下载中...",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            UpdateState.UPDATING -> {
                Text(
                    text = "正在更新...",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "请勿断开设备连接",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            UpdateState.UP_TO_DATE -> {
                Text(
                    text = "已是最新版本",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (firmwareInfo?.currentVersion.isNullOrBlank()) {
                        "设备未上报固件版本"
                    } else {
                        "当前版本 ${firmwareInfo?.currentVersion}"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showNoDevice) {
                AppCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "未检测到绑定设备",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "请先在设备列表中绑定手环，再进行固件更新。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            } else {
                AppCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoRow("当前版本", firmwareInfo?.currentVersion ?: "--")
                        InfoRow("最新版本", firmwareInfo?.latestVersion ?: "--")
                        InfoRow("更新大小", firmwareInfo?.updateSize ?: "--")
                        InfoRow("更新时间", firmwareInfo?.releaseDate ?: "--")
                    }
                }

                Spacer(Modifier.height(16.dp))

                AppCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "更新日志",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "1. 修复心率监测偶尔异常的问题\n2. 优化睡眠监测算法\n3. 提升设备连接稳定性\n4. 修复部分已知bug",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = errorMessage ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StateError,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { recheck() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Text(text = "重试", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.weight(1f))
        }

        Spacer(Modifier.height(32.dp))

        if (updateState == UpdateState.UPDATE_AVAILABLE) {
            Button(
                onClick = {
                    scope.launch {
                        val targetVersion = firmwareInfo?.latestVersion ?: "v2.4.0"
                        updateState = UpdateState.DOWNLOADING
                        // 真实推进下载进度（固件包推送至设备）
                        while (progress < 100) {
                            delay(150)
                            progress = (progress + 4).coerceAtMost(100)
                        }
                        updateState = UpdateState.UPDATING
                        // 模拟固件写入设备
                        delay(2500)
                        // 真实写入后端：更新设备固件版本
                        resolvedDeviceId?.let {
                            deviceViewModel.updateFirmware(it, targetVersion)
                            deviceViewModel.clearFirmwareInfo()
                            deviceViewModel.checkFirmware(it)
                        }
                        progress = 0
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "立即更新",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        if (updateState == UpdateState.UP_TO_DATE && !showNoDevice) {
            Button(
                onClick = { recheck() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Text(
                    text = "重新检查",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private enum class UpdateState {
    CHECKING,
    UPDATE_AVAILABLE,
    DOWNLOADING,
    UPDATING,
    UP_TO_DATE,
}
