package com.example.silvercareapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.silvercareapp.ui.navigation.AppNavHost
import com.example.silvercareapp.ui.navigation.Routes
import com.example.silvercareapp.ui.navigation.TabDestination
import com.example.silvercareapp.ui.navigation.childTabDestinations
import com.example.silvercareapp.ui.navigation.elderTabDestinations
import com.example.silvercareapp.data.network.NetworkConfigManager
import com.example.silvercareapp.data.network.SessionManager
import com.example.silvercareapp.data.remote.SseManager
import com.example.silvercareapp.ui.AppSettings
import com.example.silvercareapp.ui.theme.SilverCareAPPTheme
import com.example.silvercareapp.viewmodel.AlertViewModel
import com.example.silvercareapp.viewmodel.AuthViewModel
import com.example.silvercareapp.viewmodel.DeviceViewModel
import com.example.silvercareapp.viewmodel.HealthViewModel
import com.example.silvercareapp.viewmodel.MessageViewModel
import com.example.silvercareapp.reminder.ReminderScheduler

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* 用户授权与否都不影响主流程，未授权时通知仅不弹出 */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NetworkConfigManager.init(this)
        SessionManager.init(this)
        AppSettings.init(this)
        // 初始化本地定时提醒：创建通知渠道 + 每日平安打卡提醒
        ReminderScheduler.createChannel(this)
        ReminderScheduler.scheduleDailyCheckIn(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        enableEdgeToEdge()
        setContent {
            SilverCareAPPTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    SilverCareApp()
                }
            }
        }
    }
}

@Composable
fun SilverCareApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val healthViewModel: HealthViewModel = viewModel()
    val deviceViewModel: DeviceViewModel = viewModel()
    val messageViewModel: MessageViewModel = viewModel()
    val alertViewModel: AlertViewModel = viewModel()

    authViewModel.restoreSession()
    val user by authViewModel.user.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // 登录后建立 SSE 长连接：实时接收告警推送 + 弹本地通知；退出登录则断开
    LaunchedEffect(user?.userId) {
        val uid = user?.userId
        if (uid != null) {
            SseManager.connect(NetworkConfigManager.getBaseUrl(), uid)
            alertViewModel.connectSse()
            SseManager.events.collect { event ->
                if (event.type == "alert") {
                    val a = event.alert
                    if (!a.isRead) {
                        ReminderScheduler.showNotification(context, a.id, a.title, a.content ?: "")
                    }
                }
            }
        } else {
            SseManager.disconnect()
        }
    }

    val startDestination = remember {
        val role = user?.role
        when (role) {
            "ELDER" -> Routes.ELDER_HOME
            "CHILD" -> Routes.CHILD_HOME
            else -> Routes.LOGIN
        }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val tabDestinations: List<TabDestination> = when {
        currentRoute?.startsWith("child_") == true -> childTabDestinations
        currentRoute?.startsWith("elder_") == true -> elderTabDestinations
        else -> emptyList()
    }
    val isTabRoute = currentRoute in tabDestinations.map { it.route }

    val fontScale = AppSettings.largeTextScale
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
            AnimatedVisibility(
                visible = isTabRoute,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    tabDestinations.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.icon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(text = tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier.widthIn(max = 600.dp),
            ) {
                AppNavHost(
                    navController = navController,
                    authViewModel = authViewModel,
                    healthViewModel = healthViewModel,
                    deviceViewModel = deviceViewModel,
                    messageViewModel = messageViewModel,
                    startDestination = startDestination,
                )
            }
        }
        }
    }
}
