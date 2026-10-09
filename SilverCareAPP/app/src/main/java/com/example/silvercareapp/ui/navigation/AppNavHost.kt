package com.example.silvercareapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.DeviceViewModel
import com.example.silvercareapp.viewmodel.FamilyViewModel
import com.example.silvercareapp.viewmodel.HealthViewModel
import com.example.silvercareapp.viewmodel.MessageViewModel
import com.example.silvercareapp.viewmodel.MedicalRecordViewModel
import com.example.silvercareapp.viewmodel.AlertViewModel
import com.example.silvercareapp.viewmodel.TimelineViewModel
import com.example.silvercareapp.viewmodel.MedicationViewModel
import com.example.silvercareapp.viewmodel.CognitiveViewModel
import com.example.silvercareapp.ui.screens.DevicePairScreen
import com.example.silvercareapp.ui.screens.DeviceSettingsScreen
import com.example.silvercareapp.ui.screens.DevicesScreen
import com.example.silvercareapp.ui.screens.FirmwareUpdateScreen
import com.example.silvercareapp.ui.screens.NetworkConfigScreen
import com.example.silvercareapp.ui.screens.RegisterScreen
import com.example.silvercareapp.ui.screens.EmergencyCallScreen
import com.example.silvercareapp.ui.screens.EmergencyContactsScreen
import com.example.silvercareapp.ui.screens.FamilyContactScreen
import com.example.silvercareapp.ui.screens.HealthDataScreen
import com.example.silvercareapp.ui.screens.HealthRecordScreen
import com.example.silvercareapp.ui.screens.EditHealthRecordScreen
import com.example.silvercareapp.ui.screens.MedicalRecordsScreen
import com.example.silvercareapp.ui.screens.HealthReportScreen
import com.example.silvercareapp.ui.screens.HomeScreen
import com.example.silvercareapp.ui.screens.CognitiveGameScreen
import com.example.silvercareapp.ui.screens.MedicationPlanScreen
import com.example.silvercareapp.ui.screens.MedicationReminderScreen
import com.example.silvercareapp.ui.screens.AddMedicationScreen
import com.example.silvercareapp.ui.screens.EditMedicationScreen
import com.example.silvercareapp.ui.screens.MessageDetailScreen
import com.example.silvercareapp.ui.screens.MessageSettingsScreen
import com.example.silvercareapp.ui.screens.MessagesScreen
import com.example.silvercareapp.ui.screens.ProfileScreen
import com.example.silvercareapp.ui.screens.LoginScreen
import com.example.silvercareapp.ui.screens.RoleSelectScreen
import com.example.silvercareapp.ui.screens.SettingsScreen
import com.example.silvercareapp.ui.screens.child.ChildAboutScreen
import com.example.silvercareapp.ui.screens.child.ChildAddFamilyScreen
import com.example.silvercareapp.ui.screens.child.ChildAlertDetailScreen
import com.example.silvercareapp.ui.screens.child.ChildAlertsScreen
import com.example.silvercareapp.ui.screens.child.ChildDeviceDetailScreen
import com.example.silvercareapp.ui.screens.child.ChildDeviceListScreen
import com.example.silvercareapp.ui.screens.child.ChildEditProfileScreen
import com.example.silvercareapp.ui.screens.child.ChildFamilyDetailScreen
import com.example.silvercareapp.ui.screens.child.ChildFamilyScreen
import com.example.silvercareapp.ui.screens.child.ChildFirmwareUpdateScreen
import com.example.silvercareapp.ui.screens.child.ChildHealthDetailScreen
import com.example.silvercareapp.ui.screens.child.ChildHelpFeedbackScreen
import com.example.silvercareapp.ui.screens.child.ChildHomeScreen
import com.example.silvercareapp.ui.screens.child.SafeZoneScreen
import com.example.silvercareapp.ui.screens.child.ChildNotificationSettingsScreen
import com.example.silvercareapp.ui.screens.child.ChildPermissionSettingsScreen
import com.example.silvercareapp.ui.screens.child.ChildPrivacySettingsScreen
import com.example.silvercareapp.ui.screens.child.ChildProfileScreen
import com.example.silvercareapp.viewmodel.FeedbackViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    healthViewModel: HealthViewModel,
    deviceViewModel: DeviceViewModel,
    messageViewModel: MessageViewModel,
    medicationViewModel: MedicationViewModel = viewModel(),
    familyViewModel: FamilyViewModel = viewModel(),
    alertViewModel: AlertViewModel = viewModel(),
    feedbackViewModel: FeedbackViewModel = viewModel(),
    timelineViewModel: TimelineViewModel = viewModel(),
    medicalRecordViewModel: MedicalRecordViewModel = viewModel(),
    cognitiveViewModel: CognitiveViewModel = viewModel(),
    startDestination: String = Routes.LOGIN,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    val role = authViewModel.user.value?.role ?: ""
                    val route = when (role) {
                        "ELDER" -> Routes.ELDER_HOME
                        "CHILD" -> Routes.CHILD_HOME
                        else -> Routes.ROLE_SELECT
                    }
                    navController.navigate(route) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigate = { route -> navController.navigate(route) },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    val role = authViewModel.user.value?.role ?: ""
                    val route = when (role) {
                        "ELDER" -> Routes.ELDER_HOME
                        "CHILD" -> Routes.CHILD_HOME
                        else -> Routes.ROLE_SELECT
                    }
                    navController.navigate(route) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.ROLE_SELECT) {
            RoleSelectScreen(
                onRoleSelected = { role ->
                    val route = when (role) {
                        UserRole.ELDER -> Routes.ELDER_HOME
                        UserRole.CHILD -> Routes.CHILD_HOME
                    }
                    navController.navigate(route) {
                        popUpTo(Routes.ROLE_SELECT) { inclusive = true }
                    }
                },
            )
        }

        // ========== 老人端 ==========
        composable(Routes.ELDER_HOME) {
            HomeScreen(
                authViewModel = authViewModel,
                healthViewModel = healthViewModel,
                deviceViewModel = deviceViewModel,
                onNavigate = { route -> navController.navigate(route) },
            )
        }
        composable(Routes.ELDER_DEVICES) {
            DevicesScreen(
                authViewModel = authViewModel,
                deviceViewModel = deviceViewModel,
                onNavigate = { route -> navController.navigate(route) },
            )
        }
        composable(Routes.ELDER_MESSAGES) {
            MessagesScreen(
                authViewModel = authViewModel,
                messageViewModel = messageViewModel,
                onNavigate = { route -> navController.navigate(route) },
            )
        }
        composable(Routes.ELDER_PROFILE) {
            ProfileScreen(
                authViewModel = authViewModel,
                onNavigate = { route -> navController.navigate(route) },
                healthViewModel = healthViewModel,
            )
        }

        // 健康相关
        composable(Routes.HEALTH_DATA) {
            HealthDataScreen(
                authViewModel = authViewModel,
                healthViewModel = healthViewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = "${Routes.HEALTH_REPORT}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            val elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L }
            HealthReportScreen(
                onBack = { navController.popBackStack() },
                messageViewModel = messageViewModel,
                familyViewModel = familyViewModel,
                authViewModel = authViewModel,
                healthViewModel = healthViewModel,
                elderId = elderId,
            )
        }
        composable(Routes.HEALTH_RECORD) {
            HealthRecordScreen(
                onBack = { navController.popBackStack() },
                authViewModel = authViewModel,
                onEdit = { navController.navigate(Routes.EDIT_HEALTH_RECORD) },
            )
        }
        composable(Routes.EDIT_HEALTH_RECORD) {
            EditHealthRecordScreen(
                onBack = { navController.popBackStack() },
                authViewModel = authViewModel,
            )
        }
        composable(
            route = "${Routes.MEDICAL_RECORDS}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            val elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L }
            MedicalRecordsScreen(
                onBack = { navController.popBackStack() },
                authViewModel = authViewModel,
                viewModel = medicalRecordViewModel,
                targetElderId = elderId,
            )
        }

        // 认知训练（记忆配对 / 算数达人 / 数字记忆）
        composable(
            route = "${Routes.COGNITIVE_GAME}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            CognitiveGameScreen(
                onBack = { navController.popBackStack() },
                viewModel = cognitiveViewModel,
                elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L },
            )
        }

        // 紧急相关
        composable(Routes.EMERGENCY_CALL) {
            EmergencyCallScreen(
                onBack = { navController.popBackStack() },
                familyViewModel = familyViewModel,
                authViewModel = authViewModel,
                alertViewModel = alertViewModel,
            )
        }
        composable(Routes.EMERGENCY_CONTACTS) {
            EmergencyContactsScreen(
                onBack = { navController.popBackStack() },
                familyViewModel = familyViewModel,
                authViewModel = authViewModel,
            )
        }

        // 用药相关
        composable(
            route = "${Routes.MEDICATION_REMINDER}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            val elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L }
            MedicationReminderScreen(
                onBack = { navController.popBackStack() },
                medicationViewModel = medicationViewModel,
                authViewModel = authViewModel,
                elderId = elderId,
                onAddMedication = { navController.navigate("${Routes.ADD_MEDICATION}?elderId=${elderId ?: 0L}") },
            )
        }
        composable(
            route = "${Routes.MEDICATION_PLAN}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            val elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L }
            MedicationPlanScreen(
                onBack = { navController.popBackStack() },
                medicationViewModel = medicationViewModel,
                authViewModel = authViewModel,
                elderId = elderId,
                onAddMedication = { navController.navigate("${Routes.ADD_MEDICATION}?elderId=${elderId ?: 0L}") },
                onEditMedication = { id -> navController.navigate("${Routes.EDIT_MEDICATION}?medicationId=$id&elderId=${elderId ?: 0L}") },
            )
        }
        composable(
            route = "${Routes.ADD_MEDICATION}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            val elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L }
            AddMedicationScreen(
                onBack = { navController.popBackStack() },
                authViewModel = authViewModel,
                medicationViewModel = medicationViewModel,
                elderId = elderId,
            )
        }
        composable(
            route = "${Routes.EDIT_MEDICATION}?medicationId={medicationId}&elderId={elderId}",
            arguments = listOf(
                navArgument("medicationId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            val medicationId = it.arguments?.getLong("medicationId")?.takeIf { id -> id >= 0L } ?: -1L
            val elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L }
            EditMedicationScreen(
                medicationId = medicationId,
                onBack = { navController.popBackStack() },
                authViewModel = authViewModel,
                medicationViewModel = medicationViewModel,
                elderId = elderId,
            )
        }

        // 家人联络
        composable(Routes.FAMILY_CONTACT) {
            FamilyContactScreen(
                onBack = { navController.popBackStack() },
                familyViewModel = familyViewModel,
                messageViewModel = messageViewModel,
                authViewModel = authViewModel,
            )
        }

        // 设备设置
        composable(Routes.DEVICE_SETTINGS) {
            DeviceSettingsScreen(
                onBack = { navController.popBackStack() },
                deviceViewModel = deviceViewModel,
                authViewModel = authViewModel,
            )
        }

        // 消息相关
        composable(
            route = "${Routes.MESSAGE_DETAIL}?messageId={messageId}",
            arguments = listOf(
                navArgument("messageId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
            ),
        ) {
            val messageId = it.arguments?.getLong("messageId")?.takeIf { id -> id >= 0L }
            MessageDetailScreen(
                onBack = { navController.popBackStack() },
                onMessageSettings = { navController.navigate(Routes.MESSAGE_SETTINGS) },
                messageViewModel = messageViewModel,
                familyViewModel = familyViewModel,
                authViewModel = authViewModel,
                messageId = messageId,
            )
        }
        composable(Routes.MESSAGE_SETTINGS) {
            MessageSettingsScreen(onBack = { navController.popBackStack() })
        }

        // 设置
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) },
            )
        }
        composable(
            route = "${Routes.FIRMWARE_UPDATE}?deviceId={deviceId}",
            arguments = listOf(
                navArgument("deviceId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
            ),
        ) {
            val deviceId = it.arguments?.getLong("deviceId")?.takeIf { id -> id >= 0L }
            FirmwareUpdateScreen(
                onBack = { navController.popBackStack() },
                deviceViewModel = deviceViewModel,
                authViewModel = authViewModel,
                deviceId = deviceId,
            )
        }
        composable(Routes.HELP_FEEDBACK) {
            ChildHelpFeedbackScreen(
                onBack = { navController.popBackStack() },
                feedbackViewModel = feedbackViewModel,
            )
        }
        composable(Routes.ABOUT) {
            ChildAboutScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PRIVACY_SETTINGS) {
            ChildPrivacySettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.NETWORK_CONFIG) {
            NetworkConfigScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.DEVICE_PAIR) {
            DevicePairScreen(
                onBack = { navController.popBackStack() },
                onPairSuccess = {
                    navController.navigate(Routes.ELDER_HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                deviceViewModel = deviceViewModel,
                authViewModel = authViewModel,
            )
        }

        // ========== 子女端 ==========
        composable(Routes.CHILD_HOME) {
            ChildHomeScreen(
                onNavigate = { route -> navController.navigate(route) },
            )
        }
        composable(
            route = "${Routes.SAFE_ZONE}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            SafeZoneScreen(
                onBack = { navController.popBackStack() },
                authViewModel = authViewModel,
                elderId = it.arguments?.getLong("elderId") ?: 0L,
            )
        }
        // 认知训练（子女端：查看老人训练情况，也可陪老人一起玩）
        composable(
            route = "${Routes.CHILD_COGNITIVE}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            CognitiveGameScreen(
                onBack = { navController.popBackStack() },
                viewModel = cognitiveViewModel,
                elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L },
            )
        }
        composable(Routes.CHILD_FAMILY) {
            ChildFamilyScreen(
                onNavigate = { route -> navController.navigate(route) },
            )
        }
        composable(Routes.CHILD_ALERTS) {
            ChildAlertsScreen(
                onNavigate = { route -> navController.navigate(route) },
                alertViewModel = alertViewModel,
            )
        }
        composable(Routes.CHILD_PROFILE) {
            ChildProfileScreen(
                authViewModel = authViewModel,
                onNavigate = { route -> navController.navigate(route) },
                familyViewModel = familyViewModel,
                alertViewModel = alertViewModel,
            )
        }

        // 家人相关
        composable(
            route = "${Routes.CHILD_FAMILY_DETAIL}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            ChildFamilyDetailScreen(
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) },
                familyViewModel = familyViewModel,
                deviceViewModel = deviceViewModel,
                healthViewModel = healthViewModel,
                timelineViewModel = timelineViewModel,
                elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L },
            )
        }
        composable(Routes.CHILD_ADD_FAMILY) {
            ChildAddFamilyScreen(onBack = { navController.popBackStack() })
        }

        // 健康相关
        composable(
            route = "${Routes.CHILD_HEALTH_DETAIL}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            ChildHealthDetailScreen(
                onBack = { navController.popBackStack() },
                healthViewModel = healthViewModel,
                familyViewModel = familyViewModel,
                deviceViewModel = deviceViewModel,
                elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L },
            )
        }

        // 告警相关
        composable(
            route = "${Routes.CHILD_ALERT_DETAIL}?alertId={alertId}",
            arguments = listOf(
                navArgument("alertId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
            ),
        ) {
            ChildAlertDetailScreen(
                onBack = { navController.popBackStack() },
                alertViewModel = alertViewModel,
                alertId = it.arguments?.getLong("alertId")?.takeIf { id -> id >= 0L },
            )
        }

        // 设备相关
        composable(
            route = "${Routes.CHILD_DEVICE_DETAIL}?deviceId={deviceId}",
            arguments = listOf(
                navArgument("deviceId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
            ),
        ) {
            ChildDeviceDetailScreen(
                onBack = { navController.popBackStack() },
                deviceViewModel = deviceViewModel,
                deviceId = it.arguments?.getLong("deviceId")?.takeIf { id -> id >= 0L },
                onNavigate = { navController.navigate(it) },
            )
        }

        // 设置相关
        composable(Routes.CHILD_NOTIFICATION_SETTINGS) {
            ChildNotificationSettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CHILD_PRIVACY_SETTINGS) {
            ChildPrivacySettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CHILD_HELP_FEEDBACK) {
            ChildHelpFeedbackScreen(
                onBack = { navController.popBackStack() },
                feedbackViewModel = feedbackViewModel,
            )
        }
        composable(Routes.CHILD_ABOUT) {
            ChildAboutScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CHILD_EDIT_PROFILE) {
            ChildEditProfileScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.CHILD_PERMISSION_SETTINGS) {
            ChildPermissionSettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = "${Routes.CHILD_DEVICE_LIST}?elderId={elderId}",
            arguments = listOf(
                navArgument("elderId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            ChildDeviceListScreen(
                onBack = { navController.popBackStack() },
                deviceViewModel = deviceViewModel,
                elderId = it.arguments?.getLong("elderId")?.takeIf { id -> id != 0L },
                onDeviceDetail = { deviceId ->
                    navController.navigate("${Routes.CHILD_DEVICE_DETAIL}?deviceId=$deviceId")
                },
            )
        }
        composable(
            route = "${Routes.CHILD_FIRMWARE_UPDATE}?deviceId={deviceId}",
            arguments = listOf(
                navArgument("deviceId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
            ),
        ) {
            val deviceId = it.arguments?.getLong("deviceId")?.takeIf { id -> id >= 0L }
            ChildFirmwareUpdateScreen(
                onBack = { navController.popBackStack() },
                deviceViewModel = deviceViewModel,
                authViewModel = authViewModel,
                deviceId = deviceId,
            )
        }
    }
}
