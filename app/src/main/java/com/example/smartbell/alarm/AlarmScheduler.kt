package com.example.smartbell.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.smartbell.ui.ScheduleItem
import java.util.*

fun scheduleGlobalReminders(context: Context, scheduleItems: List<ScheduleItem>) {
    // 1. Refresh all class alarms
    scheduleItems.forEach { item ->
        if (item.isEnabled) {
            scheduleAlarmsForItem(context, item)
        } else {
            cancelAlarmsForItem(context, item)
        }
    }

    // 2. Schedule Sleep Reminder
    val prefs = context.getSharedPreferences("smartbell_prefs", Context.MODE_PRIVATE)
    val sleepRemindersEnabled = prefs.getBoolean("sleep_reminders", true)
    
    if (sleepRemindersEnabled) {
        val nightBeforeReminderTime = prefs.getFloat("night_reminder", 19f)
        scheduleSleepReminder(context, nightBeforeReminderTime)
    } else {
        cancelSleepReminder(context)
    }
}

fun scheduleAlarmsForItem(context: Context, item: ScheduleItem) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val prefs = context.getSharedPreferences("smartbell_prefs", Context.MODE_PRIVATE)
    val ringtoneUri = prefs.getString("ringtone_uri", null)
    val snoozeDuration = prefs.getFloat("snooze_duration", 5f).toInt()

    val timeParts = item.startTime.split(":")
    val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: return
    val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: return
    val alarmLeadMinutes = item.alarmValue.toIntOrNull() ?: 0

    val dayMap = mapOf(
        "Sunday" to Calendar.SUNDAY,
        "Monday" to Calendar.MONDAY,
        "Tuesday" to Calendar.TUESDAY,
        "Wednesday" to Calendar.WEDNESDAY,
        "Thursday" to Calendar.THURSDAY,
        "Friday" to Calendar.FRIDAY,
        "Saturday" to Calendar.SATURDAY
    )

    item.days.forEach { dayName ->
        val dayOfWeek = dayMap[dayName] ?: return@forEach

        // 1. Schedule Alarm at EXACT Start Time
        scheduleSingleAlarm(context, alarmManager, item, dayOfWeek, hour, minute, 0, ringtoneUri, snoozeDuration)

        // 2. Schedule Lead Reminder (if enabled)
        if (alarmLeadMinutes > 0) {
            scheduleSingleAlarm(context, alarmManager, item, dayOfWeek, hour, minute, alarmLeadMinutes, ringtoneUri, snoozeDuration)
        }
    }
}

private fun scheduleSingleAlarm(
    context: Context,
    alarmManager: AlarmManager,
    item: ScheduleItem,
    dayOfWeek: Int,
    hour: Int,
    minute: Int,
    leadMinutes: Int,
    ringtoneUri: String?,
    snoozeDuration: Int
) {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        set(Calendar.DAY_OF_WEEK, dayOfWeek)
        if (leadMinutes > 0) add(Calendar.MINUTE, -leadMinutes)

        // If the time has already passed for this day, schedule for next week
        if (timeInMillis <= System.currentTimeMillis()) {
            add(Calendar.WEEK_OF_YEAR, 1)
        }
    }

    val intent = Intent(context, AlarmReceiver::class.java).apply {
        action = "com.example.smartbell.ACTION_ALARM"
        putExtra("CLASS_NAME", item.name)
        putExtra("RINGTONE_URI", ringtoneUri)
        putExtra("SNOOZE_DURATION", snoozeDuration)
    }

    // Unique request code for exact time vs lead time
    val requestCode = (item.id.hashCode() + dayOfWeek + leadMinutes)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    } else {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }
}

fun cancelAlarmsForItem(context: Context, item: ScheduleItem?) {
    if (item == null) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val days = listOf(1, 2, 3, 4, 5, 6, 7) // All Calendar.SUNDAY to SATURDAY

    days.forEach { dayOfWeek ->
        // Cancel both the exact alarm and potential lead reminder
        val possibleLeadMinutes = listOf(0, item.alarmValue.toIntOrNull() ?: 0)
        possibleLeadMinutes.forEach { lead ->
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = "com.example.smartbell.ACTION_ALARM"
            }
            val requestCode = (item.id.hashCode() + dayOfWeek + lead)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }
}

private fun scheduleSleepReminder(context: Context, reminderTime: Float) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val hour = reminderTime.toInt()
    
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) {
            add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    val intent = Intent(context, AlarmReceiver::class.java).apply {
        action = "com.example.smartbell.ACTION_ALARM"
        putExtra("CLASS_NAME", "Bedtime Reminder")
    }

    val pendingIntent = PendingIntent.getBroadcast(
        context,
        8888, // Unique request code for sleep reminder
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    } else {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }
}

private fun cancelSleepReminder(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, AlarmReceiver::class.java).apply {
        action = "com.example.smartbell.ACTION_ALARM"
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        8888,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )
    if (pendingIntent != null) {
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
