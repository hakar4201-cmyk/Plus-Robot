package com.plusrobot

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper

class PlusScanController {

    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    fun start(onFinished: (String) -> Unit) {
        if (running) return

        val source = ScreenCaptureService.latestBitmap

        if (source == null || source.isRecycled) {
            onFinished("NO SCREEN IMAGE")
            return
        }

        val bitmap = source.copy(Bitmap.Config.ARGB_8888, false)

        val rect = SelectionOverlay.selectedRect

        val left = rect.left.toInt().coerceIn(0, bitmap.width)
        val top = rect.top.toInt().coerceIn(0, bitmap.height)
        val right = rect.right.toInt().coerceIn(0, bitmap.width)
        val bottom = rect.bottom.toInt().coerceIn(0, bitmap.height)

        if (right <= left || bottom <= top) {
            bitmap.recycle()
            onFinished("INVALID AREA")
            return
        }

        val points = PlusDetector().detect(
            bitmap, left, top, right, bottom
        ).distinctBy {
            Pair(it.x / 20, it.y / 20)
        }.sortedWith(compareBy({ it.y }, { it.x }))

        bitmap.recycle()

        if (points.isEmpty()) {
            onFinished("NO PLUS FOUND")
            return
        }

        // Test mode: detect only, do not tap.
        running = false
        onFinished("FOUND ${points.size} PLUS ICONS - TEST ONLY")
    }

    fun stop() {
        running = false
        handler.removeCallbacksAndMessages(null)
    }
}
