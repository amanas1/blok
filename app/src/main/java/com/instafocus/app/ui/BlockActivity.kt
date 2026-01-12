package com.instafocus.app.ui

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import com.instafocus.app.R
import com.instafocus.app.data.PrefsManager
import com.instafocus.app.utils.TimeUtils

/**
 * Активность блокировки.
 * Отображается поверх Instagram, когда лимит времени исчерпан.
 */
class BlockActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "BlockActivity"
    }

    private lateinit var tvBlockMessage: TextView
    private lateinit var tvTimeRemaining: TextView
    private lateinit var tvUnlockTime: TextView

    private lateinit var prefsManager: PrefsManager
    private val handler = Handler(Looper.getMainLooper())
    private var isActivityActive = true

    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            if (isActivityActive) {
                updateTimeRemaining()
                handler.postDelayed(this, 1000) // Обновляем каждую секунду
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Настройка для показа поверх экрана блокировки
        setupWindowFlags()

        setContentView(R.layout.activity_block)

        prefsManager = PrefsManager(this)

        initViews()
        setupDisplay()
    }

    /**
     * Настраивает флаги окна для показа поверх экрана блокировки.
     */
    private fun setupWindowFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        // Разрешение на показ поверх других окон
        window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
    }

    /**
     * Инициализирует UI элементы.
     */
    private fun initViews() {
        tvBlockMessage = findViewById(R.id.tvBlockMessage)
        tvTimeRemaining = findViewById(R.id.tvTimeRemaining)
        tvUnlockTime = findViewById(R.id.tvUnlockTime)
    }

    /**
     * Настраивает отображение на экране блокировки.
     */
    private fun setupDisplay() {
        // Показываем время до разблокировки
        val timeUntilMidnight = TimeUtils.getTimeUntilMidnight()
        tvUnlockTime.text = getString(R.string.block_unlock_time)

        // Запускаем обновление времени
        handler.post(updateTimeRunnable)
    }

    /**
     * Обновляет отображение оставшегося времени.
     */
    private fun updateTimeRemaining() {
        val timeUntilMidnight = TimeUtils.getTimeUntilMidnight()

        if (timeUntilMidnight > 0) {
            tvTimeRemaining.text = TimeUtils.formatMillisToTime(timeUntilMidnight)
        } else {
            // Время вышло, можно завершить активность
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        isActivityActive = true
    }

    override fun onStop() {
        super.onStop()
        isActivityActive = false
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateTimeRunnable)
    }

    override fun onBackPressed() {
        // Блокируем возможность возврата назад
        // Переводим пользователя на главный экран
        moveTaskToBack(true)
    }
}
