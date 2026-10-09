package com.example.silvercareapp.ui.screens.child

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.components.SectionTitle
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.viewmodel.AlertViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel

@Composable
fun ChildAlertDetailScreen(
    onBack: () -> Unit,
    alertViewModel: AlertViewModel,
    familyViewModel: FamilyViewModel = viewModel(),
    alertId: Long? = null,
    modifier: Modifier = Modifier,
) {
    val alerts by alertViewModel.alerts.collectAsStateWithLifecycle()
    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    var showContactDialog by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        alertViewModel.loadAlerts()
        familyViewModel.loadFamilyMembers()
    }

    // 进入详情即标记该告警为已读
    LaunchedEffect(alertId) {
        alertId?.let { alertViewModel.markAlertRead(it) }
    }

    val alert = alerts.firstOrNull { it.id == alertId }
    val elderMember = familyMembers.firstOrNull { it.elderUserId == alert?.elderUserId }
    val elderPhone = elderMember?.elderPhone
    val elderName = elderMember?.elderName
    val title = alert?.title ?: "告警详情"
    val content = alert?.content ?: ""
    val time = alert?.createdAt?.formatAlertTime() ?: ""
    val isCritical = alert?.alertType == "SOS" || alert?.alertType == "HEART_RATE" || alert?.alertType == "FALL"

    fun callPhone() {
        if (elderPhone.isNullOrBlank()) {
            successMessage = "未获取到老人联系电话"
            showSuccessDialog = true
            return
        }
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$elderPhone"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
            successMessage = "正在拨打${elderName ?: "老人"}的电话"
            showSuccessDialog = true
        } catch (e: Exception) {
            successMessage = "无法拨打电话：${e.message}"
            showSuccessDialog = true
        }
    }

    fun viewLocation() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
            successMessage = "正在打开地图"
            showSuccessDialog = true
        } catch (e: Exception) {
            successMessage = "无法打开地图：${e.message}"
            showSuccessDialog = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(title = "告警详情", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AlertHeader(
                title = title,
                time = time,
                isCritical = isCritical,
            )
            AlertDescriptionCard(
                content = content.ifEmpty { "暂无详细信息" },
                isCritical = isCritical,
            )
            AlertLocationCard(elderName = elderName)
            ActionButtons(
                onContact = { callPhone() },
                onViewLocation = { viewLocation() },
            )
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("提示") },
            text = { Text(successMessage) },
            confirmButton = {
                TextButton(onClick = { showSuccessDialog = false }) {
                    Text("确定", color = Primary)
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }
}

private fun String.formatAlertTime(): String {
    return try {
        val parts = this.split("T", " ")
        if (parts.size >= 2) {
            val hour = parts[1].substringBefore(":")
            "今天 $hour"
        } else {
            "刚刚"
        }
    } catch (e: Exception) {
        "刚刚"
    }
}

@Composable
private fun AlertHeader(
    title: String,
    time: String,
    isCritical: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(if (isCritical) StateError else Primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.PriorityHigh,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(48.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 24.sp,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AlertDescriptionCard(
    content: String,
    isCritical: Boolean,
) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(
                text = "告警详情",
                trailing = {
                    CircularIconBox(
                        icon = Icons.Filled.PriorityHigh,
                        tint = if (isCritical) StateError else Primary,
                        size = 20.dp,
                        iconSize = 12.dp,
                        backgroundAlpha = 0.1f,
                    )
                },
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp,
            )
        }
    }
}

@Composable
private fun AlertLocationCard(
    elderName: String? = null,
) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(
                text = "位置信息",
                trailing = {
                    CircularIconBox(
                        icon = Icons.Filled.LocationOn,
                        tint = Primary,
                        size = 20.dp,
                        iconSize = 12.dp,
                        backgroundAlpha = 0.1f,
                    )
                },
            )
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = StateError,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(top = 2.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (elderName != null) "暂无定位信息（关联：$elderName）" else "暂无定位信息",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "手环暂未上报位置数据",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionButtons(
    onContact: () -> Unit,
    onViewLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = onContact,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = Color.White,
            ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Phone,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "立即联系",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        OutlinedButton(
            onClick = onViewLocation,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, Primary),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Primary,
            ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "查看位置",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
