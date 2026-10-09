package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import kotlinx.coroutines.delay
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo

@Composable
fun HealthRecordScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel,
    onEdit: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var showSuccessToast by remember { mutableStateOf(false) }

    val user by authViewModel.user.collectAsStateWithLifecycle()
    val elderProfile by authViewModel.elderProfile.collectAsStateWithLifecycle()
    val updateSuccess by authViewModel.updateSuccess.collectAsStateWithLifecycle()

    LaunchedEffect(user?.userId) {
        user?.userId?.let { authViewModel.loadElderProfile(it) }
    }

    LaunchedEffect(updateSuccess) {
        if (updateSuccess) {
            showSuccessToast = true
            authViewModel.resetUpdateSuccess()
            user?.userId?.let { authViewModel.loadElderProfile(it) }
        }
    }

    val name = user?.name?.takeIf { it.isNotBlank() } ?: "未填写"
    val phone = user?.phone?.takeIf { it.isNotBlank() } ?: "未填写"
    val age = elderProfile?.age?.let { "${it}岁" } ?: "暂无数据"
    val gender = elderProfile?.gender?.takeIf { it.isNotBlank() } ?: "暂无数据"
    val bloodType = elderProfile?.bloodType?.takeIf { it.isNotBlank() } ?: "暂无数据"
    val heightWeight = if (elderProfile?.height != null || elderProfile?.weight != null) {
        val h = elderProfile?.height?.let { "${it}cm" } ?: "--"
        val w = elderProfile?.weight?.let { "${it}kg" } ?: "--"
        "$h / $w"
    } else {
        "暂无数据"
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(title = "健康档案", onBack = onBack)

        // 个人信息卡
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularIconBox(
                        icon = Icons.Filled.Person,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 32.dp,
                        iconSize = 16.dp,
                        backgroundAlpha = 0.15f,
                    )
                    Text(
                        text = "个人信息",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        InfoItem("姓名", name, Modifier.weight(1f))
                        InfoItem("手机号", phone, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        InfoItem("性别", gender, Modifier.weight(1f))
                        InfoItem("年龄", age, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        InfoItem("血型", bloodType, Modifier.weight(1f))
                        InfoItem("身高/体重", heightWeight, Modifier.weight(1f))
                    }
                }
            }
        }

        // 既往病史卡
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularIconBox(
                        icon = Icons.Filled.Description,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 32.dp,
                        iconSize = 16.dp,
                        backgroundAlpha = 0.15f,
                    )
                    Text(
                        text = "既往病史",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = elderProfile?.medicalHistory?.takeIf { it.isNotBlank() } ?: "暂无病史记录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 当前用药卡
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularIconBox(
                        icon = Icons.Filled.Medication,
                        tint = StateInfo,
                        size = 32.dp,
                        iconSize = 16.dp,
                    )
                    Text(
                        text = "当前用药",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = elderProfile?.currentMedications?.takeIf { it.isNotBlank() } ?: "暂无用药记录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 过敏信息卡
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularIconBox(
                        icon = Icons.Filled.Warning,
                        tint = StateError,
                        size = 32.dp,
                        iconSize = 16.dp,
                    )
                    Text(
                        text = "过敏信息",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = elderProfile?.allergies?.takeIf { it.isNotBlank() } ?: "暂无过敏信息",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 编辑档案按钮
        Surface(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        ) {
            Text(
                text = "编辑档案",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            )
        }
    }

    if (showSuccessToast) {
        LaunchedEffect(showSuccessToast) {
            kotlinx.coroutines.delay(1500)
            showSuccessToast = false
        }
        androidx.compose.ui.window.Popup(
            alignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(16.dp),
            ) {
                Text(
                    text = "保存成功",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun InfoItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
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
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
