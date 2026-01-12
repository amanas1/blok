package com.instafocus.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.instafocus.app.data.PrefsManager
import com.instafocus.app.ui.BlockActivity
import com.instafocus.app.utils.PermissionUtils

/**
 * Служба специальных возможностей для мониторинга и блокировки Instagram.
 * Отслеживает запуск приложения Instagram и блокирует его при превышении лимита.
 */
class AppAccessibilityService : AccessibilityService() {

    companion object {
        const val TAG = "AppAccessibilityService"
        const val INSTAGRAM_PACKAGE = "com.instagram.android"

        var isServiceRunning = false
            private set
    }

    private lateinit var prefsManager: PrefsManager
    private var lastInstagramTime: Long = 0
    private var isCurrentlyBlocked = false

    override fun onCreate() {
        super.onCreate()
        prefsManager = PrefsManager(applicationContext)
        isServiceRunning = true
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        // Служба подключена и готова к работе
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !prefsManager.isProtectionEnabled()) {
            return
        }

        // Проверяем, является ли событие открытием окна
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            // Проверяем, не в нашем ли приложении событие
            if (packageName == applicationContext.packageName) {
                return
            }

            // Проверяем, открыт ли Instagram
            if (packageName == INSTAGRAM_PACKAGE) {
                onInstagramOpened()
            }
        }
    }

    /**
     * Вызывается при открытии Instagram.
     */
    private fun onInstagramOpened() {
        // Проверяем, включен ли текущий день
        if (!PermissionUtils.isCurrentDayEnabled(applicationContext)) {
            return
        }

        // Проверяем лимит времени
        val timeUsed = prefsManager.getTimeUsedToday()
        val limitMillis = prefsManager.getTotalLimitMillis()

        if (timeUsed >= limitMillis) {
            // Лимит превышен, блокируем Instagram
            blockInstagram()
        } else if (!isCurrentlyBlocked) {
            // Лимит не превышен, начинаем отслеживание времени
            startTrackingTime()
        }
    }

    /**
     * Блокирует доступ к Instagram.
     */
    private fun blockInstagram() {
        if (isCurrentlyBlocked) {
            return // Уже заблокировано
        }

        isCurrentlyBlocked = true

        // Запускаем активность блокировки
        val intent = Intent(applicationContext, BlockActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            addCategory(Intent.CATEGORY_DEFAULT)
        }
        startActivity(intent)

        // Переводим фокус на домашний экран, чтобы пользователь не мог вернуться в Instagram
        performGlobalAction(GLOBAL_ACTION_BACK)
    }

    /**
     * Начинает отслеживание времени использования Instagram.
     */
    private fun startTrackingTime() {
        if (lastInstagramTime == 0L) {
            lastInstagramTime = System.currentTimeMillis()
        }
    }

    /**
     * Останавливает отслеживание времени.
     */
    private fun stopTrackingTime() {
        if (lastInstagramTime > 0) {
            val usedTime = System.currentTimeMillis() - lastInstagramTime
            val currentUsed = prefsManager.getTimeUsedToday()
            prefsManager.setTimeUsedToday(currentUsed + usedTime)
            lastInstagramTime = 0
        }
    }

    /**
     * Вызывается при прерывании службы.
     */
    override fun onInterrupt() {
        // Служба прервана
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTrackingTime()
        isServiceRunning = false
    }
}
