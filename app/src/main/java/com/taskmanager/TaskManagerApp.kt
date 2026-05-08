package com.taskmanager

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class required by Hilt for dependency injection setup.
 */
@HiltAndroidApp
class TaskManagerApp : Application()
