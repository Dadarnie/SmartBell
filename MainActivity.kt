package com.example.smartbell

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartbell.data.DeadlineItem
import com.example.smartbell.data.DeadlineViewModel
import com.example.smartbell.data.ScheduleViewModel
import com.example.smartbell.data.User
import com.example.smartbell.ui.*
import com.example.smartbell.ui.theme.AppTheme
import com.example.smartbell.ui.theme.SmartBellTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                Color.Transparent.toArgb(), Color.Transparent.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.auto(
                Color.Transparent.toArgb(), Color.Transparent.toArgb()
            )
        )

        setContent {
            val context = LocalContext.current
            val prefs = remember {
                context.getSharedPreferences("smartbell_prefs", Context.MODE_PRIVATE)
            }

            var isDarkMode by remember {
                mutableStateOf<Boolean?>(
                    if (prefs.contains("dark_mode")) prefs.getBoolean("dark_mode", false) else null
                )
            }
            var appTheme by remember {
                mutableStateOf(
                    AppTheme.valueOf(
                        prefs.getString("app_theme", AppTheme.DEFAULT.name) ?: AppTheme.DEFAULT.name
                    )
                )
            }
            var is24HourFormat by remember {
                mutableStateOf(prefs.getBoolean("is_24_hour", true))
            }
            var sleepRemindersEnabled by remember {
                mutableStateOf(prefs.getBoolean("sleep_reminders", true))
            }
            var requiredSleepHours by remember {
                mutableFloatStateOf(prefs.getFloat("required_sleep", 8f))
            }
            var nightBeforeReminderTime by remember {
                mutableFloatStateOf(prefs.getFloat("night_reminder", 19f))
            }
            var vibrationStrength by remember {
                mutableFloatStateOf(prefs.getFloat("vibration_strength", 0.5f))
            }
            var snoozeDuration by remember {
                mutableFloatStateOf(prefs.getFloat("snooze_duration", 5f))
            }
            var selectedRingtoneUri by remember {
                val uriString = prefs.getString("ringtone_uri", null)
                mutableStateOf<Uri?>(if (uriString != null) Uri.parse(uriString) else null)
            }

            val darkTheme = when (isDarkMode) {
                true -> true
                false -> false
                else -> isSystemInDarkTheme()
            }

            SmartBellTheme(darkTheme = darkTheme, appTheme = appTheme) {
                MainApp(
                    currentDarkMode = isDarkMode,
                    onDarkModeChange = {
                        isDarkMode = it
                        prefs.edit().apply {
                            if (it == null) remove("dark_mode")
                            else putBoolean("dark_mode", it)
                            apply()
                        }
                    },
                    currentAppTheme = appTheme,
                    onAppThemeChange = {
                        appTheme = it
                        prefs.edit().putString("app_theme", it.name).apply()
                    },
                    is24HourFormat = is24HourFormat,
                    onTimeFormatChange = {
                        is24HourFormat = it
                        prefs.edit().putBoolean("is_24_hour", it).apply()
                    },
                    sleepRemindersEnabled = sleepRemindersEnabled,
                    onSleepRemindersChange = {
                        sleepRemindersEnabled = it
                        prefs.edit().putBoolean("sleep_reminders", it).apply()
                    },
                    requiredSleepHours = requiredSleepHours,
                    onRequiredSleepHoursChange = {
                        requiredSleepHours = it
                        prefs.edit().putFloat("required_sleep", it).apply()
                    },
                    nightBeforeReminderTime = nightBeforeReminderTime,
                    onNightBeforeReminderTimeChange = {
                        nightBeforeReminderTime = it
                        prefs.edit().putFloat("night_reminder", it).apply()
                    },
                    vibrationStrength = vibrationStrength,
                    onVibrationStrengthChange = {
                        vibrationStrength = it
                        prefs.edit().putFloat("vibration_strength", it).apply()
                    },
                    snoozeDuration = snoozeDuration,
                    onSnoozeDurationChange = {
                        snoozeDuration = it
                        prefs.edit().putFloat("snooze_duration", it).apply()
                    },
                    selectedRingtoneUri = selectedRingtoneUri,
                    onRingtoneChange = {
                        selectedRingtoneUri = it
                        prefs.edit().putString("ringtone_uri", it?.toString()).apply()
                    }
                )
            }
        }
    }
}

@Composable
fun MainApp(
    currentDarkMode: Boolean?,
    onDarkModeChange: (Boolean?) -> Unit,
    currentAppTheme: AppTheme,
    onAppThemeChange: (AppTheme) -> Unit,
    is24HourFormat: Boolean,
    onTimeFormatChange: (Boolean) -> Unit,
    sleepRemindersEnabled: Boolean,
    onSleepRemindersChange: (Boolean) -> Unit,
    requiredSleepHours: Float,
    onRequiredSleepHoursChange: (Float) -> Unit,
    nightBeforeReminderTime: Float,
    onNightBeforeReminderTimeChange: (Float) -> Unit,
    vibrationStrength: Float,
    onVibrationStrengthChange: (Float) -> Unit,
    snoozeDuration: Float,
    onSnoozeDurationChange: (Float) -> Unit,
    selectedRingtoneUri: Uri?,
    onRingtoneChange: (Uri?) -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route
    val haptic = LocalHapticFeedback.current

    val scheduleViewModel: ScheduleViewModel = viewModel()
    val deadlineViewModel: DeadlineViewModel = viewModel()

    val scheduleItems by scheduleViewModel.allItems.collectAsState()
    val deadlineItems by deadlineViewModel.allDeadlines.collectAsState()

    var currentUser by remember { mutableStateOf<User?>(null) }
    var editingItem by remember { mutableStateOf<ScheduleItem?>(null) }
    var editingDeadline by remember { mutableStateOf<DeadlineItem?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    var hasUnsavedChanges by remember { mutableStateOf(false) }
    var showGlobalDiscardDialog by remember { mutableStateOf(false) }
    var pendingRoute by remember { mutableStateOf<String?>(null) }

    val onOpenSettings = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        showSettings = true
    }

    val showNavBar = currentDestination in listOf("dashboard", "weekly", "deadlines", "add", "add_deadline")
    val showTopBar = currentDestination in listOf("dashboard", "weekly", "deadlines")

    if (showGlobalDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showGlobalDiscardDialog = false },
            title = { Text("Discard Changes?") },
            text = { Text("You have unsaved changes. Discard and navigate?") },
            confirmButton = {
                TextButton(onClick = {
                    showGlobalDiscardDialog = false
                    hasUnsavedChanges = false
                    editingItem = null
                    editingDeadline = null
                    pendingRoute?.let { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }) { Text("Discard", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showGlobalDiscardDialog = false }) {
                    Text("Keep Editing")
                }
            }
        )
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (showTopBar) {
                    Surface(
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.9f),
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        TopBarSection()
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("splash") {
                        SplashScreen(onAnimationFinished = {
                            if (!arePermissionsGranted(context)) {
                                navController.navigate("permissions") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            } else {
                                navController.navigate("login") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        })
                    }

                    composable("permissions") {
                        PermissionScreen(onAllPermissionsGranted = {
                            navController.navigate("login") {
                                popUpTo("permissions") { inclusive = true }
                            }
                        })
                    }

                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = { user ->
                                currentUser = user
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToSignup = { navController.navigate("signup") },
                            onNavigateToForgotPassword = {},
                            onGoogleLogin = {
                                currentUser = User("google@user.com", "Google User", "N/A")
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("signup") {
                        SignupScreen(
                            onSignupSuccess = { user ->
                                currentUser = user
                                navController.navigate("dashboard") {
                                    popUpTo("signup") { inclusive = true }
                                }
                            },
                            onNavigateToLogin = { navController.navigate("login") }
                        )
                    }

                    composable("dashboard") {
                        val scrollState = rememberScrollState()
                        Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
                            DashboardScreen(
                                is24HourFormat = is24HourFormat,
                                scheduleItems = scheduleItems,
                                deadlineItems = deadlineItems,
                                onEditClass = { item ->
                                    editingItem = item
                                    navController.navigate("add")
                                },
                                onUpdateClass = { updated -> scheduleViewModel.update(updated) },
                                onDeleteClasses = { ids -> scheduleViewModel.deleteByIds(ids) },
                                onEditDeadline = { deadline ->
                                    editingDeadline = deadline
                                    navController.navigate("add_deadline")
                                },
                                onToggleDeadlineCompletion = { id, completed ->
                                    deadlineViewModel.updateCompletionStatus(id, completed)
                                },
                                onToggleDeadlineAlarm = { id, enabled ->
                                    deadlineViewModel.updateAlarmStatus(id, enabled)
                                }
                            )
                        }
                    }

                    composable("weekly") {
                        WeeklyScheduleScreen(
                            scheduleItems = scheduleItems,
                            is24HourFormat = is24HourFormat,
                            onEditClass = { item ->
                                editingItem = item
                                navController.navigate("add")
                            },
                            onUpdateClass = { updated -> scheduleViewModel.update(updated) },
                            onDeleteClasses = { ids -> scheduleViewModel.deleteByIds(ids) },
                            onSettingsClick = onOpenSettings
                        )
                    }

                    composable("deadlines") {
                        DeadlinesScreen(
                            deadlines = deadlineItems,
                            is24HourFormat = is24HourFormat,
                            onEditDeadline = { deadline ->
                                editingDeadline = deadline
                                navController.navigate("add_deadline")
                            },
                            onToggleCompletion = { id, completed ->
                                deadlineViewModel.updateCompletionStatus(id, completed)
                            },
                            onDeleteDeadlines = { ids -> deadlineViewModel.deleteByIds(ids) },
                            onToggleAlarm = { id, enabled ->
                                deadlineViewModel.updateAlarmStatus(id, enabled)
                            }
                        )
                    }

                    composable("add") {
                        AddEditClassScreen(
                            initialItem = editingItem,
                            is24HourFormat = is24HourFormat,
                            onHasChangesChanged = { hasUnsavedChanges = it },
                            onCancel = {
                                editingItem = null
                                hasUnsavedChanges = false
                                navController.popBackStack()
                            },
                            onAddClass = { newItem ->
                                if (editingItem != null) scheduleViewModel.update(newItem)
                                else scheduleViewModel.insert(newItem)
                                editingItem = null
                                hasUnsavedChanges = false
                                navController.navigate("dashboard") {
                                    popUpTo("dashboard") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("add_deadline") {
                        AddEditDeadlineScreen(
                            initialItem = editingDeadline,
                            is24HourFormat = is24HourFormat,
                            onHasChangesChanged = { hasUnsavedChanges = it },
                            onCancel = {
                                editingDeadline = null
                                hasUnsavedChanges = false
                                navController.popBackStack()
                            },
                            onSave = { newItem ->
                                if (editingDeadline != null) deadlineViewModel.update(newItem)
                                else deadlineViewModel.insert(newItem)
                                editingDeadline = null
                                hasUnsavedChanges = false
                                navController.navigate("deadlines") {
                                    popUpTo("deadlines") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }

        if (showNavBar) {
            FloatingNavBar(
                navController = navController,
                isEditingItem = editingItem != null,
                isEditingDeadline = editingDeadline != null,
                hasUnsavedChanges = hasUnsavedChanges,
                onAddClick = {
                    editingItem = null
                    editingDeadline = null
                },
                onInterceptNavigation = { route ->
                    pendingRoute = route
                    showGlobalDiscardDialog = true
                },
                onSettingsClick = onOpenSettings
            )
        }

        if (showSettings) {
            SettingsDialog(
                onDismiss = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showSettings = false
                },
                currentDarkMode = currentDarkMode,
                onDarkModeChange = onDarkModeChange,
                currentAppTheme = currentAppTheme,  // ✅ FIXED: was `appTheme`
                onAppThemeChange = onAppThemeChange,
                is24HourFormat = is24HourFormat,
                onTimeFormatChange = onTimeFormatChange,
                sleepRemindersEnabled = sleepRemindersEnabled,
                onSleepRemindersChange = onSleepRemindersChange,
                requiredSleepHours = requiredSleepHours,
                onRequiredSleepHoursChange = onRequiredSleepHoursChange,
                nightBeforeReminderTime = nightBeforeReminderTime,
                onNightBeforeReminderTimeChange = onNightBeforeReminderTimeChange,
                vibrationStrength = vibrationStrength,
                onVibrationStrengthChange = onVibrationStrengthChange,
                snoozeDuration = snoozeDuration,
                onSnoozeDurationChange = onSnoozeDurationChange,
                selectedRingtoneUri = selectedRingtoneUri,
                onRingtoneChange = onRingtoneChange,
                accountName = currentUser?.name ?: "Guest",
                onLogout = {
                    currentUser = null
                    showSettings = false
                    navController.navigate("login") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// FLOATING NAV BAR
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun BoxScope.FloatingNavBar(
    navController: NavController,
    isEditingItem: Boolean,
    isEditingDeadline: Boolean,
    hasUnsavedChanges: Boolean,
    onAddClick: () -> Unit,
    onInterceptNavigation: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route
    val haptic = LocalHapticFeedback.current
    var showAddMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .zIndex(2f)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = RoundedCornerShape(36.dp),
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dashboard
                NavIcon(
                    icon = Icons.Default.Dashboard,
                    label = "Home",
                    isSelected = currentDestination == "dashboard",
                    onClick = {
                        if (hasUnsavedChanges) onInterceptNavigation("dashboard")
                        else {
                            navController.navigate("dashboard") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )

                // Weekly
                NavIcon(
                    icon = Icons.Default.CalendarViewWeek,
                    label = "Weekly",
                    isSelected = currentDestination == "weekly",
                    onClick = {
                        if (hasUnsavedChanges) onInterceptNavigation("weekly")
                        else {
                            navController.navigate("weekly") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )

                // Spacer for Fab center
                Spacer(Modifier.width(60.dp))

                // Deadlines
                NavIcon(
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    label = "Tasks",
                    isSelected = currentDestination == "deadlines",
                    onClick = {
                        if (hasUnsavedChanges) onInterceptNavigation("deadlines")
                        else {
                            navController.navigate("deadlines") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )

                // Settings
                NavIcon(
                    icon = Icons.Default.Settings,
                    label = "Settings",
                    isSelected = false,
                    onClick = {
                        onSettingsClick()
                    }
                )
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showAddMenu = !showAddMenu
            },
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-36).dp)
                .size(64.dp),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
        ) {
            Icon(
                if (showAddMenu) Icons.Default.Close else Icons.Default.Add,
                null,
                modifier = Modifier.size(32.dp)
            )
        }

        // Add Menu
        AnimatedVisibility(
            visible = showAddMenu,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-110).dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceColorAtElevation(12.dp),
                tonalElevation = 12.dp,
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            showAddMenu = false
                            onAddClick()
                            navController.navigate("add")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Class, null)
                        Spacer(Modifier.width(12.dp))
                        Text("Add New Class", fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = {
                            showAddMenu = false
                            onAddClick()
                            navController.navigate("add_deadline")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.EditCalendar, null)
                        Spacer(Modifier.width(12.dp))
                        Text("Add Deadline", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NavIcon(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    val iconSize = if (isSelected) 28.dp else 24.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(iconSize)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun TopBarSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "SmartBell",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = (-1).sp
            )
            Text(
                "Your academic companion",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun arePermissionsGranted(context: Context): Boolean {
    val notificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else true

    val exactAlarmPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.canScheduleExactAlarms()
    } else true

    return notificationPermission && exactAlarmPermission
}