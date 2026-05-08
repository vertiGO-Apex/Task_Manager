package com.taskmanager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a task category in the database.
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val colorHex: String = "#6C63FF" // Default purple
)
