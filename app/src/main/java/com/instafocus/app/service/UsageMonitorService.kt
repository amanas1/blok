package com.instafocus.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.instafocus.app.InstaFocusApplication
import com.instafocus.app.R
import com.instafocus.app.data.PrefsManager
import com.instafocus.app.ui.MainActivity
import com.instafocus.app.utils.AppUtils
import com.instafocus.app.utils.PermissionUtils
import com.instafocus.app.utils.TimeUtils

/**
 * Служба мониторинга использования Instagram.
 * Запускается в фоне и периодически проверяет время использования Instagram.
 */
class UsageMonitorService : Service() {

    companion object {
        const val TAG = "UsageMonitorService"
        const val ACTION_START = "com.instafocus.action.START_MONITORING"
        const val ACTION_STOP = "com.instafocus.action.STOP_MONITORING"
        const val EXTRA_CHECK_ONLY = "check_only"

        // Интервал проверки в миллисекундах (30 секунд)
        private const val CHECK_INTERVAL_MS = 30_000L

        fun startMonitoring(context: Context, checkOnly: Boolean = false) {
            val intent = Intent(context, UsageMonitorService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_CHECK_ONLY, checkOnly)
            }
            context.startForegroundService(intent)
        }

        fun stopMonitoring(context: Context) {
            val intent = Intent(context, UsageMonitorService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private lateinit var prefsManager: PrefsManager
    private var isMonitoring = false
    private var lastCheckTime: Long = 0

    override fun onCreate() {
        super.onCreate()
        prefsManager = PrefsManager(applicationContext)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val checkOnly = intent.getBooleanExtra(EXTRA_CHECK_ONLY, false)
                startForegroundMonitoring(checkOnly)
            }
            ACTION_STOP -> {
                stopSelf()
            }
        }
        return START_STICKY
    }

    /**
     * Запускает мониторинг в режиме foreground.
     */
    private fun startForegroundMonitoring(checkOnly: Boolean) {
        if (isMonitoring) {
            return
        }

        isMonitoring = true

        // Создаем уведомление для foreground service
        val notification = createNotification()
        startForeground(InstaFocusApplication.NOTIFICATION_ID, notification)

        if (!checkOnly) {
            // Запускаем периодическую проверку
            startPeriodicCheck()
        }

        // Выполняем начальную проверку
        performCheck()
    }

    /**
     * Создает уведомление для foreground service.
     */
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, InstaFocusApplication.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(R.drawable.ic_timer)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    /**
     * Запускает периодическую проверку.
     */
    private fun startPeriodicCheck() {
        val handler = android.os.Handler(mainLooper)
        val checkRunnable = object : Runnable {
            override fun run() {
                if (isMonitoring) {
                    performCheck()
                    handler.postDelayed(this, CHECK_INTERVAL_MS)
                }
            }
        }
        handler.post(checkRunnable)
    }

    /**
     * Выполняет проверку времени использования.
     */
    private fun performCheck() {
        // Проверяем, нужно ли сбросить статистику (новый день)
        val todayDate = TimeUtils.getCurrentDate()
        if (prefsManager.shouldResetStats(todayDate)) {
            prefsManager.resetStatsForNewDay(todayDate)
        }

        // Проверяем доступность необходимых разрешений
        if (!PermissionUtils.hasUsageStatsPermission(this)) {
            return
        }

        // Проверяем, установлен ли Instagram
        if (!AppUtils.isInstagramInstalled(this)) {
            return
        }

        // Проверяем, включена ли защита
        if (!prefsManager.isProtectionEnabled()) {
            return
        }

        // Проверяем, включен ли текущий день
        if (!PermissionUtils.isCurrentDayEnabled(this)) {
            return
        }

        // Получаем время использования Instagram за сегодня
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - (24 * 60 * 60 * 1000) // Последние 24 часа

        val usageStats = usageStatsManager.queryUsageStats(
            android.app.usage.UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        var instagramUsageTime = 0L
        for (stats in usageStats) {
            if (stats.packageName == "com.instagram.android") {
                instagramUsageTime = stats.totalTimeInForeground
                break
            }
        }

        // Обновляем использованное время
        prefsManager.setTimeUsedToday(instagramUsageTime)

        // Проверяем, превышен ли лимит
        val limitMillis = prefsManager.getTotalLimitMillis()
        if (instagramUsageTime >= limitMillis) {
            // Лимит превышен, можно показать уведомление или заблокировать
            // Блокировка выполняется через AccessibilityService
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        isMonitoring = false
    }
}
