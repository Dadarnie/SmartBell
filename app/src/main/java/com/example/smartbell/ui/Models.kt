package com.example.smartbell.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedule_items")
data class ScheduleItem(
    @PrimaryKey
    val id: String,
    val userEmail: String,
    val name: String,
    val room: String = "",
    val professor: String = "",
    val startTime: String,   // "HH:mm" 24-hour
    val endTime: String,     // "HH:mm" 24-hour
    val days: List<String>,  // e.g. ["Monday", "Wednesday"]
    val notes: String = "",
    val alarmValue: String = "10",           // minutes before start, comma-separated
    val itemsToBring: List<Pair<String, Boolean>> = emptyList(),
    val isEnabled: Boolean = true,
    val color: Int = Color.Gray.toArgb()
)