package com.example.smartbell.ui

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.smartbell.alarm.AlarmReceiver
import com.example.smartbell.data.DeadlineItem
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DeadlinesScreen(
    deadlines: List<DeadlineItem>,
    is24HourFormat: Boolean,
    onEditDeadline: (DeadlineItem) -> Unit,
    onToggleCompletion: (String, Boolean) -> Unit,
    onDeleteDeadlines: (List<String>) -> Unit,
    onToggleAlarm: (String, Boolean) -> Unit
) {
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val sortedDeadlines = deadlines.sortedWith(
        compareBy<DeadlineItem> { it.isCompleted }
            .thenByDescending { it.priority }
            .thenBy { it.dueDate }
    )

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Deadlines",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            if (selectedIds.isNotEmpty()) {
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Default.Delete, "Delete selected", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (sortedDeadlines.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No deadlines yet!", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(sortedDeadlines, key = { it.id }) { deadline ->
                    DeadlineCard(
                        deadline = deadline,
                        isSelected = selectedIds.contains(deadline.id),
                        is24HourFormat = is24HourFormat,
                        onToggleSelect = {
                            selectedIds = if (selectedIds.contains(deadline.id)) {
                                selectedIds - deadline.id
                            } else {
                                selectedIds + deadline.id
                            }
                        },
                        onEdit = { onEditDeadline(deadline) },
                        onToggleCompletion = { onToggleCompletion(deadline.id, it) },
                        onToggleAlarm = { onToggleAlarm(deadline.id, it) }
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Deadlines?") },
            text = { Text("Are you sure you want to delete ${selectedIds.size} deadlines?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteDeadlines(selectedIds.toList())
                    selectedIds = emptySet()
                    showDeleteDialog = false
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DeadlineCard(
    deadline: DeadlineItem,
    isSelected: Boolean,
    is24HourFormat: Boolean,
    onToggleSelect: () -> Unit,
    onEdit: () -> Unit,
    onToggleCompletion: (Boolean) -> Unit,
    onToggleAlarm: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val color = when (deadline.priority) {
        2 -> Color(0xFFE57373) // High - Red
        1 -> Color(0xFFFFB74D) // Medium - Orange
        else -> Color(0xFF81C784) // Low - Green
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = { onEdit() },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleSelect()
                }
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = deadline.isCompleted,
                onCheckedChange = { onToggleCompletion(it) }
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(8.dp).padding(end = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(shape = RoundedCornerShape(4.dp), color = color, modifier = Modifier.fillMaxSize()) {}
                    }
                    Text(
                        text = deadline.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (deadline.isCompleted) TextDecoration.LineThrough else null,
                        color = if (deadline.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "${deadline.category} • ${SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(deadline.dueDate))} @ ${formatTimeForDisplay(deadline.dueTime, is24HourFormat)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { onToggleAlarm(!deadline.isEnabled) }) {
                Icon(
                    imageVector = if (deadline.isEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                    contentDescription = "Toggle Alarm",
                    tint = if (deadline.isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDeadlineScreen(
    initialItem: DeadlineItem? = null,
    userEmail: String,
    is24HourFormat: Boolean,
    onHasChangesChanged: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onSave: (DeadlineItem) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val prefs = remember {
        context.getSharedPreferences("smartbell_prefs", Context.MODE_PRIVATE)
    }
    val strength = prefs.getFloat("vibration_strength", 0.5f)

    var title by remember { mutableStateOf(initialItem?.title ?: "") }
    var description by remember { mutableStateOf(initialItem?.description ?: "") }
    var dueDate by remember { mutableLongStateOf(initialItem?.dueDate ?: System.currentTimeMillis()) }
    var dueTime by remember { mutableStateOf(initialItem?.dueTime ?: "12:00") }
    var priority by remember { mutableIntStateOf(initialItem?.priority ?: 1) }
    var category by remember { mutableStateOf(initialItem?.category ?: "Assignment") }
    var alarmValue by remember { mutableStateOf(initialItem?.alarmValue ?: "10") }
    var isEnabled by remember { mutableStateOf(initialItem?.isEnabled ?: true) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf("") }

    val categories = listOf("Assignment", "Activity", "Project", "Exam", "Quiz", "Other")
    var expanded by remember { mutableStateOf(false) }

    val hasChanges = remember(
        title, description, dueDate, dueTime, priority, category, alarmValue, isEnabled
    ) {
        initialItem == null ||
                title != initialItem.title ||
                description != initialItem.description ||
                dueDate != initialItem.dueDate ||
                dueTime != initialItem.dueTime ||
                priority != initialItem.priority ||
                category != initialItem.category ||
                alarmValue != initialItem.alarmValue ||
                isEnabled != initialItem.isEnabled
    }

    LaunchedEffect(hasChanges) { onHasChangesChanged(hasChanges) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dueDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dueDate = datePickerState.selectedDateMillis ?: dueDate
                    showDatePicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showTimePicker) {
        val timeParts = dueTime.split(":")
        val timeState = rememberTimePickerState(
            initialHour = timeParts.getOrNull(0)?.toIntOrNull() ?: 12,
            initialMinute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0,
            is24Hour = is24HourFormat
        )
        TimePickerDialog(
            onDismiss = { showTimePicker = false },
            onConfirm = {
                dueTime = "%02d:%02d".format(timeState.hour, timeState.minute)
                showTimePicker = false
            }
        ) { TimePicker(state = timeState) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (initialItem == null) "Add Deadline" else "Edit Deadline",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        performHapticFeedback(haptic, strength)
                        onCancel()
                    }) { Icon(Icons.Default.Close, null) }
                },
                actions = {
                    TextButton(
                        onClick = {
                            performHapticFeedback(haptic, strength)
                            if (title.isBlank()) {
                                validationMessage = "Please fill in: Title"
                            } else {
                                val newItem = DeadlineItem(
                                    id = initialItem?.id ?: UUID.randomUUID().toString(),
                                    userEmail = userEmail,
                                    title = title.trim(),
                                    description = description.trim(),
                                    dueDate = dueDate,
                                    dueTime = dueTime,
                                    priority = priority,
                                    isCompleted = initialItem?.isCompleted ?: false,
                                    category = category.trim(),
                                    alarmValue = alarmValue,
                                    isEnabled = isEnabled
                                )
                                if (isEnabled) scheduleAlarmsForDeadline(context, newItem)
                                else cancelAlarmsForDeadline(context, newItem)
                                onSave(newItem)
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
                }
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

            // Reminders Section (Moved to top)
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
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enable Alarms", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    "Schedule an alarm for this deadline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = isEnabled, onCheckedChange = { isEnabled = it })
                        }

                        if (isEnabled) {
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

            // General Info Section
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
                            value = title,
                            onValueChange = {
                                title = it
                                if (title.isNotBlank()) validationMessage = ""
                            },
                            label = { Text("Title *") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            isError = validationMessage.contains("Title")
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            minLines = 3
                        )

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Category") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                categories.forEach { selectionOption ->
                                    DropdownMenuItem(
                                        text = { Text(selectionOption) },
                                        onClick = {
                                            category = selectionOption
                                            expanded = false
                                        },
                                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Schedule Section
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
                                onClick = { showDatePicker = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        "Due Date",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                                            .format(Date(dueDate)),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            OutlinedCard(
                                onClick = { showTimePicker = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        "Due Time",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        formatTimeForDisplay(dueTime, is24HourFormat),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Text(
                            "Priority",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("Low", "Medium", "High").forEachIndexed { index, p ->
                                FilterChip(
                                    selected = priority == index,
                                    onClick = { priority = index },
                                    label = { Text(p) },
                                    modifier = Modifier.weight(1f),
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

            Spacer(Modifier.height(80.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// DEADLINE ALARM HELPERS
// ─────────────────────────────────────────────────────────────────────────────

fun scheduleAlarmsForDeadline(context: Context, item: DeadlineItem) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val prefs = context.getSharedPreferences("smartbell_prefs", Context.MODE_PRIVATE)
    val ringtoneUri = prefs.getString("ringtone_uri", null)
    val snoozeDuration = prefs.getFloat("snooze_duration", 5f).toInt()

    val leads = item.alarmValue
        .split(",")
        .filter { it.isNotBlank() }
        .mapNotNull { it.toIntOrNull() }
        .toMutableList()
    leads.add(0) // exact-time alarm

    leads.distinct().forEach { leadMinutes ->
        val triggerTime = item.dueDate - (leadMinutes * 60_000L)
        if (triggerTime > System.currentTimeMillis()) {
            scheduleSingleDeadlineAlarm(
                context, alarmManager, item,
                triggerTime, leadMinutes, ringtoneUri, snoozeDuration
            )
        }
    }
}

private fun scheduleSingleDeadlineAlarm(
    context: Context,
    alarmManager: AlarmManager,
    item: DeadlineItem,
    triggerTime: Long,
    leadMinutes: Int,
    ringtoneUri: String?,
    snoozeDuration: Int
) {
    val intent = Intent(context, AlarmReceiver::class.java).apply {
        action = "com.example.smartbell.ACTION_ALARM"
        putExtra("CLASS_NAME", "Deadline: ${item.title}")
        putExtra("CLASS_ID", item.id)
        putExtra("RINGTONE_URI", ringtoneUri)
        putExtra("SNOOZE_DURATION", snoozeDuration)
    }
    val requestCode = (item.id.hashCode() + leadMinutes + 100_000)
    val pendingIntent = PendingIntent.getBroadcast(
        context, requestCode, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
            )
        }
    } else {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
        )
    }
}

fun cancelAlarmsForDeadline(context: Context, item: DeadlineItem?) {
    if (item == null) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val leads = item.alarmValue
        .split(",")
        .filter { it.isNotBlank() }
        .mapNotNull { it.toIntOrNull() }
        .toMutableList()
    leads.add(0)

    leads.distinct().forEach { lead ->
        val requestCode = (item.id.hashCode() + lead + 100_000)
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
