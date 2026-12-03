package com.qingji.todo

import android.app.Application
import com.qingji.todo.data.AppPreferences
import com.qingji.todo.data.TodoDatabase
import com.qingji.todo.data.TodoRepository
import com.qingji.todo.lockscreen.LockScreenTodoManager
import com.qingji.todo.ota.OtaCheckWorker
import com.qingji.todo.ota.OtaUpdateManager
import com.qingji.todo.reminder.ReminderScheduler

class TodoApplication : Application() {

    val database: TodoDatabase by lazy {
        TodoDatabase.getInstance(this)
    }

    val repository: TodoRepository by lazy {
        TodoRepository(
            context = this,
            dao = database.todoDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.ensureNotificationChannel(this)
        LockScreenTodoManager.ensureChannel(this)
        OtaUpdateManager.ensureChannel(this)
        // 专属版默认关闭后台 OTA 自动检查，防止被 vivo 主线版本误覆盖
        if (AppPreferences.isOtaAutoPushEnabled(this) && AppPreferences.getOtaFeedUrl(this).isNotBlank()) {
            OtaCheckWorker.schedulePeriodicCheck(this)
        } else {
            OtaCheckWorker.cancelPeriodicCheck(this)
        }
    }
}
