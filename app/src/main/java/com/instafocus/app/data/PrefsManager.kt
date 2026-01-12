package com.instafocus.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Менеджер настроек приложения.
 * Хранит и управляет всеми пользовательскими настройками.
 */
class PrefsManager(context: Context) {

    companion object {
        private const val PREFS_NAME = "instafocus_prefs"

        // Ключи настроек
        private const val KEY_LIMIT_HOURS = "limit_hours"
        private const val KEY_LIMIT_MINUTES = "limit_minutes"
        private const val KEY_PROTECTION_ENABLED = "protection_enabled"
        private const val KEY_STEALTH_MODE = "stealth_mode"
        private const val KEY_SECRET_CODE = "secret_code"
        private const val KEY_DAYS_ENABLED = "days_enabled"
        private const val KEY_TIME_USED_TODAY = "time_used_today"
        private const val KEY_LAST_RESET_DATE = "last_reset_date"
        private const val KEY_IS_FIRST_LAUNCH = "is_first_launch"
        private const val KEY_INSTALLED = "installed"

        // Значения по умолчанию
        private const val DEFAULT_HOURS = 0
        private const val DEFAULT_MINUTES = 30
        private const val DEFAULT_PROTECTION = false
        private const val DEFAULT_STEALTH = false
        private const val DEFAULT_SECRET_CODE = "*5555#"
        private const val DEFAULT_DAYS = "1111111" // Все дни включены (Пн-Вс)
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Возвращает экземпляр PrefsManager.
     */
    fun getInstance(): SharedPreferences = prefs

    // === Настройки лимита ===

    /**
     * Получает лимит времени в часах.
     */
    fun getLimitHours(): Int = prefs.getInt(KEY_LIMIT_HOURS, DEFAULT_HOURS)

    /**
     * Устанавливает лимит времени в часах.
     */
    fun setLimitHours(hours: Int) = prefs.edit { putInt(KEY_LIMIT_HOURS, hours) }

    /**
     * Получает лимит времени в минутах.
     */
    fun getLimitMinutes(): Int = prefs.getInt(KEY_LIMIT_MINUTES, DEFAULT_MINUTES)

    /**
     * Устанавливает лимит времени в минутах.
     */
    fun setLimitMinutes(minutes: Int) = prefs.edit { putInt(KEY_LIMIT_MINUTES, minutes) }

    /**
     * Получает общий лимит времени в миллисекундах.
     */
    fun getTotalLimitMillis(): Long {
        val hours = getLimitHours()
        val minutes = getLimitMinutes()
        return ((hours * 60 + minutes) * 60 * 1000).toLong()
    }

    // === Настройки защиты ===

    /**
     * Проверяет, включена ли защита.
     */
    fun isProtectionEnabled(): Boolean = prefs.getBoolean(KEY_PROTECTION_ENABLED, DEFAULT_PROTECTION)

    /**
     * Включает или отключает защиту.
     */
    fun setProtectionEnabled(enabled: Boolean) = prefs.edit { putBoolean(KEY_PROTECTION_ENABLED, enabled) }

    // === Скрытый режим ===

    /**
     * Проверяет, включен ли скрытый режим.
     */
    fun isStealthModeEnabled(): Boolean = prefs.getBoolean(KEY_STEALTH_MODE, DEFAULT_STEALTH)

    /**
     * Включает или отключает скрытый режим.
     */
    fun setStealthModeEnabled(enabled: Boolean) = prefs.edit { putBoolean(KEY_STEALTH_MODE, enabled) }

    // === Секретный код ===

    /**
     * Получает секретный код для доступа к настройкам.
     */
    fun getSecretCode(): String = prefs.getString(KEY_SECRET_CODE, DEFAULT_SECRET_CODE) ?: DEFAULT_SECRET_CODE

    /**
     * Устанавливает секретный код.
     */
    fun setSecretCode(code: String) = prefs.edit { putString(KEY_SECRET_CODE, code) }

    // === Дни недели ===

    /**
     * Проверяет, включен ли определенный день недели.
     * @param dayOfWeek День недели (1 = Понедельник, 7 = Воскресенье)
     */
    fun isDayEnabled(dayOfWeek: Int): Boolean {
        val daysString = prefs.getString(KEY_DAYS_ENABLED, DEFAULT_DAYS) ?: DEFAULT_DAYS
        return if (dayOfWeek in 1..7) {
            daysString.getOrNull(dayOfWeek - 1) == '1'
        } else {
            false
        }
    }

    /**
     * Устанавливает включенность дня недели.
     */
    fun setDayEnabled(dayOfWeek: Int, enabled: Boolean) {
        val daysString = prefs.getString(KEY_DAYS_ENABLED, DEFAULT_DAYS)?.toMutableList()
            ?: DEFAULT_DAYS.toMutableList()
        if (dayOfWeek in 1..7) {
            daysString[dayOfWeek - 1] = if (enabled) '1' else '0'
            prefs.edit { putString(KEY_DAYS_ENABLED, daysString.joinToString("")) }
        }
    }

    /**
     * Получает строку включенных дней.
     */
    fun getDaysEnabledString(): String = prefs.getString(KEY_DAYS_ENABLED, DEFAULT_DAYS) ?: DEFAULT_DAYS

    /**
     * Устанавливает строку включенных дней.
     */
    fun setDaysEnabledString(daysString: String) = prefs.edit { putString(KEY_DAYS_ENABLED, daysString) }

    // === Статистика ===

    /**
     * Получает использованное время сегодня в миллисекундах.
     */
    fun getTimeUsedToday(): Long = prefs.getLong(KEY_TIME_USED_TODAY, 0)

    /**
     * Устанавливает использованное время сегодня.
     */
    fun setTimeUsedToday(time: Long) = prefs.edit { putLong(KEY_TIME_USED_TODAY, time) }

    /**
     * Получает дату последнего сброса статистики.
     */
    fun getLastResetDate(): String = prefs.getString(KEY_LAST_RESET_DATE, "") ?: ""

    /**
     * Устанавливает дату последнего сброса статистики.
     */
    fun setLastResetDate(date: String) = prefs.edit { putString(KEY_LAST_RESET_DATE, date) }

    /**
     * Проверяет, нужно ли сбросить статистику (новый день).
     */
    fun shouldResetStats(todayDate: String): Boolean {
        val lastReset = getLastResetDate()
        return lastReset != todayDate
    }

    /**
     * Сбрасывает статистику на новый день.
     */
    fun resetStatsForNewDay(todayDate: String) {
        setTimeUsedToday(0)
        setLastResetDate(todayDate)
    }

    // === Первичный запуск ===

    /**
     * Проверяет, первый ли это запуск приложения.
     */
    fun isFirstLaunch(): Boolean = prefs.getBoolean(KEY_IS_FIRST_LAUNCH, true)

    /**
     * Устанавливает флаг первого запуска.
     */
    fun setFirstLaunch(isFirst: Boolean) = prefs.edit { putBoolean(KEY_IS_FIRST_LAUNCH, isFirst) }

    // === Проверка установки ===

    /**
     * Проверяет, установлено ли приложение.
     */
    fun isInstalled(): Boolean = prefs.getBoolean(KEY_INSTALLED, false)

    /**
     * Устанавливает флаг установки приложения.
     */
    fun setInstalled(installed: Boolean) = prefs.edit { putBoolean(KEY_INSTALLED, installed) }

    /**
     * Сбрасывает все настройки к значениям по умолчанию.
     */
    fun resetToDefaults() {
        prefs.edit {
            clear()
        }
    }
}
