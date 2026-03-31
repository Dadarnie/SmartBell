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
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartbell.data.*
import com.example.smartbell.ui.*
import com.example.smartbell.ui.theme.AppTheme
import com.example.smartbell.ui.theme.SmartBellTheme
import kotlinx.coroutines.launch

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
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }

    val scheduleViewModel: ScheduleViewModel = viewModel()
    val deadlineViewModel: DeadlineViewModel = viewModel()

    val scheduleItems by scheduleViewModel.allItems.collectAsState()
    val deadlineItems by deadlineViewModel.allDeadlines.collectAsState()

    var currentUser by remember { mutableStateOf<User?>(null) }

    // Sync ViewModels with current user's email
    LaunchedEffect(currentUser) {
        val email = currentUser?.email
        scheduleViewModel.setUserEmail(email)
        deadlineViewModel.setUserEmail(email)
    }

    var editingItem by remember { mutableStateOf<ScheduleItem?>(null) }
    var editingDeadline by remember { mutableStateOf<DeadlineItem?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    var hasUnsavedChanges by remember { mutableStateOf(false) }
    var showGlobalDiscardDialog by remember { mutableStateOf(false) }
    var pendingRoute by remember { mutableStateOf<String?>(null) }

    var showLogoutDialog by remember { mutableStateOf(false) }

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

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Confirm Logout") },
            text = { Text("Are you sure you want to logout of your account?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    currentUser = null
                    sessionManager.clearSession()
                    showSettings = false
                    navController.navigate("login") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = true
                        }
                    }
                }) { Text("Logout", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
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
                            scope.launch {
                                if (!arePermissionsGranted(context)) {
                                    navController.navigate("permissions") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                } else {
                                    val savedEmail = sessionManager.getUserEmail()
                                    if (savedEmail != null) {
                                        val user = AppDatabase.getDatabase(context).userDao().getUserByEmail(savedEmail)
                                        if (user != null) {
                                            currentUser = user
                                            navController.navigate("dashboard") {
                                                popUpTo("splash") { inclusive = true }
                                            }
                                        } else {
                                            navController.navigate("login") {
                                                popUpTo("splash") { inclusive = true }
                                            }
                                        }
                                    } else {
                                        navController.navigate("login") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                }
                            }
                        })
                    }

                    composable("permissions") {
                        PermissionScreen(onAllPermissionsGranted = {
                            scope.launch {
                                val savedEmail = sessionManager.getUserEmail()
                                if (savedEmail != null) {
                                    val user = AppDatabase.getDatabase(context).userDao().getUserByEmail(savedEmail)
                                    if (user != null) {
                                        currentUser = user
                                        navController.navigate("dashboard") {
                                            popUpTo("permissions") { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate("login") {
                                            popUpTo("permissions") { inclusive = true }
                                        }
                                    }
                                } else {
                                    navController.navigate("login") {
                                        popUpTo("permissions") { inclusive = true }
                                    }
                                }
                            }
                        })
                    }

                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = { user ->
                                currentUser = user
                                sessionManager.saveUserEmail(user.email)
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToSignup = { navController.navigate("signup") },
                            onNavigateToForgotPassword = {}
                        )
                    }

                    composable("signup") {
                        SignupScreen(
                            onSignupSuccess = { user ->
                                currentUser = user
                                sessionManager.saveUserEmail(user.email)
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
                            userEmail = currentUser?.email ?: "",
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
                            userEmail = currentUser?.email ?: "",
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
                currentAppTheme = currentAppTheme,
                onAppThemeChange = onAppThemeChange,
                is24HourFormat = is24HourFormat,
                onTimeFormatChange = onTimeFormatChange,
                sleepRemindersEnabled = sleepRemindersEnabled,
                onSleepRemindersChange = onSleepRemindersChange,
                requiredSleepHours = requiredSleepHours,
                onRequiredSleepHoursChange = (onRequiredSleepHoursChange),
                nightBeforeReminderTime = nightBeforeReminderTime,
                onNightBeforeReminderTimeChange = (onNightBeforeReminderTimeChange),
                vibrationStrength = vibrationStrength,
                onVibrationStrengthChange = (onVibrationStrengthChange),
                snoozeDuration = snoozeDuration,
                onSnoozeDurationChange = (onSnoozeDurationChange),
                selectedRingtoneUri = selectedRingtoneUri,
                onRingtoneChange = (onRingtoneChange),
                accountName = currentUser?.name ?: "Guest",
                onLogout = {
                    showLogoutDialog = true
                }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// FLOATING NAV BAR
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun FloatingNavBar(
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
    var showAddMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 56.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Custom Animated Menu
        AnimatedVisibility(
            visible = showAddMenu,
            enter = scaleIn(transformOrigin = TransformOrigin(0.5f, 1f)) + fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = scaleOut(transformOrigin = TransformOrigin(0.5f, 1f)) + fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
            modifier = Modifier.padding(bottom = 80.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(8.dp).width(IntrinsicSize.Min)) {
                    AddMenuItem(
                        icon = Icons.Default.School,
                        label = "Add Class",
                        onClick = {
                            showAddMenu = false
                            onAddClick()
                            navController.navigate("add")
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    AddMenuItem(
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        label = "Add Task",
                        onClick = {
                            showAddMenu = false
                            onAddClick()
                            navController.navigate("add_deadline")
                        }
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .height(64.dp)
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NavIconButton(
                    icon = Icons.Default.Dashboard,
                    label = "Home",
                    isSelected = currentDestination == "dashboard",
                    onClick = {
                        showAddMenu = false
                        if (hasUnsavedChanges) onInterceptNavigation("dashboard")
                        else navController.navigate("dashboard") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavIconButton(
                    icon = Icons.Default.CalendarViewWeek,
                    label = "Weekly",
                    isSelected = currentDestination == "weekly",
                    onClick = {
                        showAddMenu = false
                        if (hasUnsavedChanges) onInterceptNavigation("weekly")
                        else navController.navigate("weekly") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )

                // Central Add Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                )
                            )
                        )
                        .clickable {
                            if (isEditingItem || isEditingDeadline) {
                                if (isEditingItem) navController.navigate("add")
                                else navController.navigate("add_deadline")
                            } else {
                                showAddMenu = !showAddMenu
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isEditingItem || isEditingDeadline) Icons.Default.Edit else Icons.Default.Add,
                        contentDescription = "Add",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                NavIconButton(
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    label = "Tasks",
                    isSelected = currentDestination == "deadlines",
                    onClick = {
                        showAddMenu = false
                        if (hasUnsavedChanges) onInterceptNavigation("deadlines")
                        else navController.navigate("deadlines") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavIconButton(
                    icon = Icons.Default.Settings,
                    label = "Settings",
                    isSelected = false,
                    onClick = {
                        showAddMenu = false
                        onSettingsClick()
                    }
                )
            }
        }
    }
}

@Composable
fun AddMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
fun NavIconButton(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .width(56.dp)
            .fillMaxHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        if (isSelected) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(contentColor)
            )
        }
    }
}

@Composable
fun TopBarSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(
            text = "SmartBell",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Academic Assistant",
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}

private fun arePermissionsGranted(context: Context): Boolean {
    val permissions = mutableListOf<String>()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        permissions.add(Manifest.permission.POST_NOTIFICATIONS)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (!alarmManager.canScheduleExactAlarms()) return false
    }

    return permissions.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
}
