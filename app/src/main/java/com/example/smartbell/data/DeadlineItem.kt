package com.example.smartbell.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deadline_items")
data class DeadlineItem(
    @PrimaryKey
    val id: String,
    val userEmail: String,
    val title: String,
    val description: String,
    val dueDate: Long, // timestamp
    val dueTime: String, // HH:mm
    val priority: Int, // 0: Low, 1: Medium, 2: High
    val isCompleted: Boolean = false,
    val category: String, // Assignment, Activity, Project, etc.
    val alarmValue: String = "0", // "0" for disabled, or minutes before
    val isEnabled: Boolean = true
)
