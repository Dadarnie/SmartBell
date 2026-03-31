package com.example.smartbell.ui

import android.app.AlarmManager
import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.smartbell.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsDialog(
    onDismiss: () -> Unit,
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
    onRingtoneChange: (Uri?) -> Unit,
    accountName: String,
    onLogout: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var testCountdown by remember { mutableStateOf(0) }

    val selectedRingtoneName = remember(selectedRingtoneUri) {
        if (selectedRingtoneUri != null) {
            try {
                RingtoneManager.getRingtone(context, selectedRingtoneUri).getTitle(context)
            } catch (e: Exception) {
                "Default Alarm"
            }
        } else {
            "Default Alarm"
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            onRingtoneChange(uri)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(
                1.5.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = { performHapticFeedback(haptic, vibrationStrength); onDismiss() },
                        modifier = Modifier.background(
                            MaterialTheme.colorScheme.surfaceVariant, CircleShape
                        )
                    ) {
                        Icon(
                            Icons.Default.Close, "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // ── ACCOUNT ──────────────────────────────────────────────
                    SettingsSectionHeader("ACCOUNT")
                    SettingsSectionContainer {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AccountCircle, null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(
                                    accountName,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "Logged in",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── APPEARANCE ───────────────────────────────────────────
                    SettingsSectionHeader("APPEARANCE")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppearanceCard(
                            "Light", Icons.Default.LightMode,
                            currentDarkMode == false, vibrationStrength, Modifier.weight(1f)
                        ) { onDarkModeChange(false) }
                        AppearanceCard(
                            "Dark", Icons.Default.DarkMode,
                            currentDarkMode == true, vibrationStrength, Modifier.weight(1f)
                        ) { onDarkModeChange(true) }
                        AppearanceCard(
                            "System", Icons.Default.SettingsSuggest,
                            currentDarkMode == null, vibrationStrength, Modifier.weight(1f)
                        ) { onDarkModeChange(null) }
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── ALARM CONFIGURATION ──────────────────────────────────
                    SettingsSectionHeader("ALARM CONFIGURATION")
                    SettingsSectionContainer {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Ringtone picker
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        val intent = Intent(
                                            RingtoneManager.ACTION_RINGTONE_PICKER
                                        ).apply {
                                            putExtra(
                                                RingtoneManager.EXTRA_RINGTONE_TYPE,
                                                RingtoneManager.TYPE_ALARM
                                            )
                                            putExtra(
                                                RingtoneManager.EXTRA_RINGTONE_TITLE,
                                                "Select Alarm Sound"
                                            )
                                            putExtra(
                                                RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                                selectedRingtoneUri
                                            )
                                            putExtra(
                                                RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT,
                                                true
                                            )
                                            putExtra(
                                                RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT,
                                                false
                                            )
                                        }
                                        ringtonePickerLauncher.launch(intent)
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Alarm Sound",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        selectedRingtoneName,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Icon(
                                    Icons.Default.ChevronRight, null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            // Snooze
                            Column {
                                Text(
                                    "Snooze Duration: ${snoozeDuration.toInt()} mins",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Slider(
                                    value = snoozeDuration,
                                    onValueChange = { onSnoozeDurationChange(it) },
                                    valueRange = 5f..30f,
                                    steps = 4,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            // Test alarm button
                            Button(
                                onClick = {
                                    performHapticFeedback(haptic, vibrationStrength)
                                    val am = context.getSystemService(
                                        Context.ALARM_SERVICE
                                    ) as AlarmManager
                                    val triggerTime = System.currentTimeMillis() + 5_000L
                                    val intent = Intent(
                                        "com.example.smartbell.ACTION_ALARM"
                                    ).apply {
                                        setPackage(context.packageName)
                                        putExtra("CLASS_NAME", "Test Alarm (5s)")
                                        putExtra("RINGTONE_URI", selectedRingtoneUri?.toString())
                                        putExtra("SNOOZE_DURATION", snoozeDuration.toInt())
                                    }
                                    val pi = PendingIntent.getBroadcast(
                                        context, 9999, intent,
                                        PendingIntent.FLAG_UPDATE_CURRENT or
                                                PendingIntent.FLAG_IMMUTABLE
                                    )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                        am.canScheduleExactAlarms()
                                    ) {
                                        am.setExactAndAllowWhileIdle(
                                            AlarmManager.RTC_WAKEUP, triggerTime, pi
                                        )
                                    } else {
                                        am.setAndAllowWhileIdle(
                                            AlarmManager.RTC_WAKEUP, triggerTime, pi
                                        )
                                    }
                                    scope.launch {
                                        for (i in 5 downTo 1) {
                                            testCountdown = i; delay(1_000)
                                        }
                                        testCountdown = 0
                                    }
                                },
                                enabled = testCountdown == 0,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    if (testCountdown > 0) Icons.Default.Timer
                                    else Icons.Default.AlarmOn, null
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (testCountdown > 0) "Triggering in ${testCountdown}s..."
                                    else "Test Alarm System",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── THEME ENGINE ─────────────────────────────────────────
                    SettingsSectionHeader("THEME ENGINE")
                    SettingsSectionContainer(padding = 8.dp) {
                        Column {
                            ThemeToggleItem(
                                "Material You", "Dynamic colors",
                                Icons.Default.Palette, Color.Transparent,
                                vibrationStrength, currentAppTheme == AppTheme.DYNAMIC
                            ) { onAppThemeChange(AppTheme.DYNAMIC) }
                            ThemeToggleItem(
                                "Classic", "Signature palette",
                                Icons.Default.ColorLens, Color(0xFF6750A4),
                                vibrationStrength, currentAppTheme == AppTheme.DEFAULT
                            ) { onAppThemeChange(AppTheme.DEFAULT) }
                            ThemeToggleItem(
                                "Ocean", "Deep blue shades",
                                Icons.Default.WaterDrop, Color(0xFF0061A4),
                                vibrationStrength, currentAppTheme == AppTheme.OCEAN
                            ) { onAppThemeChange(AppTheme.OCEAN) }
                            ThemeToggleItem(
                                "Forest", "Natural greens",
                                Icons.Default.Forest, Color(0xFF006D3B),
                                vibrationStrength, currentAppTheme == AppTheme.FOREST
                            ) { onAppThemeChange(AppTheme.FOREST) }
                            ThemeToggleItem(
                                "Rose", "Sunset pinks",
                                Icons.Default.WbTwilight, Color(0xFF9C4278),
                                vibrationStrength, currentAppTheme == AppTheme.ROSE
                            ) { onAppThemeChange(AppTheme.ROSE) }
                            ThemeToggleItem(
                                "Amber", "Golden warmth",
                                Icons.Default.LightMode, Color(0xFF765B00),
                                vibrationStrength, currentAppTheme == AppTheme.AMBER
                            ) { onAppThemeChange(AppTheme.AMBER) }
                            ThemeToggleItem(
                                "Lavender", "Soft purples",
                                Icons.Default.AutoAwesome, Color(0xFF8E4990),
                                vibrationStrength, currentAppTheme == AppTheme.LAVENDER
                            ) { onAppThemeChange(AppTheme.LAVENDER) }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── NOTIFICATIONS ────────────────────────────────────────
                    SettingsSectionHeader("NOTIFICATIONS")
                    SettingsSectionContainer {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Sleep Reminders",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Bedtime alerts",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = sleepRemindersEnabled,
                                    onCheckedChange = {
                                        performHapticFeedback(haptic, vibrationStrength)
                                        onSleepRemindersChange(it)
                                    }
                                )
                            }
                            if (sleepRemindersEnabled) {
                                Spacer(Modifier.height(24.dp))
                                Text(
                                    "Required Sleep: ${requiredSleepHours.toInt()} hours",
                                    fontSize = 14.sp
                                )
                                Slider(
                                    value = requiredSleepHours,
                                    onValueChange = {
                                        haptic.performHapticFeedback(
                                            HapticFeedbackType.TextHandleMove
                                        )
                                        onRequiredSleepHoursChange(it)
                                    },
                                    valueRange = 4f..12f,
                                    steps = 7,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Spacer(Modifier.height(16.dp))
                                val h = nightBeforeReminderTime.toInt()
                                val t = if (h >= 12) "${if (h > 12) h - 12 else 12} PM"
                                else "${if (h == 0) 12 else h} AM"
                                Text("Night-Before Reminder: $t", fontSize = 14.sp)
                                Slider(
                                    value = nightBeforeReminderTime,
                                    onValueChange = {
                                        haptic.performHapticFeedback(
                                            HapticFeedbackType.TextHandleMove
                                        )
                                        onNightBeforeReminderTimeChange(it)
                                    },
                                    valueRange = 18f..23f,
                                    steps = 4,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── HAPTIC FEEDBACK ──────────────────────────────────────
                    SettingsSectionHeader("HAPTIC FEEDBACK")
                    SettingsSectionContainer {
                        Column {
                            val level = (vibrationStrength * 3).roundToInt()
                            val strengthText = when (level) {
                                0 -> "Off"
                                1 -> "Soft"
                                2 -> "Medium"
                                else -> "Strong"
                            }
                            Text(
                                "Vibration Strength: $strengthText",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Slider(
                                value = vibrationStrength,
                                onValueChange = { newVal ->
                                    if ((newVal * 3).roundToInt() !=
                                        (vibrationStrength * 3).roundToInt()
                                    ) {
                                        if (newVal > 0f) haptic.performHapticFeedback(
                                            HapticFeedbackType.TextHandleMove
                                        )
                                    }
                                    onVibrationStrengthChange(newVal)
                                },
                                steps = 2,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    // ── LOGOUT ───────────────────────────────────────────────
                    Button(
                        onClick = {
                            performHapticFeedback(haptic, vibrationStrength)
                            onLogout()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null)
                        Spacer(Modifier.width(12.dp))
                        Text("Logout", fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(140.dp))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SETTINGS SUB-COMPOSABLES
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
fun SettingsSectionContainer(
    padding: androidx.compose.ui.unit.Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
        ),
        modifier = Modifier.padding(vertical = 12.dp)
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

@Composable
fun AppearanceCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    vibrationStrength: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.5.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
        ),
        onClick = { performHapticFeedback(haptic, vibrationStrength); onClick() }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                icon, null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ThemeToggleItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    themeColor: Color,
    vibrationStrength: Float,
    selected: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { performHapticFeedback(haptic, vibrationStrength); onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary
                else themeColor.takeIf { it != Color.Transparent }
                    ?: MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(
                subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
