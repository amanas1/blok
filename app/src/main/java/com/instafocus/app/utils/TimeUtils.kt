package com.instafocus.app.utils

import android.content.Context
import android.content.pm.PackageManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Утилиты для форматирования времени и работы с датами.
 */
object TimeUtils {

    /**
     * Форматирует миллисекунды в читаемый формат.
     */
    fun formatMillis(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60

        return when {
            hours > 0 -> String.format(Locale.getDefault(), "%d ч. %d мин.", hours, minutes)
            minutes > 0 -> String.format(Locale.getDefault(), "%d мин.", minutes)
            seconds > 0 -> String.format(Locale.getDefault(), "%d сек.", seconds)
            else -> "0 мин."
        }
    }

    /**
     * Форматирует миллисекунды в формат ЧЧ:ММ:СС.
     */
    fun formatMillisToTime(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60

        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
    }

    /**
     * Форматирует минуты в читаемый формат.
     */
    fun formatMinutes(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60

        return when {
            hours > 0 && mins > 0 -> "$hours ч. $mins мин."
            hours > 0 -> "$hours ч."
            else -> "$mins мин."
        }
    }

    /**
     * Конвертирует часы и минуты в общие минуты.
     */
    fun hoursMinutesToTotalMinutes(hours: Int, minutes: Int): Int {
        return hours * 60 + minutes
    }

    /**
     * Получает текущую дату в строковом формате.
     */
    fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    /**
     * Получает время до конца дня.
     */
    fun getTimeUntilEndOfDay(): Long {
        val now = java.util.Calendar.getInstance()
        val endOfDay = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 23)
            set(java.util.Calendar.MINUTE, 59)
            set(java.util.Calendar.SECOND, 59)
            set(java.util.Calendar.MILLISECOND, 999)
        }
        return endOfDay.timeInMillis - now.timeInMillis
    }

    /**
     * Получает время до начала следующего дня.
     */
    fun getTimeUntilMidnight(): Long {
        val now = java.util.Calendar.getInstance()
        val midnight = java.util.Calendar.getInstance().apply {
            add(java.util.Calendar.DAY_OF_MONTH, 1)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return midnight.timeInMillis - now.timeInMillis
    }
}

/**
 * Утилиты для работы с приложениями.
 */
object AppUtils {

    /**
     * Проверяет, установлено ли приложение Instagram.
     */
    fun isInstagramInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.instagram.android", 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Получает версию приложения Instagram.
     */
    fun getInstagramVersion(context: Context): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo("com.instagram.android", 0)
            packageInfo.versionName ?: "Unknown"
        } catch (e: PackageManager.NameNotFoundException) {
            "Not installed"
        }
    }
}
