package com.taskmanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taskmanager.data.entity.TaskEntity
import com.taskmanager.data.repository.TaskRepository
import com.taskmanager.ui.components.PriorityBadge
import com.taskmanager.ui.components.formatDate
import com.taskmanager.ui.components.formatDateTime
import com.taskmanager.ui.components.priorityColor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {
    private val _task = MutableStateFlow<TaskEntity?>(null)
    val task: StateFlow<TaskEntity?> = _task.asStateFlow()

    fun loadTask(id: Int) {
        viewModelScope.launch {
            repository.getTaskById(id).collect { _task.value = it }
        }
    }

    fun toggleComplete() {
        viewModelScope.launch {
            _task.value?.let {
                repository.updateTask(it.copy(isCompleted = !it.isCompleted, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun deleteTask(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _task.value?.let { repository.deleteTask(it) }
            onDeleted()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: Int,
    onNavigateBack: () -> Unit,
    onEditTask: (Int) -> Unit,
    viewModel: TaskDetailViewModel = hiltViewModel()
) {
    val task by viewModel.task.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) { viewModel.loadTask(taskId) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Task") },
            text = { Text("Are you sure you want to delete this task? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteTask { onNavigateBack() } },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Details", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Go back")
                    }
                },
                actions = {
                    IconButton(onClick = { onEditTask(taskId) }) {
                        Icon(Icons.Outlined.Edit, "Edit task")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Outlined.Delete, "Delete task", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        task?.let { t ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title + Priority
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(t.title, style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    PriorityBadge(priority = t.priority)
                }

                // Status chip
                AssistChip(
                    onClick = { viewModel.toggleComplete() },
                    label = { Text(if (t.isCompleted) "Completed ✓" else "Mark Complete") },
                    leadingIcon = {
                        Icon(
                            if (t.isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.Circle,
                            null, modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (t.isCompleted) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                )

                if (t.description.isNotBlank()) {
                    HorizontalDivider()
                    Text("Description", style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(t.description, style = MaterialTheme.typography.bodyLarge)
                }

                HorizontalDivider()

                // Info rows
                DetailRow(Icons.Outlined.Label, "Category", t.category)
                t.dueDate?.let { DetailRow(Icons.Outlined.CalendarToday, "Due Date", formatDate(it)) }
                t.reminderTime?.let { DetailRow(Icons.Outlined.Notifications, "Reminder", formatDateTime(it)) }
                DetailRow(Icons.Outlined.AccessTime, "Created", formatDateTime(t.createdAt))
                DetailRow(Icons.Outlined.Update, "Updated", formatDateTime(t.updatedAt))
            }
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
