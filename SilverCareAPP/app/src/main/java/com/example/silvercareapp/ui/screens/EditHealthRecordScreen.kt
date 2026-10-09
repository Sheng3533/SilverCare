package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.data.model.ElderProfileRequest
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.viewmodel.AuthViewModel

@Composable
fun EditHealthRecordScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val user by authViewModel.user.collectAsStateWithLifecycle()
    val elderProfile by authViewModel.elderProfile.collectAsStateWithLifecycle()
    val isLoading by authViewModel.isLoading.collectAsStateWithLifecycle()
    val updateSuccess by authViewModel.profileUpdateSuccess.collectAsStateWithLifecycle()
    val errorMessage by authViewModel.errorMessage.collectAsStateWithLifecycle()

    val profile = elderProfile

    var name by remember { mutableStateOf(user?.name ?: "") }
    var gender by remember { mutableStateOf(profile?.gender ?: "") }
    var age by remember { mutableStateOf(profile?.age?.toString() ?: "") }
    var height by remember { mutableStateOf(profile?.height?.toString() ?: "") }
    var weight by remember { mutableStateOf(profile?.weight?.toString() ?: "") }
    var bloodType by remember { mutableStateOf(profile?.bloodType ?: "") }
    var address by remember { mutableStateOf(profile?.address ?: "") }
    var emergencyContactName by remember { mutableStateOf(profile?.emergencyContactName ?: "") }
    var emergencyContactPhone by remember { mutableStateOf(profile?.emergencyContactPhone ?: "") }
    var medicalHistory by remember { mutableStateOf(profile?.medicalHistory ?: "") }
    var currentMedications by remember { mutableStateOf(profile?.currentMedications ?: "") }
    var allergies by remember { mutableStateOf(profile?.allergies ?: "") }

    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(user?.userId) {
        user?.userId?.let { authViewModel.loadElderProfile(it) }
    }

    LaunchedEffect(elderProfile) {
        profile?.let {
            gender = it.gender ?: ""
            age = it.age?.toString() ?: ""
            height = it.height?.toString() ?: ""
            weight = it.weight?.toString() ?: ""
            bloodType = it.bloodType ?: ""
            address = it.address ?: ""
            emergencyContactName = it.emergencyContactName ?: ""
            emergencyContactPhone = it.emergencyContactPhone ?: ""
            medicalHistory = it.medicalHistory ?: ""
            currentMedications = it.currentMedications ?: ""
            allergies = it.allergies ?: ""
        }
    }

    LaunchedEffect(updateSuccess) {
        if (updateSuccess) {
            authViewModel.resetProfileUpdateSuccess()
            onBack()
        }
    }

    LaunchedEffect(errorMessage) {
        showError = errorMessage != null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp),
    ) {
        BackTopBar(title = "编辑健康档案", onBack = onBack)

        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentPadding = PaddingValues(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "基本信息",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("姓名") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GenderSelector(
                        selected = gender,
                        onSelect = { gender = it },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter { c -> c.isDigit() } },
                        label = { Text("年龄") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it.filter { c -> c.isDigit() } },
                        label = { Text("身高(cm)") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it.filter { c -> c.isDigit() } },
                        label = { Text("体重(kg)") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                    )
                }
                BloodTypeSelector(
                    selected = bloodType,
                    onSelect = { bloodType = it },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "住址与紧急联系人",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("现居地址") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    minLines = 2,
                )
                OutlinedTextField(
                    value = emergencyContactName,
                    onValueChange = { emergencyContactName = it },
                    label = { Text("紧急联系人姓名") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = emergencyContactPhone,
                    onValueChange = { emergencyContactPhone = it },
                    label = { Text("紧急联系人电话") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                )
            }
        }

        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentPadding = PaddingValues(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "健康档案",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                OutlinedTextField(
                    value = medicalHistory,
                    onValueChange = { medicalHistory = it },
                    label = { Text("既往病史") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    minLines = 3,
                )
                OutlinedTextField(
                    value = currentMedications,
                    onValueChange = { currentMedications = it },
                    label = { Text("当前用药") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    minLines = 2,
                )
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("过敏信息") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    minLines = 2,
                )
            }
        }

        if (showError && errorMessage != null) {
            Text(
                text = errorMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        Button(
            onClick = {
                val userId = user?.userId ?: return@Button
                val request = ElderProfileRequest(
                    age = age.toIntOrNull(),
                    gender = gender.ifBlank { null },
                    height = height.toIntOrNull(),
                    weight = weight.toIntOrNull(),
                    bloodType = bloodType.ifBlank { null },
                    address = address.ifBlank { null },
                    emergencyContactName = emergencyContactName.ifBlank { null },
                    emergencyContactPhone = emergencyContactPhone.ifBlank { null },
                    medicalHistory = medicalHistory.ifBlank { null },
                    currentMedications = currentMedications.ifBlank { null },
                    allergies = allergies.ifBlank { null },
                )
                authViewModel.updateElderProfile(request)
                if (name.isNotBlank() && name != user?.name) {
                    authViewModel.updateUser(name)
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = Color.White,
            ),
        ) {
            Text(
                text = if (isLoading) "保存中..." else "保存",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }
    }
}

@Composable
private fun GenderSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf("男" to "男", "女" to "女")
    DropdownSelector(
        label = "性别",
        selected = selected,
        options = options,
        onSelect = onSelect,
        modifier = modifier,
    )
}

@Composable
private fun BloodTypeSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf("A型" to "A型", "B型" to "B型", "AB型" to "AB型", "O型" to "O型", "RH阴性" to "RH阴性", "其他" to "其他")
    DropdownSelector(
        label = "血型",
        selected = selected,
        options = options,
        onSelect = onSelect,
        modifier = modifier,
    )
}

@Composable
private fun DropdownSelector(
    label: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        onClick = { expanded = true },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = selected.ifBlank { "请选择" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (selected.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                )
            }
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (display, value) ->
                DropdownMenuItem(
                    text = { Text(display) },
                    onClick = {
                        onSelect(value)
                        expanded = false
                    },
                )
            }
        }
    }
}
