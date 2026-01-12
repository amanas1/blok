package com.instafocus.app.utils

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat

/**
 * Утилиты для работы с разрешениями и системными настройками.
 */
object PermissionUtils {

    /**
     * Проверяет, предоставлен ли доступ к использованию приложений.
     */
    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /**
     * Открывает настройки доступа к использованию приложений.
     */
    fun openUsageStatsSettings(context: Context): Intent {
        return Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    /**
     * Проверяет, включена ли служба специальных возможностей.
     */
    fun isAccessibilityServiceEnabled(context: Context, serviceName: String): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val colonSeparator = enabledServices.indexOf(':')
        val allServices = if (colonSeparator >= 0) {
            enabledServices.substring(colonSeparator + 1).split(":")
        } else {
            emptyList()
        }

        return allServices.any { it.contains(serviceName) }
    }

    /**
     * Открывает настройки специальных возможностей.
     */
    fun openAccessibilitySettings(context: Context): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    /**
     * Проверяет, разрешено ли отображение поверх других окон.
     */
    fun canDrawOverlays(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    /**
     * Открывает настройки разрешения на показ поверх других окон.
     */
    fun openOverlaySettings(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            android.net.Uri.parse("package:${context.packageName}")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    /**
     * Проверяет, есть ли разрешение на перехват звонков.
     */
    fun canProcessOutgoingCalls(context: Context): Boolean {
        return context.checkSelfPermission(android.Manifest.permission.PROCESS_OUTGOING_CALLS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    /**
     * Открывает настройки приложения.
     */
    fun openAppSettings(context: Context): Intent {
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            android.net.Uri.parse("package:${context.packageName}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    /**
     * Получает текущую дату в строковом формате.
     */
    fun getCurrentDate(): String {
        return DateFormat.format("yyyy-MM-dd", java.util.Date()).toString()
    }

    /**
     * Проверяет, является ли текущий день включенным в настройках.
     */
    fun isCurrentDayEnabled(context: Context): Boolean {
        val calendar = java.util.Calendar.getInstance()
        val dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
        // Преобразование: Calendar.SUNDAY = 1, Calendar.SATURDAY = 7
        // Нам нужно: Понедельник = 1, Воскресенье = 7
        val adjustedDay = when (dayOfWeek) {
            java.util.Calendar.MONDAY -> 1
            java.util.Calendar.TUESDAY -> 2
            java.util.Calendar.WEDNESDAY -> 3
            java.util.Calendar.THURSDAY -> 4
            java.util.Calendar.FRIDAY -> 5
            java.util.Calendar.SATURDAY -> 6
            java.util.Calendar.SUNDAY -> 7
            else -> 1
        }

        val prefsManager = com.instafocus.app.data.PrefsManager(context)
        return prefsManager.isDayEnabled(adjustedDay)
    }
}
