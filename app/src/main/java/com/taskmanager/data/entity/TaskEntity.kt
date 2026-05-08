package com.taskmanager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a task in the database.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val priority: Int = 0,          // 0 = Low, 1 = Medium, 2 = High
    val category: String = "General",
    val dueDate: Long? = null,      // Epoch millis
    val reminderTime: Long? = null,  // Epoch millis for alarm
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
