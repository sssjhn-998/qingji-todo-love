package com.qingji.todo

import android.app.Application
import com.qingji.todo.data.AppPreferences
import com.qingji.todo.data.TodoDatabase
import com.qingji.todo.data.TodoRepository
import com.qingji.todo.lockscreen.LockScreenTodoManager
import com.qingji.todo.lockscreen.LockScreenWakeService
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
        // 仅在主进程初始化守护服务与专属高速 OTA 定时检查，保持 :island 守护进程极致轻量低内存
        val isMainProcess = getProcessName() == packageName
        if (isMainProcess) {
            LockScreenWakeService.syncState(this)
            OtaUpdateManager.ensureChannel(this)
            if (AppPreferences.isOtaAutoPushEnabled(this)) {
                OtaCheckWorker.schedulePeriodicCheck(this)
            } else {
                OtaCheckWorker.cancelPeriodicCheck(this)
            }
        }
    }
}
