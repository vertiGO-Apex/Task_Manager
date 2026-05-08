package com.taskmanager.data.repository

import com.taskmanager.data.dao.CategoryDao
import com.taskmanager.data.dao.TaskDao
import com.taskmanager.data.entity.CategoryEntity
import com.taskmanager.data.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository layer that abstracts data access for ViewModels.
 */
@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao
) {

    // ── Task operations ──────────────────────────────────────────────

    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()

    fun getTaskById(id: Int): Flow<TaskEntity?> = taskDao.getTaskById(id)

    suspend fun getTaskByIdOnce(id: Int): TaskEntity? = taskDao.getTaskByIdOnce(id)

    fun getTasksByCategory(category: String): Flow<List<TaskEntity>> =
        taskDao.getTasksByCategory(category)

    fun searchTasks(query: String): Flow<List<TaskEntity>> = taskDao.searchTasks(query)

    fun getTasksSortedByPriority(): Flow<List<TaskEntity>> = taskDao.getTasksSortedByPriority()

    fun getTasksSortedByDueDate(): Flow<List<TaskEntity>> = taskDao.getTasksSortedByDueDate()

    fun getActiveTasks(): Flow<List<TaskEntity>> = taskDao.getActiveTasks()

    fun getCompletedTasks(): Flow<List<TaskEntity>> = taskDao.getCompletedTasks()

    suspend fun getTasksWithReminders(): List<TaskEntity> = taskDao.getTasksWithReminders()

    suspend fun insertTask(task: TaskEntity): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)

    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(id: Int) = taskDao.deleteTaskById(id)

    // ── Category operations ──────────────────────────────────────────

    fun getAllCategories(): Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    suspend fun insertCategory(category: CategoryEntity) = categoryDao.insertCategory(category)

    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.deleteCategory(category)

    suspend fun getCategoryCount(): Int = categoryDao.getCategoryCount()
}
