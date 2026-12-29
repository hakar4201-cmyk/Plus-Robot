
package com.plusrobot

import android.graphics.Bitmap
import android.graphics.RectF
import android.os.Handler
import android.os.Looper

class PlusScanController {

    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    fun start(onFinished: (String) -> Unit) {
        if (running) return

        val bitmap = synchronized(ScreenCaptureService::class.java) {
            ScreenCaptureService.latestBitmap?.copy(
                Bitmap.Config.ARGB_8888,
                false
            )
        }

        if (bitmap == null) {
            onFinished("NO SCREEN IMAGE")
            return
        }

        val rect = RectF(SelectionOverlay.selectedRect)

        if (rect.width() < 20 || rect.height() < 20) {
            bitmap.recycle()
            onFinished("INVALID SELECTION")
            return
        }

        val left = rect.left.toInt().coerceIn(0, bitmap.width)
        val top = rect.top.toInt().coerceIn(0, bitmap.height)
        val right = rect.right.toInt().coerceIn(0, bitmap.width)
        val bottom = rect.bottom.toInt().coerceIn(0, bitmap.height)

        val points = PlusDetector().detect(
            bitmap,
            left,
            top,
            right,
            bottom
        ).distinctBy {
            Pair(it.x / 15, it.y / 15)
        }.sortedWith(
            compareBy({ it.y }, { it.x })
        )

        bitmap.recycle()

        if (points.isEmpty()) {
            onFinished("NO PLUS FOUND")
            return
        }

        running = true
        tapNext(points, 0, onFinished)
    }

    private fun tapNext(
        points: List<PlusDetector.PlusPoint>,
        index: Int,
        onFinished: (String) -> Unit
    ) {
        if (!running) return

        if (index >= points.size) {
            running = false
            onFinished("FINISHED: ${points.size}")
            return
        }

        val point = points[index]

        RobotController.tap(point.x, point.y) {
            handler.postDelayed({
                tapNext(points, index + 1, onFinished)
            }, 250)
        }
    }

    fun stop() {
        running = false
        handler.removeCallbacksAndMessages(null)
    }
}
