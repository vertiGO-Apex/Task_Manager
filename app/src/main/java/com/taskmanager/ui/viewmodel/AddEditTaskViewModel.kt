package com.taskmanager.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.data.entity.TaskEntity
import com.taskmanager.data.repository.TaskRepository
import com.taskmanager.notification.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Add/Edit task screen.
 * Manages form state and handles task creation/update with reminder scheduling.
 */
@HiltViewModel
class AddEditTaskViewModel @Inject constructor(
    private val repository: TaskRepository,
    application: Application
) : AndroidViewModel(application) {

    // ── Form state ───────────────────────────────────────────────────
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _priority = MutableStateFlow(0)
    val priority: StateFlow<Int> = _priority.asStateFlow()

    private val _category = MutableStateFlow("General")
    val category: StateFlow<String> = _category.asStateFlow()

    private val _dueDate = MutableStateFlow<Long?>(null)
    val dueDate: StateFlow<Long?> = _dueDate.asStateFlow()

    private val _reminderTime = MutableStateFlow<Long?>(null)
    val reminderTime: StateFlow<Long?> = _reminderTime.asStateFlow()

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()

    private val _titleError = MutableStateFlow<String?>(null)
    val titleError: StateFlow<String?> = _titleError.asStateFlow()

    private val _saveComplete = MutableStateFlow(false)
    val saveComplete: StateFlow<Boolean> = _saveComplete.asStateFlow()

    private var editingTaskId: Int? = null

    // ── Categories ───────────────────────────────────────────────────
    val categories: StateFlow<List<String>> = repository.getAllCategories()
        .map { entities ->
            val defaultCategories = listOf("General", "Work", "Personal", "Shopping", "Health")
            val customCategories = entities.map { it.name }
            (defaultCategories + customCategories).distinct()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf("General", "Work", "Personal", "Shopping", "Health")
        )

    // ── Load existing task for editing ───────────────────────────────
    fun loadTask(taskId: Int) {
        viewModelScope.launch {
            repository.getTaskByIdOnce(taskId)?.let { task ->
                _title.value = task.title
                _description.value = task.description
                _priority.value = task.priority
                _category.value = task.category
                _dueDate.value = task.dueDate
                _reminderTime.value = task.reminderTime
                _isEditing.value = true
                editingTaskId = task.id
            }
        }
    }

    // ── Form setters ─────────────────────────────────────────────────
    fun onTitleChanged(value: String) {
        _title.value = value
        if (value.isNotBlank()) _titleError.value = null
    }

    fun onDescriptionChanged(value: String) {
        _description.value = value
    }

    fun onPriorityChanged(value: Int) {
        _priority.value = value
    }

    fun onCategoryChanged(value: String) {
        _category.value = value
    }

    fun onDueDateChanged(value: Long?) {
        _dueDate.value = value
    }

    fun onReminderTimeChanged(value: Long?) {
        _reminderTime.value = value
    }

    // ── Save task ────────────────────────────────────────────────────
    fun saveTask() {
        // Validate
        if (_title.value.isBlank()) {
            _titleError.value = "Title is required"
            return
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val task = TaskEntity(
                id = editingTaskId ?: 0,
                title = _title.value.trim(),
                description = _description.value.trim(),
                priority = _priority.value,
                category = _category.value,
                dueDate = _dueDate.value,
                reminderTime = _reminderTime.value,
                createdAt = if (_isEditing.value) {
                    repository.getTaskByIdOnce(editingTaskId ?: 0)?.createdAt ?: now
                } else now,
                updatedAt = now
            )

            val taskId = if (_isEditing.value) {
                repository.updateTask(task)
                task.id
            } else {
                repository.insertTask(task).toInt()
            }

            // Schedule or cancel reminder
            val context = getApplication<Application>()
            val reminderMillis = _reminderTime.value

            if (reminderMillis != null && reminderMillis > System.currentTimeMillis()) {
                ReminderScheduler.scheduleReminder(
                    context = context,
                    taskId = taskId,
                    taskTitle = task.title,
                    taskDescription = task.description,
                    triggerAtMillis = reminderMillis
                )
            } else {
                // Cancel any existing reminder
                ReminderScheduler.cancelReminder(context, taskId)
            }

            _saveComplete.value = true
        }
    }
}
