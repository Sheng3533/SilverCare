package com.example.silvercareapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.filled.Group

enum class UserRole {
    ELDER,
    CHILD
}

// 路由定义 — 全部页面入口
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val ROLE_SELECT = "role_select"

    // ========== 老人端 ==========
    // 底部 Tab 主页面
    const val ELDER_HOME = "elder_home"
    const val ELDER_DEVICES = "elder_devices"
    const val ELDER_MESSAGES = "elder_messages"
    const val ELDER_PROFILE = "elder_profile"

    // 二级页面 — 健康
    const val HEALTH_DATA = "health_data"
    const val HEALTH_REPORT = "health_report"
    const val HEALTH_RECORD = "health_record"
    const val EDIT_HEALTH_RECORD = "edit_health_record"
    const val MEDICAL_RECORDS = "medical_records"

    // 二级页面 — 紧急
    const val EMERGENCY_CALL = "emergency_call"
    const val EMERGENCY_CONTACTS = "emergency_contacts"

    // 二级页面 — 用药
    const val MEDICATION_REMINDER = "medication_reminder"
    const val MEDICATION_PLAN = "medication_plan"
    const val ADD_MEDICATION = "add_medication"
    const val EDIT_MEDICATION = "edit_medication"

    // 二级页面 — 家人
    const val FAMILY_CONTACT = "family_contact"

    // 二级页面 — 认知训练（#7 免费功能，纯本地玩法）
    const val COGNITIVE_GAME = "cognitive_game"

    // 二级页面 — 设备
    const val DEVICE_SETTINGS = "device_settings"

    // 二级页面 — 消息
    const val MESSAGE_DETAIL = "message_detail"
    const val MESSAGE_SETTINGS = "message_settings"

    // 二级页面 — 设置
    const val SETTINGS = "settings"
    const val FIRMWARE_UPDATE = "firmware_update"
    const val HELP_FEEDBACK = "help_feedback"
    const val ABOUT = "about"
    const val PRIVACY_SETTINGS = "privacy_settings"
    const val NETWORK_CONFIG = "network_config"
    const val DEVICE_PAIR = "device_pair"

    // ========== 子女端 ==========
    // 底部 Tab 主页面
    const val CHILD_HOME = "child_home"
    const val CHILD_FAMILY = "child_family"
    const val CHILD_ALERTS = "child_alerts"
    const val CHILD_PROFILE = "child_profile"

    // 二级页面 — 家人
    const val CHILD_FAMILY_DETAIL = "child_family_detail"
    const val CHILD_ADD_FAMILY = "child_add_family"

    // 二级页面 — 健康
    const val CHILD_HEALTH_DETAIL = "child_health_detail"

    // 二级页面 — 告警
    const val CHILD_ALERT_DETAIL = "child_alert_detail"

    // 二级页面 — 设备
    const val CHILD_DEVICE_DETAIL = "child_device_detail"

    // 二级页面 — 我的
    const val CHILD_NOTIFICATION_SETTINGS = "child_notification_settings"
    const val CHILD_PRIVACY_SETTINGS = "child_privacy_settings"
    const val CHILD_HELP_FEEDBACK = "child_help_feedback"
    const val CHILD_ABOUT = "child_about"
    const val CHILD_EDIT_PROFILE = "child_edit_profile"
    const val CHILD_PERMISSION_SETTINGS = "child_permission_settings"
    const val CHILD_DEVICE_LIST = "child_device_list"
    const val CHILD_FIRMWARE_UPDATE = "child_firmware_update"

    // 二级页面 — 电子围栏（#1 免费功能）
    const val SAFE_ZONE = "safe_zone"

    // 二级页面 — 认知训练（子女端查看/陪伴老人一起玩）
    const val CHILD_COGNITIVE = "child_cognitive"
}

// 老人端 4 个底部 Tab
val elderTabDestinations: List<TabDestination> = listOf(
    TabDestination(
        route = Routes.ELDER_HOME,
        label = "首页",
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
    ),
    TabDestination(
        route = Routes.ELDER_DEVICES,
        label = "设备",
        icon = Icons.Outlined.Watch,
        selectedIcon = Icons.Filled.Watch,
    ),
    TabDestination(
        route = Routes.ELDER_MESSAGES,
        label = "消息",
        icon = Icons.Outlined.Notifications,
        selectedIcon = Icons.Filled.Notifications,
    ),
    TabDestination(
        route = Routes.ELDER_PROFILE,
        label = "我的",
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Filled.Person,
    ),
)

// 子女端 4 个底部 Tab
val childTabDestinations: List<TabDestination> = listOf(
    TabDestination(
        route = Routes.CHILD_HOME,
        label = "首页",
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
    ),
    TabDestination(
        route = Routes.CHILD_FAMILY,
        label = "家人",
        icon = Icons.Outlined.Group,
        selectedIcon = Icons.Filled.Group,
    ),
    TabDestination(
        route = Routes.CHILD_ALERTS,
        label = "告警",
        icon = Icons.Outlined.Notifications,
        selectedIcon = Icons.Filled.Notifications,
    ),
    TabDestination(
        route = Routes.CHILD_PROFILE,
        label = "我的",
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Filled.Person,
    ),
)

// 4 个底部 Tab
data class TabDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
)
