package com.aira.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class AiraAccessibilityService : AccessibilityService() {
    companion object { var instance: AiraAccessibilityService? = null }

    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var x = 0f
    private var y = 0f
    private var interval = 1000L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { stopClicking() }
    override fun onDestroy() {
        stopClicking()
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun setTarget(screenX: Float, screenY: Float) {
        x = screenX
        y = screenY
    }
    fun startClicking(delay: Long) {
        interval = delay.coerceAtLeast(50)
        if (running) return
        running = true
        handler.post(clickRunnable)
    }
    fun stopClicking() {
        running = false
        handler.removeCallbacks(clickRunnable)
    }
    private val clickRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            val path = Path().apply { moveTo(x, y) }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
                .build()
            dispatchGesture(gesture, null, null)
            handler.postDelayed(this, interval)
        }
    }
}
