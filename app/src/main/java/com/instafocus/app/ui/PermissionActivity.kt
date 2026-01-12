package com.instafocus.app.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.instafocus.app.R

/**
 * Активность для запроса разрешений.
 * Показывает пошаговую инструкцию для предоставления необходимых разрешений.
 */
class PermissionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PERMISSION_TYPE = "permission_type"
        const val PERMISSION_USAGE_STATS = 1
        const val PERMISSION_ACCESSIBILITY = 2
        const val PERMISSION_OVERLAY = 3
        const val PERMISSION_COMPLETE = 4
    }

    private lateinit var tvStepNumber: TextView
    private lateinit var tvPermissionTitle: TextView
    private lateinit var ivPermissionIcon: ImageView
    private lateinit var tvPermissionDescription: TextView
    private lateinit var btnGrantPermission: MaterialButton
    private lateinit var btnSkip: MaterialButton

    private var currentPermissionType = PERMISSION_USAGE_STATS

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permission)

        initViews()
        loadPermissionData()
        setupListeners()
    }

    /**
     * Инициализирует UI элементы.
     */
    private fun initViews() {
        tvStepNumber = findViewById(R.id.tvStepNumber)
        tvPermissionTitle = findViewById(R.id.tvPermissionTitle)
        ivPermissionIcon = findViewById(R.id.ivPermissionIcon)
        tvPermissionDescription = findViewById(R.id.tvPermissionDescription)
        btnGrantPermission = findViewById(R.id.btnGrantPermission)
        btnSkip = findViewById(R.id.btnSkip)
    }

    /**
     * Загружает данные о текущем разрешении.
     */
    private fun loadPermissionData() {
        currentPermissionType = intent.getIntExtra(EXTRA_PERMISSION_TYPE, PERMISSION_USAGE_STATS)

        when (currentPermissionType) {
            PERMISSION_USAGE_STATS -> {
                tvStepNumber.text = getString(R.string.instruction_step_1).replace("1", "1")
                tvPermissionTitle.text = getString(R.string.permission_usage_title)
                tvPermissionDescription.text = getString(R.string.permission_usage_message)
                btnSkip.visibility = View.GONE
            }
            PERMISSION_ACCESSIBILITY -> {
                tvStepNumber.text = "Шаг 2 из 3"
                tvPermissionTitle.text = getString(R.string.permission_accessibility_title)
                tvPermissionDescription.text = getString(R.string.permission_accessibility_message)
                btnSkip.visibility = View.GONE
            }
            PERMISSION_OVERLAY -> {
                tvStepNumber.text = "Шаг 3 из 3"
                tvPermissionTitle.text = getString(R.string.permission_overlay_title)
                tvPermissionDescription.text = getString(R.string.permission_overlay_message)
                btnSkip.visibility = View.GONE
            }
            PERMISSION_COMPLETE -> {
                tvStepNumber.text = getString(R.string.instruction_complete)
                tvPermissionTitle.text = "Готово!"
                tvPermissionDescription.text = "Все разрешения предоставлены. Вы можете использовать приложение."
                btnGrantPermission.text = "Открыть настройки"
                btnSkip.visibility = View.GONE
            }
        }
    }

    /**
     * Настраивает обработчики событий.
     */
    private fun setupListeners() {
        btnGrantPermission.setOnClickListener {
            when (currentPermissionType) {
                PERMISSION_USAGE_STATS -> {
                    val intent = android.content.Intent(
                        android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS
                    ).apply {
                        flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(intent)
                }
                PERMISSION_ACCESSIBILITY -> {
                    val intent = android.content.Intent(
                        android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
                    ).apply {
                        flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(intent)
                }
                PERMISSION_OVERLAY -> {
                    val intent = android.content.Intent(
                        android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        android.net.Uri.parse("package:${packageName}")
                    ).apply {
                        flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(intent)
                }
                PERMISSION_COMPLETE -> {
                    finish()
                }
            }
        }

        btnSkip.setOnClickListener {
            finish()
        }
    }
}
