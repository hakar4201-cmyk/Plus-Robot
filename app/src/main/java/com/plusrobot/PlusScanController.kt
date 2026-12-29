package com.plusrobot

import android.os.Handler
import android.os.Looper
import android.graphics.Bitmap

class PlusScanController {

    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    fun start(
        bitmap: Bitmap,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        onFinished: () -> Unit
    ) {
        if (running) return

        running = true

        val detector = PlusDetector()

        val points = detector.detect(
            bitmap,
            left,
            top,
            right,
            bottom
        ).distinctBy { Pair(it.x / 15, it.y / 15) }
            .sortedWith(compareBy({ it.y }, { it.x }))

        tapNext(points, 0, onFinished)
    }

    private fun tapNext(
        points: List<PlusDetector.PlusPoint>,
        index: Int,
        onFinished: () -> Unit
    ) {
        if (!running || index >= points.size) {
            running = false
            onFinished()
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
