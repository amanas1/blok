package com.instafocus.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.instafocus.app.data.PrefsManager
import com.instafocus.app.ui.MainActivity

/**
 * BroadcastReceiver для перехвата исходящих звонков.
 * Используется для скрытого доступа к настройкам через USSD код.
 */
class SecretCodeReceiver : BroadcastReceiver() {

    companion object {
        const val TAG = "SecretCodeReceiver"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_NEW_OUTGOING_CALL) {
            return
        }

        // Получаем набранный номер
        val phoneNumber = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER) ?: return

        // Проверяем, соответствует ли номер секретному коду
        val prefsManager = PrefsManager(context)
        val secretCode = prefsManager.getSecretCode()

        // Очищаем номер от лишних символов для сравнения
        val cleanPhoneNumber = phoneNumber.replace(Regex("[^0-9*#]"), "")
        val cleanSecretCode = secretCode.replace(Regex("[^0-9*#]"), "")

        if (cleanPhoneNumber == cleanSecretCode) {
            // Прерываем звонок
            setResultData(null)

            // Показываем кратковременное уведомление
            Toast.makeText(context, "Открытие InstaFocus...", Toast.LENGTH_SHORT).show()

            // Запускаем главное активити
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                addCategory(Intent.CATEGORY_DEFAULT)
            }
            context.startActivity(openIntent)
        }
    }
}
