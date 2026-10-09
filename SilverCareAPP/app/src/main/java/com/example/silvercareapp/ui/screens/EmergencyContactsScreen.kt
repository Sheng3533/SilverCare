package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel

@Composable
fun EmergencyContactsScreen(
    onBack: () -> Unit,
    familyViewModel: FamilyViewModel,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var contactName by remember { mutableStateOf("") }
    var contactRelation by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteTargetId by remember { mutableStateOf(0L) }
    var deleteTargetName by remember { mutableStateOf("") }

    val isLoading by familyViewModel.isLoading.collectAsStateWithLifecycle()
    val error by familyViewModel.error.collectAsStateWithLifecycle()
    val familyMembers by familyViewModel.familyMembers.collectAsStateWithLifecycle()
    val addSuccess by familyViewModel.addSuccess.collectAsStateWithLifecycle()

    // 加载家庭成员列表
    LaunchedEffect(Unit) {
        familyViewModel.loadFamilyMembers()
    }

    // 观察添加成功
    LaunchedEffect(addSuccess) {
        if (addSuccess) {
            showAddDialog = false
            contactName = ""
            contactRelation = ""
            contactPhone = ""
            showSuccessDialog = true
            familyViewModel.resetAddSuccess()
        }
    }

    // 观察错误
    LaunchedEffect(error) {
        if (error != null) {
            showAddDialog = false
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 16.dp),
    ) {
        BackTopBar(title = "紧急联系人", onBack = onBack)

        Text(
            text = "紧急呼叫时将按以下顺序通知",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 如果API有数据，显示API数据
            if (familyMembers.isNotEmpty()) {
                familyMembers.forEachIndexed { index, member ->
                    val avatarColor = when (index % 3) {
                        0 -> MaterialTheme.colorScheme.primary
                        1 -> StateInfo
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val displayName = member.childName?.takeIf { it.isNotBlank() }
                        ?: member.relationName.takeIf { it.isNotBlank() } ?: "家人"
                    val displayPhone = member.childPhone?.takeIf { it.isNotBlank() } ?: "未关联电话"
                    ManageContactItem(
                        name = displayName,
                        relation = "（${member.relationName ?: "家人"}）",
                        phone = displayPhone,
                        avatarColor = avatarColor,
                        tagText = member.relationName ?: "家人",
                        tagBg = MaterialTheme.colorScheme.surfaceVariant,
                        tagFg = MaterialTheme.colorScheme.onSurfaceVariant,
                        onDelete = {
                            deleteTargetId = member.id
                            deleteTargetName = displayName
                            showDeleteDialog = true
                        },
                    )
                }
            } else {
                // 没有数据时显示真实空态（不再注入示例数据）
                Text(
                    text = "暂无紧急联系人，点击下方按钮添加",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                )
            }
        }

        // 添加联系人按钮
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .clickable { showAddDialog = true },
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
                    text = "添加联系人",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // 提示
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFFFF3E0),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "建议至少添加2位紧急联系人",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("添加联系人") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = contactName,
                            onValueChange = { contactName = it },
                            label = { Text("姓名") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = contactRelation,
                            onValueChange = { contactRelation = it },
                            label = { Text("关系") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { contactPhone = it },
                            label = { Text("电话") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (contactName.isNotBlank() && contactRelation.isNotBlank() && contactPhone.isNotBlank()) {
                                familyViewModel.addFamilyMember(contactPhone, contactRelation)
                            }
                        },
                    ) {
                        Text("确认", color = MaterialTheme.colorScheme.primary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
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
                text = { Text("联系人已添加成功") },
                confirmButton = {
                    TextButton(onClick = { showSuccessDialog = false }) {
                        Text("确定", color = MaterialTheme.colorScheme.primary)
                    }
                },
                shape = RoundedCornerShape(20.dp),
            )
        }

        if (error != null) {
            AlertDialog(
                onDismissRequest = { familyViewModel.clearError() },
                title = { Text("错误") },
                text = { Text(error!!) },
                confirmButton = {
                    TextButton(onClick = { familyViewModel.clearError() }) {
                        Text("确定", color = MaterialTheme.colorScheme.primary)
                    }
                },
                shape = RoundedCornerShape(20.dp),
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("删除联系人") },
                text = { Text("确定要删除「$deleteTargetName」吗？删除后紧急呼叫将不再通知此人。") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            if (deleteTargetId != 0L) {
                                familyViewModel.removeFamilyMember(deleteTargetId)
                            }
                        },
                    ) {
                        Text("删除", color = StateError)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("取消")
                    }
                },
                shape = RoundedCornerShape(20.dp),
            )
        }
    }
}

@Composable
private fun ManageContactItem(
    name: String,
    relation: String,
    phone: String,
    avatarColor: Color,
    tagText: String,
    tagBg: Color,
    tagFg: Color,
    onDelete: () -> Unit = {},
) {
    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.DragIndicator,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(avatarColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = avatarColor,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = relation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = tagBg,
            ) {
                Text(
                    text = tagText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = tagFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "删除联系人",
                    tint = StateError,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
