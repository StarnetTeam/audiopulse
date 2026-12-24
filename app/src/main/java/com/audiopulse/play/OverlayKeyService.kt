package com.audiopulse.play

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/** Optional global key bridge. Android TV requires the user to enable this service explicitly. */
class OverlayKeyService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var downAt = 0L
    private var opening = false
    private val longPressMs = 850L
    private val openRunnable = Runnable { if (!opening) { opening = true; openOverlay() } }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val configured = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
            .getInt(MainActivity.OPEN_KEY_CODE, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        if (event.keyCode != configured) return false
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    downAt = event.eventTime
                    opening = false
                    handler.removeCallbacks(openRunnable)
                    handler.postDelayed(openRunnable, longPressMs)
                }
                return true
            }
            KeyEvent.ACTION_UP -> {
                handler.removeCallbacks(openRunnable)
                opening = false
                downAt = 0L
                return true
            }
        }
        return true
    }

    private fun openOverlay() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(MainActivity.SHOW_OVERLAY, true)
        })
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
