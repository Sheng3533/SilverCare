package com.example.silvercareapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.silvercareapp.R
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryLight
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.DeviceViewModel
import kotlinx.coroutines.delay

@Composable
fun DevicePairScreen(
    onBack: () -> Unit,
    onPairSuccess: () -> Unit = {},
    deviceViewModel: DeviceViewModel,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    var currentStep by rememberSaveable { mutableStateOf(1) }
    val totalSteps = 3

    var selectedDevice by rememberSaveable { mutableStateOf("") }
    var selectedWifi by rememberSaveable { mutableStateOf("我的家WiFi") }
    var wifiPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    fun goToStep(step: Int) {
        if (step < 1 || step > totalSteps) return
        currentStep = step
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.8f),
                shadowElevation = 0.dp,
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = {
                            if (currentStep > 1) {
                                goToStep(currentStep - 1)
                            } else {
                                onBack()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.ArrowBack,
                                contentDescription = "返回",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "设备配对",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.weight(1f))
                        Spacer(Modifier.width(48.dp))
                    }

                    PairStepIndicator(currentStep = currentStep, totalSteps = totalSteps)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 40.dp),
            ) {
                AnimatedVisibility(
                    visible = currentStep == 1,
                    enter = fadeIn(animationSpec = tween(300)) +
                        slideInVertically(
                            initialOffsetY = { 12 },
                            animationSpec = tween(300),
                        ),
                ) {
                    Step1SelectDevice(
                        selectedDevice = selectedDevice,
                        onDeviceSelect = { selectedDevice = it },
                        onNext = {
                            if (selectedDevice.isNotEmpty()) {
                                goToStep(2)
                            }
                        },
                    )
                }

                AnimatedVisibility(
                    visible = currentStep == 2,
                    enter = fadeIn(animationSpec = tween(300)) +
                        slideInVertically(
                            initialOffsetY = { 12 },
                            animationSpec = tween(300),
                        ),
                ) {
                    Step2ConnectNetwork(
                        selectedWifi = selectedWifi,
                        onWifiSelect = { selectedWifi = it },
                        wifiPassword = wifiPassword,
                        onPasswordChange = { wifiPassword = it },
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        onConnect = { goToStep(3) },
                    )
                }

                AnimatedVisibility(
                    visible = currentStep == 3,
                    enter = fadeIn(animationSpec = tween(300)) +
                        slideInVertically(
                            initialOffsetY = { 12 },
                            animationSpec = tween(300),
                        ),
                ) {
                    Step3PairSuccess(
                        selectedDevice = selectedDevice,
                        deviceViewModel = deviceViewModel,
                        authViewModel = authViewModel,
                        onComplete = onPairSuccess,
                    )
                }
            }
        }
    }
}

@Composable
fun PairStepIndicator(currentStep: Int, totalSteps: Int) {
    val stepLabels = listOf("选择设备", "连接网络", "配对成功")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Top,
    ) {
        for (i in 1..totalSteps) {
            PairStepIndicatorItem(
                step = i,
                label = stepLabels[i - 1],
                isActive = i <= currentStep,
                isCompleted = i < currentStep,
            )
            if (i < totalSteps) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .weight(1f)
                        .height(2.dp)
                        .background(
                            if (i < currentStep) Primary else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
                Spacer(Modifier.width(6.dp))
            }
        }
    }
}

@Composable
fun PairStepIndicatorItem(step: Int, label: String, isActive: Boolean, isCompleted: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    color = if (isActive) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            } else {
                Text(
                    text = step.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isActive) Primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 6.dp),
            fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal,
        )
    }
}

@Composable
fun Step1SelectDevice(
    selectedDevice: String,
    onDeviceSelect: (String) -> Unit,
    onNext: () -> Unit,
) {
    val devices = listOf(
        Triple("健康手环 Pro", "智能健康监测手环", Icons.Default.Watch),
        Triple("智能血压计", "高精度血压测量仪", Icons.Default.MonitorHeart),
    )

    Column {
        Image(
            painter = painterResource(R.drawable.img_device),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop,
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "选择您的设备",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "请确保设备已开机并处于配对模式",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 32.dp),
        ) {
            devices.forEach { (name, desc, icon) ->
                DeviceCard(
                    name = name,
                    description = desc,
                    icon = icon,
                    isSelected = selectedDevice == name,
                    onClick = { onDeviceSelect(name) },
                )
            }
        }

        Button(
            onClick = onNext,
            enabled = selectedDevice.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = Color.White,
                disabledContainerColor = Primary.copy(alpha = 0.5f),
                disabledContentColor = Color.White.copy(alpha = 0.7f),
            ),
        ) {
            Text(
                text = "下一步",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }
    }
}

@Composable
fun DeviceCard(
    name: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isSelected) PrimaryLight else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = PrimaryLight,
                        shape = RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(24.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            color = Color(0xFF22C55E),
                            shape = CircleShape,
                        ),
                )
                Text(
                    text = "可配对",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                )
                if (isSelected) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun Step2ConnectNetwork(
    selectedWifi: String,
    onWifiSelect: (String) -> Unit,
    wifiPassword: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    onConnect: () -> Unit,
) {
    val wifiNetworks = listOf(
        Triple("我的家WiFi", 3, true),
        Triple("邻居WiFi", 2, false),
        Triple("ChinaNet-5G", 1, false),
    )

    Column {
        Text(
            text = "连接家庭网络",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "选择您家的WiFi网络进行连接",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 20.dp),
        ) {
            wifiNetworks.forEach { (name, signalStrength, isStrong) ->
                WifiItem(
                    name = name,
                    signalStrength = signalStrength,
                    isSelected = selectedWifi == name,
                    onClick = { onWifiSelect(name) },
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 32.dp),
        ) {
            Text(
                text = "WiFi 密码",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Box {
                OutlinedTextField(
                    value = wifiPassword,
                    onValueChange = onPasswordChange,
                    placeholder = {
                        Text(
                            text = "请输入WiFi密码",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = onTogglePasswordVisible) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedIndicatorColor = Primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                        cursorColor = Primary,
                    ),
                )
            }
        }

        Button(
            onClick = onConnect,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = Color.White,
            ),
        ) {
            Text(
                text = "连接并配对",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }
    }
}

@Composable
fun WifiItem(
    name: String,
    signalStrength: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isSelected) PrimaryLight else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = null,
                tint = if (isSelected) Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )

            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.height(16.dp),
            ) {
                repeat(3) { index ->
                    val barHeight = when (index) {
                        0 -> 6.dp
                        1 -> 10.dp
                        else -> 14.dp
                    }
                    val isActive = index < signalStrength
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(barHeight)
                            .background(
                                color = if (isActive && isSelected) Primary
                                else if (isActive) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(1.dp),
                            ),
                    )
                }
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun Step3PairSuccess(
    selectedDevice: String,
    deviceViewModel: DeviceViewModel,
    authViewModel: AuthViewModel,
    onComplete: () -> Unit,
) {
    var showContent by remember { mutableStateOf(false) }
    // 标记是否已发起绑定请求，避免重复调用
    var bindTriggered by remember { mutableStateOf(false) }

    val bindSuccess by deviceViewModel.bindSuccess.collectAsStateWithLifecycle()
    val error by deviceViewModel.error.collectAsStateWithLifecycle()
    val isLoading by deviceViewModel.isLoading.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        delay(200)
        showContent = true
    }

    // 进入配对成功页后调用真实绑定接口
    LaunchedEffect(Unit) {
        if (!bindTriggered) {
            bindTriggered = true
            val elderUserId = authViewModel.user.value?.userId ?: return@LaunchedEffect
            val deviceType = if (selectedDevice.contains("血压")) "血压计" else "手环"
            val deviceSn = "SN-${System.currentTimeMillis()}"
            deviceViewModel.bindDevice(
                elderUserId = elderUserId,
                deviceName = selectedDevice.takeIf { it.isNotBlank() } ?: "银龄手环",
                deviceSn = deviceSn,
                deviceType = deviceType,
                batteryLevel = 100,
                isOnline = true,
                firmwareVersion = null,
            )
        }
    }

    // 绑定失败提示
    if (error != null) {
        LaunchedEffect(error) {
            deviceViewModel.clearError()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))

        Image(
            painter = painterResource(R.drawable.img_logo),
            contentDescription = null,
            modifier = Modifier
                .size(192.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
        )

        Spacer(Modifier.height(32.dp))

        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn(animationSpec = tween(500)) +
                slideInVertically(
                    initialOffsetY = { 20 },
                    animationSpec = tween(500),
                ),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            color = StateSuccess.copy(alpha = 0.12f),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = StateSuccess,
                        modifier = Modifier.size(48.dp),
                    )
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = if (bindSuccess) "配对成功！" else "正在绑定设备...",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = if (bindSuccess) {
                        "您的设备已成功连接，可以开始使用了"
                    } else if (error != null) {
                        "绑定失败：$error"
                    } else {
                        "正在与服务器同步设备信息，请稍候"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (error != null) StateError else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(40.dp))

                Button(
                    onClick = onComplete,
                    enabled = bindSuccess,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White,
                        disabledContainerColor = Primary.copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f),
                    ),
                ) {
                    Text(
                        text = "返回首页",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                }
            }
        }
    }
}
