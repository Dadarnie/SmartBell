package com.example.smartbell.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartbell.data.DeadlineItem
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    is24HourFormat: Boolean,
    scheduleItems: List<ScheduleItem>,
    deadlineItems: List<DeadlineItem>,
    onEditClass: (ScheduleItem) -> Unit,
    onUpdateClass: (ScheduleItem) -> Unit,
    onDeleteClasses: (List<String>) -> Unit,
    onEditDeadline: (DeadlineItem) -> Unit,
    onToggleDeadlineCompletion: (String, Boolean) -> Unit,
    onToggleDeadlineAlarm: (String, Boolean) -> Unit
) {
    var currentTime by remember { mutableStateOf(Calendar.getInstance().time) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Calendar.getInstance().time
            delay(1000)
        }
    }

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val (greeting, emoji) = when (hour) {
        in 0..11 -> "Good Morning" to "☀️☕"
        in 12..16 -> "Good Afternoon" to "🌤️🍱"
        else -> "Good Evening" to "🌙✨"
    }

    val timeFormat = if (is24HourFormat) "HH:mm:ss" else "h:mm:ss a"
    val timeString = SimpleDateFormat(timeFormat, Locale.getDefault()).format(currentTime)
    val dateString = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(currentTime)

    // Use Locale.US for day comparison since the DB stores English day names
    val today = SimpleDateFormat("EEEE", Locale.US).format(currentTime)
    val tomorrowCalendar = Calendar.getInstance().apply { 
        time = currentTime
        add(Calendar.DAY_OF_YEAR, 1) 
    }
    val tomorrow = SimpleDateFormat("EEEE", Locale.US).format(tomorrowCalendar.time)

    val todaysSchedule = scheduleItems
        .filter { item -> item.days.any { it.equals(today, ignoreCase = true) } }
        .sortedBy { it.startTime }
    val tomorrowsSchedule = scheduleItems
        .filter { item -> item.days.any { it.equals(tomorrow, ignoreCase = true) } }
        .sortedBy { it.startTime }

    val currentTimeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(currentTime)
    val ongoingClass = todaysSchedule.find { item ->
        currentTimeStr >= item.startTime && currentTimeStr < item.endTime
    }

    val upcomingDeadlines = deadlineItems
        .filter { !it.isCompleted }
        .sortedBy { it.dueDate }
        .take(3)

    val checkedItems = remember { mutableStateMapOf<String, Set<Int>>() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clock card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$greeting $emoji",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = timeString,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = dateString,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Ongoing Class
        if (ongoingClass != null) {
            SectionLabel("Ongoing Class")
            OngoingClassCard(
                item = ongoingClass,
                currentTimeStr = currentTimeStr,
                is24HourFormat = is24HourFormat,
                onClick = { onEditClass(ongoingClass) }
            )
        }

        // Upcoming Deadlines preview
        if (upcomingDeadlines.isNotEmpty()) {
            SectionLabel("Upcoming Deadlines")
            upcomingDeadlines.forEach { deadline ->
                DeadlineCard(
                    deadline = deadline,
                    is24HourFormat = is24HourFormat,
                    isSelected = false,
                    onEdit = { onEditDeadline(deadline) },
                    onToggleSelect = {},
                    onToggleCompletion = { completed: Boolean ->
                        onToggleDeadlineCompletion(deadline.id, completed)
                    },
                    onToggleAlarm = { enabled: Boolean ->
                        onToggleDeadlineAlarm(deadline.id, enabled)
                    }
                )
            }
        }

        // Today
        SectionLabel("Today's Schedule")
        if (todaysSchedule.isEmpty()) {
            EmptyCard("No classes today! Enjoy your day. 🎉")
        } else {
            todaysSchedule.forEach { item ->
                val checked = checkedItems[item.id] ?: emptySet()
                ScheduleCard(
                    item = item,
                    is24HourFormat = is24HourFormat,
                    isSelected = false,
                    checkedIndices = checked,
                    onCheckToggle = { idx ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        checkedItems[item.id] =
                            if (checked.contains(idx)) checked - idx else checked + idx
                    },
                    onClick = {
                        onEditClass(item)
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
            }
        }

        // Tomorrow
        SectionLabel("Tomorrow's Schedule")
        if (tomorrowsSchedule.isEmpty()) {
            EmptyCard("No classes tomorrow.")
        } else {
            tomorrowsSchedule.forEach { item ->
                val checked = checkedItems[item.id] ?: emptySet()
                ScheduleCard(
                    item = item,
                    is24HourFormat = is24HourFormat,
                    isSelected = false,
                    checkedIndices = checked,
                    onCheckToggle = { idx ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        checkedItems[item.id] =
                            if (checked.contains(idx)) checked - idx else checked + idx
                    },
                    onClick = {
                        onEditClass(item)
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ONGOING CLASS CARD
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun OngoingClassCard(
    item: ScheduleItem,
    currentTimeStr: String,
    is24HourFormat: Boolean,
    onClick: () -> Unit
) {
    fun timeToMinutes(time: String): Int {
        val parts = time.split(":")
        return (parts[0].toInt() * 60) + parts[1].toInt()
    }

    val startMins = timeToMinutes(item.startTime)
    val endMins = timeToMinutes(item.endTime)
    val currentMins = timeToMinutes(currentTimeStr)

    val totalDuration = endMins - startMins
    val elapsed = currentMins - startMins
    val progress = if (totalDuration > 0) elapsed.toFloat() / totalDuration.toFloat() else 0f
    val remainingMins = endMins - currentMins

    val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .alpha(alpha)
                                .clip(CircleShape)
                                .background(Color.Red)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.Red
                        )
                    }
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                if (item.room.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = item.room,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = Color.Red,
                trackColor = Color.Red.copy(alpha = 0.2f)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${formatTimeForDisplay(item.startTime, is24HourFormat)} - ${formatTimeForDisplay(item.endTime, is24HourFormat)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                )
                Text(
                    text = if (remainingMins > 0) "$remainingMins min left" else "Ending now",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
            }
        }
    }
}
