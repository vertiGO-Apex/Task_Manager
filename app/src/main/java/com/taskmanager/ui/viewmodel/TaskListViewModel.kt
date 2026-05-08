package com.taskmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.data.entity.TaskEntity
import com.taskmanager.data.repository.TaskRepository
import com.taskmanager.ui.components.TaskFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the task list screen.
 * Manages task list state, filtering, sorting, and task actions.
 */
@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    // ── Sort options ─────────────────────────────────────────────────
    enum class SortOrder { DATE_CREATED, PRIORITY, DUE_DATE }

    // ── UI State ─────────────────────────────────────────────────────
    private val _filter = MutableStateFlow(TaskFilter.ALL)
    val filter: StateFlow<TaskFilter> = _filter.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.DATE_CREATED)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _lastDeletedTask = MutableStateFlow<TaskEntity?>(null)

    /**
     * Combined flow that reacts to filter and sort changes.
     */
    val tasks: StateFlow<List<TaskEntity>> = combine(
        _filter,
        _sortOrder,
        repository.getAllTasks()
    ) { filter, sort, allTasks ->
        // Apply filter
        val filtered = when (filter) {
            TaskFilter.ALL -> allTasks
            TaskFilter.ACTIVE -> allTasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> allTasks.filter { it.isCompleted }
        }

        // Apply sort
        when (sort) {
            SortOrder.DATE_CREATED -> filtered.sortedByDescending { it.createdAt }
            SortOrder.PRIORITY -> filtered.sortedByDescending { it.priority }
            SortOrder.DUE_DATE -> filtered.sortedWith(
                compareBy<TaskEntity> { it.dueDate == null }
                    .thenBy { it.dueDate }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /**
     * Count of active (incomplete) tasks for display.
     */
    val activeTaskCount: StateFlow<Int> = repository.getActiveTasks()
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // ── Actions ──────────────────────────────────────────────────────

    fun setFilter(filter: TaskFilter) {
        _filter.value = filter
    }

    fun setSortOrder(sortOrder: SortOrder) {
        _sortOrder.value = sortOrder
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(
                task.copy(
                    isCompleted = !task.isCompleted,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            _lastDeletedTask.value = task
            repository.deleteTask(task)
        }
    }

    fun undoDelete() {
        viewModelScope.launch {
            _lastDeletedTask.value?.let { task ->
                repository.insertTask(task)
                _lastDeletedTask.value = null
            }
        }
    }
}
