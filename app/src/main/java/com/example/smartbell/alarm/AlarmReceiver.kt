package com.example.smartbell.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val className = intent.getStringExtra("CLASS_NAME") ?: "Class"
        val ringtoneUriStr = intent.getStringExtra("RINGTONE_URI")
        val snoozeDuration = intent.getIntExtra("SNOOZE_DURATION", 5)
        
        when (action) {
            "com.example.smartbell.ACTION_ALARM" -> {
                showNotification(context, className, ringtoneUriStr, snoozeDuration)
                startAlarmActivity(context, className, ringtoneUriStr, snoozeDuration)
            }
            "com.example.smartbell.ACTION_SNOOZE" -> {
                cancelNotification(context)
                snoozeAlarm(context, className, ringtoneUriStr, snoozeDuration)
                dismissAlarmActivity(context)
                Toast.makeText(context, "Snoozed for $snoozeDuration minutes", Toast.LENGTH_SHORT).show()
            }
            "com.example.smartbell.ACTION_STOP" -> {
                cancelNotification(context)
                dismissAlarmActivity(context)
                Toast.makeText(context, "Alarm stopped", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun dismissAlarmActivity(context: Context) {
        val intent = Intent("com.example.smartbell.ACTION_DISMISS_ALARM")
        intent.setPackage(context.packageName)
        context.sendBroadcast(intent)
    }

    private fun snoozeAlarm(context: Context, className: String, ringtoneUriStr: String?, snoozeDuration: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.smartbell.ACTION_ALARM"
            putExtra("CLASS_NAME", className)
            putExtra("RINGTONE_URI", ringtoneUriStr)
            putExtra("SNOOZE_DURATION", snoozeDuration)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context, 
            className.hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + (snoozeDuration * 60 * 1000)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }

    private fun showNotification(context: Context, className: String, ringtoneUriStr: String?, snoozeDuration: Int) {
        val channelId = "smartbell_alarm_channel_v3"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val ringtoneUri = ringtoneUriStr?.let { Uri.parse(it) } ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Channel for class alarms"
                enableLights(true)
                enableVibration(true)
                setSound(ringtoneUri, AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build())
            }
            notificationManager.createNotificationChannel(channel)
        }

        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.smartbell.ACTION_SNOOZE"
            putExtra("CLASS_NAME", className)
            putExtra("RINGTONE_URI", ringtoneUriStr)
            putExtra("SNOOZE_DURATION", snoozeDuration)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(context, 0, snoozeIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val stopIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.smartbell.ACTION_STOP"
        }
        val stopPendingIntent = PendingIntent.getBroadcast(context, 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("SmartBell: $className")
            .setContentText("Time for your class!")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(ringtoneUri)
            .setFullScreenIntent(getFullScreenIntent(context, className, ringtoneUriStr, snoozeDuration), true)
            .addAction(android.R.drawable.ic_menu_recent_history, "Snooze", snoozePendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPendingIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        notificationManager.notify(1001, notification)
    }

    private fun getFullScreenIntent(context: Context, className: String, ringtoneUriStr: String?, snoozeDuration: Int): PendingIntent {
        val intent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("CLASS_NAME", className)
            putExtra("RINGTONE_URI", ringtoneUriStr)
            putExtra("SNOOZE_DURATION", snoozeDuration)
        }
        return PendingIntent.getActivity(context, 2, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun startAlarmActivity(context: Context, className: String, ringtoneUriStr: String?, snoozeDuration: Int) {
        val intent = Intent(context, AlarmActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("CLASS_NAME", className)
            putExtra("RINGTONE_URI", ringtoneUriStr)
            putExtra("SNOOZE_DURATION", snoozeDuration)
        }
        context.startActivity(intent)
    }

    private fun cancelNotification(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(1001)
    }
}
