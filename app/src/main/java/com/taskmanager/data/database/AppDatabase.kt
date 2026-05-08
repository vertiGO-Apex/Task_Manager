package com.taskmanager.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.taskmanager.data.dao.CategoryDao
import com.taskmanager.data.dao.TaskDao
import com.taskmanager.data.entity.CategoryEntity
import com.taskmanager.data.entity.TaskEntity

/**
 * Room database for the Task Manager app.
 */
@Database(
    entities = [TaskEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao
}
