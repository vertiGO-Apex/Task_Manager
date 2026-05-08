package com.taskmanager.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver that fires when an alarm triggers for a task reminder.
 * Shows a notification using the system default ringtone.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra("task_id", -1)
        val taskTitle = intent.getStringExtra("task_title") ?: "Task Reminder"
        val taskDescription = intent.getStringExtra("task_description") ?: ""

        if (taskId != -1) {
            NotificationHelper.showReminderNotification(
                context = context,
                taskId = taskId,
                taskTitle = taskTitle,
                taskDescription = taskDescription
            )
        }
    }
}
