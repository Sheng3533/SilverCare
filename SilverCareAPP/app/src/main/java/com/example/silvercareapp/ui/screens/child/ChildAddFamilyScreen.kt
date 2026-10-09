package com.example.silvercareapp.ui.screens.child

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.theme.Muted
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.viewmodel.FamilyViewModel

@Composable
fun ChildAddFamilyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    familyViewModel: FamilyViewModel = viewModel(),
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var relationExpanded by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    val isLoading by familyViewModel.isLoading.collectAsStateWithLifecycle()
    val error by familyViewModel.error.collectAsStateWithLifecycle()
    val addSuccess by familyViewModel.addSuccess.collectAsStateWithLifecycle()

    val relations = listOf("父亲", "母亲", "爷爷", "奶奶", "外公", "外婆", "其他")

    LaunchedEffect(addSuccess) {
        if (addSuccess) {
            showSuccess = true
            familyViewModel.resetAddSuccess()
        }
    }

    LaunchedEffect(error) {
        if (error != null) {
            errorMsg = error!!
            familyViewModel.clearError()
        }
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = {
                showSuccess = false
                onBack()
            },
            title = { Text("添加成功") },
            text = { Text("家人添加成功！") },
            confirmButton = {
                TextButton(onClick = {
                    showSuccess = false
                    onBack()
                }) {
                    Text("确定", color = Primary)
                }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState),
    ) {
        BackTopBar(title = "添加家人", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StepIndicator(currentStep = 1)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            FormCard(
                name = name,
                onNameChange = { name = it },
                age = age,
                onAgeChange = { age = it },
                relation = relation,
                onRelationClick = { relationExpanded = true },
                relationExpanded = relationExpanded,
                onRelationDismiss = { relationExpanded = false },
                relations = relations,
                onRelationSelect = { relation = it; relationExpanded = false },
                phone = phone,
                onPhoneChange = { phone = it },
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "请确保家人已佩戴银龄手环并开机",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )

            if (errorMsg.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = StateError,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }

            Spacer(Modifier.height(24.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        when {
                            name.isEmpty() -> {
                                errorMsg = "请输入家人姓名"
                            }
                            age.isEmpty() -> {
                                errorMsg = "请输入年龄"
                            }
                            relation.isEmpty() -> {
                                errorMsg = "请选择关系"
                            }
                            phone.isEmpty() -> {
                                errorMsg = "请输入老人手机号"
                            }
                            else -> {
                                errorMsg = ""
                                familyViewModel.addFamilyMember(phone, relation)
                            }
                        }
                    },
                color = if (isLoading) Primary.copy(alpha = 0.5f) else Primary,
                shape = RoundedCornerShape(16.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isLoading) "添加中..." else "下一步",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StepIndicator(
    currentStep: Int,
    modifier: Modifier = Modifier,
) {
    val steps = listOf("输入信息", "绑定设备", "完成")

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        steps.forEachIndexed { index, step ->
            val isActive = index + 1 <= currentStep
            val isCurrent = index + 1 == currentStep

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(56.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) Primary else Muted
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = step,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isCurrent) FontWeight.Medium else FontWeight.Normal,
                    color = if (isActive) Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (index < steps.size - 1) {
                Spacer(Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .width(32.dp)
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.outline),
                )
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}

@Composable
private fun FormCard(
    name: String,
    onNameChange: (String) -> Unit,
    age: String,
    onAgeChange: (String) -> Unit,
    relation: String,
    onRelationClick: () -> Unit,
    relationExpanded: Boolean,
    onRelationDismiss: () -> Unit,
    relations: List<String>,
    onRelationSelect: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "家人信息",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            FormTextField(
                label = "姓名",
                value = name,
                onValueChange = onNameChange,
                placeholder = "请输入家人姓名",
            )

            FormTextField(
                label = "年龄",
                value = age,
                onValueChange = onAgeChange,
                placeholder = "请输入年龄",
                keyboardType = KeyboardType.Number,
            )

            Column {
                Text(
                    text = "与您的关系",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                Box {
                    FormSelector(
                        label = "",
                        value = relation,
                        placeholder = "请选择",
                        onClick = onRelationClick,
                    )
                    DropdownMenu(
                        expanded = relationExpanded,
                        onDismissRequest = onRelationDismiss,
                    ) {
                        relations.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = { onRelationSelect(item) },
                            )
                        }
                    }
                }
            }

            FormTextField(
                label = "手机号",
                value = phone,
                onValueChange = onPhoneChange,
                placeholder = "请输入手机号（选填）",
                keyboardType = KeyboardType.Phone,
            )
        }
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Muted,
                unfocusedContainerColor = Muted,
                focusedIndicatorColor = Primary,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
            ),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        )
    }
}

@Composable
private fun FormSelector(
    label: String,
    value: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick),
            color = Muted,
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = value.ifEmpty { placeholder },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (value.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                )
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
