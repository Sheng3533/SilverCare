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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.silvercareapp.data.model.MedicationRequest
import com.example.silvercareapp.ui.components.AppCard
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.MedicationViewModel

@Composable
fun EditMedicationScreen(
    medicationId: Long,
    onBack: () -> Unit,
    authViewModel: AuthViewModel,
    medicationViewModel: MedicationViewModel,
    elderId: Long? = null,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val user by authViewModel.user.collectAsStateWithLifecycle()
    val medications by medicationViewModel.medications.collectAsStateWithLifecycle()
    val isLoading by medicationViewModel.isLoading.collectAsStateWithLifecycle()
    val updateSuccess by medicationViewModel.updateSuccess.collectAsStateWithLifecycle()
    val errorMessage by medicationViewModel.errorMessage.collectAsStateWithLifecycle()

    val medication = medications.firstOrNull { it.id == medicationId }

    var name by remember { mutableStateOf("") }
    var dose by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("") }
    var indication by remember { mutableStateOf("") }
    var reminderTime by remember { mutableStateOf("") }
    var remainingDays by remember { mutableStateOf("") }
    // 剩余药量（片/袋），低于低药阈值时提醒续方
    var remainingDoses by remember { mutableStateOf("") }
    var lowStockThreshold by remember { mutableStateOf("") }
    var isEnabled by remember { mutableStateOf(true) }

    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(medication) {
        medication?.let {
            name = it.name
            dose = it.dose ?: ""
            frequency = it.frequency ?: ""
            indication = it.indication ?: ""
            reminderTime = it.reminderTime ?: ""
            remainingDays = it.remainingDays?.toString() ?: ""
            remainingDoses = it.remainingDoses?.toString() ?: ""
            lowStockThreshold = it.lowStockThreshold?.toString() ?: ""
            isEnabled = it.isEnabled ?: true
        }
    }

    LaunchedEffect(updateSuccess) {
        if (updateSuccess) {
            medicationViewModel.resetUpdateSuccess()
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
        BackTopBar(title = "编辑用药", onBack = onBack)

        if (medication == null) {
            Text(
                text = "加载中或用药记录不存在",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(24.dp),
            )
        } else {
            AppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                contentPadding = PaddingValues(20.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(50),
                        color = Primary.copy(alpha = 0.12f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Medication,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier
                                .size(40.dp)
                                .padding(20.dp),
                        )
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("药品名称 *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                    )

                    OutlinedTextField(
                        value = dose,
                        onValueChange = { dose = it },
                        label = { Text("单次剂量") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                    )

                    OutlinedTextField(
                        value = frequency,
                        onValueChange = { frequency = it },
                        label = { Text("服用频率") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                    )

                    OutlinedTextField(
                        value = indication,
                        onValueChange = { indication = it },
                        label = { Text("主治症状 / 用药原因") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = reminderTime,
                            onValueChange = { reminderTime = it },
                            label = { Text("提醒时间") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.AccessTime,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                        )
                        OutlinedTextField(
                            value = remainingDays,
                            onValueChange = { remainingDays = it.filter { c -> c.isDigit() } },
                            label = { Text("剩余天数") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.CalendarToday,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = remainingDoses,
                            onValueChange = { remainingDoses = it.filter { c -> c.isDigit() } },
                            label = { Text("剩余药量（片/袋）") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Medication,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                        )
                        OutlinedTextField(
                            value = lowStockThreshold,
                            onValueChange = { lowStockThreshold = it.filter { c -> c.isDigit() } },
                            label = { Text("低药提醒阈值") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = "开启服药提醒",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "到时间会推送提醒",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = isEnabled,
                                onCheckedChange = { isEnabled = it },
                            )
                        }
                    }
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
                    val userId = elderId ?: user?.userId ?: return@Button
                    if (name.isBlank()) return@Button
                    val request = MedicationRequest(
                        userId = userId,
                        name = name,
                        dose = dose.ifBlank { null },
                        frequency = frequency.ifBlank { null },
                        indication = indication.ifBlank { null },
                        reminderTime = reminderTime.ifBlank { null },
                        isEnabled = isEnabled,
                        remainingDays = remainingDays.toIntOrNull(),
                        remainingDoses = remainingDoses.toIntOrNull(),
                        lowStockThreshold = lowStockThreshold.toIntOrNull(),
                    )
                    medicationViewModel.updateMedication(medicationId, request)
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
                    text = if (isLoading) "保存中..." else "保存修改",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
