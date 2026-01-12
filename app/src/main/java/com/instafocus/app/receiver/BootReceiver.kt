package com.instafocus.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.instafocus.app.data.PrefsManager
import com.instafocus.app.service.AppAccessibilityService
import com.instafocus.app.service.UsageMonitorService
import com.instafocus.app.utils.PermissionUtils

/**
 * BroadcastReceiver для запуска служб после перезагрузки устройства.
 * Автоматически запускает мониторинг использования Instagram.
 */
class BootReceiver : BroadcastReceiver() {

    companion object {
        const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        // Проверяем, была ли включена защита перед перезагрузкой
        val prefsManager = PrefsManager(context)

        if (!prefsManager.isInstalled()) {
            // Первая установка
            prefsManager.setInstalled(true)
            return
        }

        // Проверяем, нужно ли запускать мониторинг
        if (prefsManager.isProtectionEnabled()) {
            startMonitoringServices(context)
        }

        // Показываем уведомление о запуске (только если защита включена)
        if (prefsManager.isProtectionEnabled()) {
            Toast.makeText(
                context,
                "InstaFocus запущен и защищает вас от чрезмерного использования Instagram",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Запускает службы мониторинга.
     */
    private fun startMonitoringServices(context: Context) {
        // Запускаем UsageMonitorService для фонового мониторинга
        UsageMonitorService.startMonitoring(context, false)

        // Проверяем доступность Accessibility Service
        val accessibilityEnabled = PermissionUtils.isAccessibilityServiceEnabled(
            context,
            AppAccessibilityService::class.java.name
        )

        if (!accessibilityEnabled) {
            // Accessibility Service не включен, показываем уведомление
            // В реальном приложении можно показать persistent notification
        }
    }
}
