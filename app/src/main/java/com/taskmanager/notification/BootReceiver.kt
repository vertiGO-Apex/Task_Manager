package com.taskmanager.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.taskmanager.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Reschedules all pending task reminders after device reboot.
 * Alarms are lost when the device restarts, so this receiver
 * re-creates them from the database.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            rescheduleAllReminders(context)
        }
    }

    private fun rescheduleAllReminders(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "task_manager_db"
                ).build()

                val tasks = db.taskDao().getTasksWithReminders()
                for (task in tasks) {
                    task.reminderTime?.let { reminderTime ->
                        if (reminderTime > System.currentTimeMillis()) {
                            ReminderScheduler.scheduleReminder(
                                context = context,
                                taskId = task.id,
                                taskTitle = task.title,
                                taskDescription = task.description,
                                triggerAtMillis = reminderTime
                            )
                        }
                    }
                }

                db.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
