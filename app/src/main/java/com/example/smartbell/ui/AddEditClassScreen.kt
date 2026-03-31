package com.example.smartbell.ui

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.smartbell.alarm.AlarmReceiver
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditClassScreen(
    initialItem: ScheduleItem? = null,
    userEmail: String,
    is24HourFormat: Boolean,
    onHasChangesChanged: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onAddClass: (ScheduleItem) -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var room by remember { mutableStateOf(initialItem?.room ?: "") }
    var professor by remember { mutableStateOf(initialItem?.professor ?: "") }
    var startTime by remember { mutableStateOf(initialItem?.startTime ?: "09:00") }
    var endTime by remember { mutableStateOf(initialItem?.endTime ?: "10:30") }
    var selectedDays by remember {
        mutableStateOf<Set<String>>(initialItem?.days?.toSet() ?: emptySet())
    }
    var notes by remember { mutableStateOf(initialItem?.notes ?: "") }
    var reminderEnabled by remember { mutableStateOf(initialItem?.isEnabled ?: true) }
    var alarmValue by remember { mutableStateOf(initialItem?.alarmValue ?: "10") }
    var itemsToBring by remember {
        mutableStateOf(initialItem?.itemsToBring ?: emptyList())
    }

    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var newItemName by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf("") }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val hasChanges = remember(
        name, room, professor, startTime, endTime,
        selectedDays, notes, reminderEnabled, alarmValue, itemsToBring
    ) {
        initialItem == null ||
                name != initialItem.name ||
                room != initialItem.room ||
                professor != initialItem.professor ||
                startTime != initialItem.startTime ||
                endTime != initialItem.endTime ||
                selectedDays != initialItem.days.toSet() ||
                notes != initialItem.notes ||
                reminderEnabled != initialItem.isEnabled ||
                alarmValue != initialItem.alarmValue ||
                itemsToBring != initialItem.itemsToBring
    }

    LaunchedEffect(hasChanges) { onHasChangesChanged(hasChanges) }

    BackHandler {
        if (hasChanges) showDiscardDialog = true else onCancel()
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard Changes?") },
            text = { Text("You have unsaved changes. Are you sure you want to exit?") },
            confirmButton = {
                TextButton(onClick = { onCancel() }) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("Keep Editing") }
            }
        )
    }

    if (showStartTimePicker) {
        val startParts = startTime.split(":")
        val startHour = startParts.getOrNull(0)?.toIntOrNull() ?: 9
        val startMinute = startParts.getOrNull(1)?.toIntOrNull() ?: 0
        val state = rememberTimePickerState(
            initialHour = startHour,
            initialMinute = startMinute,
            is24Hour = is24HourFormat
        )
        TimePickerDialog(
            onDismiss = { showStartTimePicker = false },
            onConfirm = {
                startTime = "%02d:%02d".format(state.hour, state.minute)
                showStartTimePicker = false
            }
        ) { TimePicker(state = state) }
    }

    if (showEndTimePicker) {
        val endParts = endTime.split(":")
        val endHour = endParts.getOrNull(0)?.toIntOrNull() ?: 10
        val endMinute = endParts.getOrNull(1)?.toIntOrNull() ?: 30
        val state = rememberTimePickerState(
            initialHour = endHour,
            initialMinute = endMinute,
            is24Hour = is24HourFormat
        )
        TimePickerDialog(
            onDismiss = { showEndTimePicker = false },
            onConfirm = {
                endTime = "%02d:%02d".format(state.hour, state.minute)
                showEndTimePicker = false
            }
        ) { TimePicker(state = state) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (initialItem == null) "Add Class" else "Edit Class",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (hasChanges) showDiscardDialog = true else onCancel()
                    }) {
                        Icon(Icons.Default.Close, "Close")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val errors = mutableListOf<String>()
                            if (name.isBlank()) errors.add("Name")
                            if (selectedDays.isEmpty()) errors.add("Days")
                            if (errors.isEmpty()) {
                                val item = ScheduleItem(
                                    id = initialItem?.id ?: UUID.randomUUID().toString(),
                                    userEmail = userEmail,
                                    name = name.trim(),
                                    room = room.trim(),
                                    professor = professor.trim(),
                                    startTime = startTime,
                                    endTime = endTime,
                                    days = selectedDays.toList(),
                                    notes = notes.trim(),
                                    alarmValue = alarmValue,
                                    itemsToBring = itemsToBring,
                                    isEnabled = reminderEnabled,
                                    color = initialItem?.color ?: Color.Gray.toArgb()
                                )
                                scheduleAlarmsForClass(context, item)
                                onAddClass(item)
                            } else {
                                validationMessage =
                                    "Please fill in: ${errors.joinToString(", ")}"
                            }
                        },
                        enabled = hasChanges
                    ) {
                        Text(
                            "Save",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            if (validationMessage.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        validationMessage,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Reminders
            FormSection(title = "Reminders", icon = Icons.Default.Notifications) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enable Alarms", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    "An alarm will ring at class start and early if set.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = reminderEnabled,
                                onCheckedChange = { reminderEnabled = it }
                            )
                        }
                        if (reminderEnabled) {
                            val leads = remember(alarmValue) {
                                alarmValue.split(",").filter { it.isNotBlank() }.mapNotNull { it.toIntOrNull() }
                            }

                            leads.forEachIndexed { index, lead ->
                                ReminderItemRow(
                                    minutes = lead,
                                    onRemove = {
                                        val newList = leads.toMutableList().apply { removeAt(index) }
                                        alarmValue = newList.joinToString(",")
                                    },
                                    onUpdate = { newValue ->
                                        val newList = leads.toMutableList().apply { this[index] = newValue }
                                        alarmValue = newList.joinToString(",")
                                    }
                                )
                            }

                            TextButton(
                                onClick = {
                                    val newList = leads.toMutableList().apply { add(10) }
                                    alarmValue = newList.joinToString(",")
                                },
                                modifier = Modifier.align(Alignment.Start)
                            ) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Add Reminder")
                            }
                        }
                    }
                }
            }

            // General Info
            FormSection(title = "General Info", icon = Icons.Default.Info) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                if (name.isNotBlank() && validationMessage.contains("Name"))
                                    validationMessage = ""
                            },
                            label = { Text("Subject / Class Name *") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            isError = validationMessage.contains("Name")
                        )
                        OutlinedTextField(
                            value = room,
                            onValueChange = { room = it },
                            label = { Text("Room / Location") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = professor,
                            onValueChange = { professor = it },
                            label = { Text("Professor") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }

            // Schedule
            FormSection(title = "Schedule", icon = Icons.Default.Event) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedCard(
                                onClick = { showStartTimePicker = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        "Start",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        formatTimeForDisplay(startTime, is24HourFormat),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            OutlinedCard(
                                onClick = { showEndTimePicker = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        "End",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        formatTimeForDisplay(endTime, is24HourFormat),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Text(
                            "Days of the Week *",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (validationMessage.contains("Day"))
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Monday", "Tuesday", "Wednesday",
                                "Thursday", "Friday", "Saturday", "Sunday"
                            ).forEach { day ->
                                val isSelected = selectedDays.contains(day)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedDays =
                                            if (isSelected) selectedDays - day else selectedDays + day
                                        if (selectedDays.isNotEmpty() && validationMessage.contains("Day"))
                                            validationMessage = ""
                                    },
                                    label = { Text(day.take(3)) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // What to Bring
            FormSection(title = "What to Bring", icon = Icons.Default.Checklist) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = newItemName,
                            onValueChange = { newItemName = it },
                            label = { Text("Add Item") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            trailingIcon = {
                                IconButton(onClick = {
                                    if (newItemName.isNotBlank()) {
                                        itemsToBring = itemsToBring + (newItemName.trim() to false)
                                        newItemName = ""
                                    }
                                }) {
                                    Icon(
                                        Icons.Default.AddCircle,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                if (newItemName.isNotBlank()) {
                                    itemsToBring = itemsToBring + (newItemName.trim() to false)
                                    newItemName = ""
                                }
                            })
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            itemsToBring.forEachIndexed { index, (itemName, isDone) ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isDone,
                                            onCheckedChange = { checked ->
                                                itemsToBring = itemsToBring.toMutableList().also {
                                                    it[index] = itemName to checked
                                                }
                                            }
                                        )
                                        Text(
                                            itemName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f),
                                            textDecoration = if (isDone) TextDecoration.LineThrough else null,
                                            color = if (isDone) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                                        )
                                        IconButton(onClick = {
                                            itemsToBring =
                                                itemsToBring.filterIndexed { i, _ -> i != index }
                                        }) {
                                            Icon(
                                                Icons.Default.Close,
                                                null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notes
            FormSection(
                title = "Notes",
                icon = Icons.AutoMirrored.Filled.Notes
            ) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Extra Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ALARM SCHEDULING FOR CLASSES
// ─────────────────────────────────────────────────────────────────────────────

fun scheduleAlarmsForClass(context: Context, item: ScheduleItem) {
    if (!item.isEnabled) {
        cancelAlarmsForClass(context, item)
        return
    }
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val prefs = context.getSharedPreferences("smartbell_prefs", Context.MODE_PRIVATE)
    val ringtoneUri = prefs.getString("ringtone_uri", null)
    val snoozeDuration = prefs.getFloat("vibration_strength", 0.5f).toInt() // Example mapping

    val leads = item.alarmValue
        .split(",")
        .filter { it.isNotBlank() }
        .mapNotNull { it.toIntOrNull() }
        .toMutableList()
    leads.add(0) // exact-start alarm

    // Schedule for each selected day
    item.days.forEach { day ->
        val dayIndices = listOf(
            "Sunday", "Monday", "Tuesday", "Wednesday",
            "Thursday", "Friday", "Saturday"
        )
        val dayIndex = dayIndices.indexOf(day) + 1  // Calendar.SUNDAY = 1

        leads.distinct().forEach { leadMinutes ->
            scheduleSingleClassAlarm(
                context, alarmManager, item, dayIndex,
                item.startTime, leadMinutes, ringtoneUri, snoozeDuration
            )
        }
    }
}

private fun scheduleSingleClassAlarm(
    context: Context,
    alarmManager: AlarmManager,
    item: ScheduleItem,
    dayOfWeek: Int,
    startTime: String,
    leadMinutes: Int,
    ringtoneUri: String?,
    snoozeDuration: Int
) {
    val parts = startTime.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: return

    val calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, dayOfWeek)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute - leadMinutes)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) {
            add(Calendar.WEEK_OF_YEAR, 1)
        }
    }

    val intent = Intent(context, AlarmReceiver::class.java).apply {
        action = "com.example.smartbell.ACTION_ALARM"
        putExtra("CLASS_NAME", item.name)
        putExtra("CLASS_ID", item.id)
        putExtra("RINGTONE_URI", ringtoneUri)
        putExtra("SNOOZE_DURATION", snoozeDuration)
    }

    val requestCode = (item.id.hashCode() xor (dayOfWeek * 1000) xor leadMinutes)
    val pendingIntent = PendingIntent.getBroadcast(
        context, requestCode, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
            )
        }
    } else {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
        )
    }
}

fun cancelAlarmsForClass(context: Context, item: ScheduleItem) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val dayIndices = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday",
        "Thursday", "Friday", "Saturday"
    )
    val leads = item.alarmValue
        .split(",")
        .filter { it.isNotBlank() }
        .mapNotNull { it.toIntOrNull() }
        .toMutableList()
    leads.add(0)

    item.days.forEach { day ->
        val dayIndex = dayIndices.indexOf(day) + 1
        leads.distinct().forEach { lead ->
            val requestCode = (item.id.hashCode() xor (dayIndex * 1000) xor lead)
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = "com.example.smartbell.ACTION_ALARM"
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }
}
