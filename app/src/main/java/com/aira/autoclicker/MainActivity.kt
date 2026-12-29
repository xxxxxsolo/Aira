package com.aira.autoclicker

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var intervalInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16, 24, 40)
        window.navigationBarColor = android.graphics.Color.rgb(16, 24, 40)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 34, 24, 24)
            setBackgroundColor(android.graphics.Color.rgb(16, 24, 40))
        }
        val title = TextView(this).apply {
            text = "Aira"
            textSize = 34f
            setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "AUTO CLICKER"
            textSize = 12f
            letterSpacing = .18f
            setTextColor(android.graphics.Color.rgb(145, 165, 195))
            gravity = Gravity.CENTER
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 22)
            setBackgroundColor(android.graphics.Color.rgb(29, 41, 61))
        }
        val pointLabel = label("Точка нажатия")
        val pointInfo = label("Перемести плавающий маркер в нужное место на экране.")
        val intervalLabel = label("Интервал между кликами (мс)")
        intervalInput = EditText(this).apply {
            setText("1000")
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.LTGRAY)
            hint = "Например, 1000"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setPadding(12, 10, 12, 10)
            setBackgroundColor(android.graphics.Color.rgb(42, 56, 78))
        }
        status = label("Статус: остановлено").apply {
            setTextColor(android.graphics.Color.rgb(150, 205, 180))
        }
        val setup = button("1. Разрешить автоматические нажатия") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        val overlay = button("2. Показать маркер точки") {
            if (!Settings.canDrawOverlays(this)) {
                val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName"))
                startActivity(i)
                Toast.makeText(this, "Разреши Aira показывать окна поверх других приложений", Toast.LENGTH_LONG).show()
            } else {
                startService(Intent(this, ClickOverlayService::class.java))
                Toast.makeText(this, "Перетащи маркер в нужное место", Toast.LENGTH_SHORT).show()
            }
        }
        val start = button("Запустить клики") {
            val interval = intervalInput.text.toString().toLongOrNull()
            if (interval == null || interval < 50) {
                Toast.makeText(this, "Укажи интервал не меньше 50 мс", Toast.LENGTH_LONG).show()
            } else if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Сначала разреши отображение поверх других приложений", Toast.LENGTH_LONG).show()
            } else {
                getSharedPreferences("aira", MODE_PRIVATE).edit().putLong("interval", interval).apply()
                startService(Intent(this, ClickOverlayService::class.java).putExtra("start", true))
                status.text = "Статус: запущено"
            }
        }
        val stop = button("Остановить") {
            AiraAccessibilityService.instance?.stopClicking()
            status.text = "Статус: остановлено"
        }
        val note = TextView(this).apply {
            text = "Важно: Android попросит включить службу специальных возможностей Aira. Она нужна для выполнения касаний. Используй приложение только там, где автоматизация разрешена."
            textSize = 12f
            setTextColor(android.graphics.Color.rgb(160, 174, 195))
            setPadding(0, 18, 0, 0)
        }

        card.addView(pointLabel); card.addView(pointInfo)
        card.addView(intervalLabel)
        card.addView(intervalInput, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })
        card.addView(status)
        root.addView(title); root.addView(subtitle)
        root.addView(card, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 28 })
        root.addView(setup, marginParams())
        root.addView(overlay, marginParams())
        root.addView(start, marginParams())
        root.addView(stop, marginParams())
        root.addView(note)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun label(s: String) = TextView(this).apply {
        text = s; textSize = 15f; setTextColor(android.graphics.Color.WHITE)
        setPadding(0, 8, 0, 8)
    }
    private fun button(s: String, action: () -> Unit) = Button(this).apply {
        text = s; isAllCaps = false; textSize = 14f; setOnClickListener { action() }
    }
    private fun marginParams() = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 10 }
}
