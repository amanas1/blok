package com.instafocus.app.ui

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ComponentActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.instafocus.app.R
import com.instafocus.app.data.PrefsManager
import com.instafocus.app.service.AppAccessibilityService
import com.instafocus.app.utils.AppUtils
import com.instafocus.app.utils.PermissionUtils
import com.instafocus.app.utils.TimeUtils

/**
 * Главное активити приложения InstaFocus.
 * Отображает настройки блокировки Instagram и позволяет управлять ими.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var prefsManager: PrefsManager

    // UI элементы
    private lateinit var tvInstagramStatus: android.widget.TextView
    private lateinit var tvSelectedTime: android.widget.TextView
    private lateinit var sliderHours: Slider
    private lateinit var sliderMinutes: Slider
    private lateinit var btnMonday: MaterialButton
    private lateinit var btnTuesday: MaterialButton
    private lateinit var btnWednesday: MaterialButton
    private lateinit var btnThursday: MaterialButton
    private lateinit var btnFriday: MaterialButton
    private lateinit var btnSaturday: MaterialButton
    private lateinit var btnSunday: MaterialButton
    private lateinit var tvUsedTime: android.widget.TextView
    private lateinit var tvRemainingTime: android.widget.TextView
    private lateinit var btnResetStats: MaterialButton
    private lateinit var switchProtection: SwitchMaterial
    private lateinit var switchStealth: SwitchMaterial
    private lateinit var etSecretCode: TextInputEditText
    private lateinit var btnSave: MaterialButton

    // Состояние кнопок дней недели
    private val dayButtons = mutableListOf<MaterialButton>()
    private val dayStates = BooleanArray(7) { true } // Все дни включены по умолчанию

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefsManager = PrefsManager(this)

        initViews()
        setupListeners()
        loadSettings()
        updateStatistics()
        checkInstagramStatus()
    }

    /**
     * Инициализирует ссылки на UI элементы.
     */
    private fun initViews() {
        tvInstagramStatus = findViewById(R.id.tvInstagramStatus)
        tvSelectedTime = findViewById(R.id.tvSelectedTime)
        sliderHours = findViewById(R.id.sliderHours)
        sliderMinutes = findViewById(R.id.sliderMinutes)
        
        btnMonday = findViewById(R.id.btnMonday)
        btnTuesday = findViewById(R.id.btnTuesday)
        btnWednesday = findViewById(R.id.btnWednesday)
        btnThursday = findViewById(R.id.btnThursday)
        btnFriday = findViewById(R.id.btnFriday)
        btnSaturday = findViewById(R.id.btnSaturday)
        btnSunday = findViewById(R.id.btnSunday)
        
        dayButtons.addAll(listOf(btnMonday, btnTuesday, btnWednesday, btnThursday, btnFriday, btnSaturday, btnSunday))
        
        tvUsedTime = findViewById(R.id.tvUsedTime)
        tvRemainingTime = findViewById(R.id.tvRemainingTime)
        btnResetStats = findViewById(R.id.btnResetStats)
        switchProtection = findViewById(R.id.switchProtection)
        switchStealth = findViewById(R.id.switchStealth)
        etSecretCode = findViewById(R.id.etSecretCode)
        btnSave = findViewById(R.id.btnSave)
    }

    /**
     * Настраивает обработчики событий.
     */
    private fun setupListeners() {
        // Слайдеры выбора времени
        sliderHours.addOnChangeListener { _, _, _ -> updateSelectedTimeDisplay() }
        sliderMinutes.addOnChangeListener { _, _, _ -> updateSelectedTimeDisplay() }

        // Кнопки дней недели
        dayButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                dayStates[index] = !dayStates[index]
                updateDayButtonState(index)
            }
        }

        // Переключатель скрытого режима
        switchStealth.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                hideAppIcon()
            } else {
                showAppIcon()
            }
        }

        // Кнопка сброса статистики
        btnResetStats.setOnClickListener {
            resetStatistics()
        }

        // Кнопка сохранения
        btnSave.setOnClickListener {
            saveSettings()
        }
    }

    /**
     * Загружает сохраненные настройки.
     */
    private fun loadSettings() {
        // Загрузка лимита времени
        sliderHours.value = prefsManager.getLimitHours().toFloat()
        sliderMinutes.value = prefsManager.getLimitMinutes().toFloat()
        updateSelectedTimeDisplay()

        // Загрузка состояния дней недели
        val daysString = prefsManager.getDaysEnabledString()
        for (i in 0 until minOf(7, daysString.length)) {
            dayStates[i] = daysString[i] == '1'
            updateDayButtonState(i)
        }

        // Загрузка переключателей
        switchProtection.isChecked = prefsManager.isProtectionEnabled()
        switchStealth.isChecked = prefsManager.isStealthModeEnabled()

        // Загрузка секретного кода
        etSecretCode.setText(prefsManager.getSecretCode())
    }

    /**
     * Обновляет отображение выбранного времени.
     */
    private fun updateSelectedTimeDisplay() {
        val hours = sliderHours.value.toInt()
        val minutes = sliderMinutes.value.toInt()
        tvSelectedTime.text = TimeUtils.formatMinutes(hours * 60 + minutes)
    }

    /**
     * Обновляет визуальное состояние кнопки дня.
     */
    private fun updateDayButtonState(index: Int) {
        val button = dayButtons[index]
        if (dayStates[index]) {
            button.setBackgroundResource(R.drawable.day_button_selected)
            button.setTextColor(getColor(R.color.day_text_selected))
        } else {
            button.setBackgroundResource(R.drawable.day_button_unselected)
            button.setTextColor(getColor(R.color.day_text_unselected))
        }
    }

    /**
     * Обновляет статистику использования.
     */
    private fun updateStatistics() {
        val usedMillis = prefsManager.getTimeUsedToday()
        val limitMillis = prefsManager.getTotalLimitMillis()
        val remainingMillis = (limitMillis - usedMillis).coerceAtLeast(0)

        tvUsedTime.text = TimeUtils.formatMillis(usedMillis)
        tvRemainingTime.text = TimeUtils.formatMillis(remainingMillis)

        // Изменяем цвет оставшегося времени
        val percentage = if (limitMillis > 0) remainingMillis.toFloat() / limitMillis else 0f
        tvRemainingTime.setTextColor(
            if (percentage < 0.2f) getColor(R.color.error)
            else if (percentage < 0.5f) getColor(R.color.status_warning)
            else getColor(R.color.status_active)
        )
    }

    /**
     * Сбрасывает статистику использования.
     */
    private fun resetStatistics() {
        prefsManager.setTimeUsedToday(0)
        updateStatistics()
        Toast.makeText(this, "Статистика сброшена", Toast.LENGTH_SHORT).show()
    }

    /**
     * Проверяет статус установки Instagram.
     */
    private fun checkInstagramStatus() {
        if (AppUtils.isInstagramInstalled(this)) {
            tvInstagramStatus.text = "Instagram найден (v${AppUtils.getInstagramVersion(this)})"
            tvInstagramStatus.setTextColor(getColor(R.color.status_active))
        } else {
            tvInstagramStatus.text = "Instagram не установлен"
            tvInstagramStatus.setTextColor(getColor(R.color.error))
        }
    }

    /**
     * Скрывает иконку приложения из лаунчера.
     */
    private fun hideAppIcon() {
        val packageManager = packageManager
        val componentName = ComponentName(this, MainActivity::class.java)
        packageManager.setComponentEnabledSetting(
            componentName,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
        Toast.makeText(this, "Иконка скрыта. Используйте код *5555# для доступа.", Toast.LENGTH_LONG).show()
    }

    /**
     * Показывает иконку приложения в лаунчере.
     */
    private fun showAppIcon() {
        val packageManager = packageManager
        val componentName = ComponentName(this, MainActivity::class.java)
        packageManager.setComponentEnabledSetting(
            componentName,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        Toast.makeText(this, "Иконка отображается", Toast.LENGTH_SHORT).show()
    }

    /**
     * Сохраняет настройки.
     */
    private fun saveSettings() {
        // Сохранение лимита времени
        prefsManager.setLimitHours(sliderHours.value.toInt())
        prefsManager.setLimitMinutes(sliderMinutes.value.toInt())

        // Сохранение состояния дней
        val daysString = dayStates.joinToString("") { if (it) "1" else "0" }
        prefsManager.setDaysEnabledString(daysString)

        // Сохранение переключателей
        prefsManager.setProtectionEnabled(switchProtection.isChecked)
        prefsManager.setStealthModeEnabled(switchStealth.isChecked)

        // Сохранение секретного кода
        val secretCode = etSecretCode.text?.toString()?.trim()
        if (secretCode.isNullOrEmpty()) {
            Toast.makeText(this, "Введите секретный код", Toast.LENGTH_SHORT).show()
            return
        }
        prefsManager.setSecretCode(secretCode)

        // Проверка доступности службы специальных возможностей
        if (switchProtection.isChecked) {
            val accessibilityEnabled = PermissionUtils.isAccessibilityServiceEnabled(
                this,
                AppAccessibilityService::class.java.name
            )
            if (!accessibilityEnabled) {
                Toast.makeText(
                    this,
                    "Включите службу специальных возможностей в настройках",
                    Toast.LENGTH_LONG
                ).show()
                startActivity(PermissionUtils.openAccessibilitySettings(this))
            }
        }

        Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        // Проверяем доступность разрешений при возвращении на экран
        checkAllPermissions()
        updateStatistics()
    }

    /**
     * Проверяет все необходимые разрешения.
     */
    private fun checkAllPermissions() {
        val hasUsageStats = PermissionUtils.hasUsageStatsPermission(this)
        val hasAccessibility = PermissionUtils.isAccessibilityServiceEnabled(
            this,
            AppAccessibilityService::class.java.name
        )
        val hasOverlay = PermissionUtils.canDrawOverlays(this)

        // Если какие-то разрешения отсутствуют, показываем предупреждение
        if (!hasUsageStats || !hasAccessibility || !hasOverlay) {
            // Можно добавить визуальное предупреждение в UI
        }
    }
}
