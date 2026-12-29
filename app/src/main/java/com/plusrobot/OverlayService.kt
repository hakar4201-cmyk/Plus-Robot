
package com.plusrobot

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlay: SelectionOverlay? = null

    override fun onCreate() {
        super.onCreate()

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        val density = resources.displayMetrics.density

        val params = WindowManager.LayoutParams(
            (250 * density).toInt(),
            (300 * density).toInt(),
            if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 150
        }

        overlay = SelectionOverlay(
            this,
            windowManager,
            params
        )

        try {
            windowManager.addView(overlay, params)
        } catch (_: Exception) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        overlay?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }

        overlay = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
