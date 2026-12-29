package com.aira.autoclicker

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast

class ClickOverlayService : Service() {
    private lateinit var wm: WindowManager
    private var marker: TextView? = null
    private var controls: TextView? = null
    private var running = false
    private var targetX = 0f
    private var targetY = 0f

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        if (marker == null) createOverlay()
        if (intent?.getBooleanExtra("start", false) == true) {
            val delay = getSharedPreferences("aira", MODE_PRIVATE).getLong("interval", 1000L)
            val service = AiraAccessibilityService.instance
            if (service == null) {
                Toast.makeText(this, "Сначала включи службу Aira в настройках специальных возможностей", Toast.LENGTH_LONG).show()
            } else {
                service.setTarget(targetX, targetY)
                service.startClicking(delay)
                running = true
                updateControls()
            }
        }
        return START_STICKY
    }

    private fun createOverlay() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        val markerView = TextView(this).apply {
            text = "＋"; textSize = 30f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(35, 119, 220))
            setPadding(8, 2, 8, 2)
        }
        val markerParams = WindowManager.LayoutParams(58, 58, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 140; y = 350
        }
        markerView.setOnTouchListener(object : android.view.View.OnTouchListener {
            var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
            override fun onTouch(v: android.view.View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = e.rawX; downY = e.rawY
                        startX = markerParams.x; startY = markerParams.y
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        markerParams.x = startX + (e.rawX - downX).toInt()
                        markerParams.y = startY + (e.rawY - downY).toInt()
                        wm.updateViewLayout(markerView, markerParams)
                        targetX = markerParams.x + 29f
                        targetY = markerParams.y + 29f
                        AiraAccessibilityService.instance?.setTarget(targetX, targetY)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        targetX = markerParams.x + 29f
                        targetY = markerParams.y + 29f
                        AiraAccessibilityService.instance?.setTarget(targetX, targetY)
                        return true
                    }
                }
                return false
            }
        })
        wm.addView(markerView, markerParams)
        marker = markerView
        targetX = markerParams.x + 29f
        targetY = markerParams.y + 29f
        AiraAccessibilityService.instance?.setTarget(targetX, targetY)

        val control = TextView(this).apply {
            text = "Aira  ▶"; textSize = 16f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); setPadding(18, 12, 18, 12)
            setBackgroundColor(Color.rgb(29, 41, 61))
            setOnClickListener {
                val service = AiraAccessibilityService.instance
                if (running) {
                    service?.stopClicking()
                    running = false
                } else {
                    val delay = getSharedPreferences("aira", MODE_PRIVATE).getLong("interval", 1000L)
                    if (service == null) {
                        Toast.makeText(this@ClickOverlayService, "Включи службу специальных возможностей Aira", Toast.LENGTH_LONG).show()
                    } else {
                        service.setTarget(targetX, targetY)
                        service.startClicking(delay)
                        running = true
                    }
                }
                updateControls()
            }
            setOnLongClickListener { stopSelf(); true }
        }
        val controlParams = WindowManager.LayoutParams(-2, -2, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 24; y = 160
        }
        wm.addView(control, controlParams)
        controls = control
    }

    private fun updateControls() { controls?.text = if (running) "Aira  ■" else "Aira  ▶" }

    override fun onDestroy() {
        AiraAccessibilityService.instance?.stopClicking()
        marker?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        controls?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        marker = null; controls = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
