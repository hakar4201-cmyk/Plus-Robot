package com.plusrobot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path

object RobotController {

    var service: AccessibilityService? = null

    fun tap(x: Int, y: Int, onComplete: (() -> Unit)? = null) {
        val currentService = service ?: return

        val path = Path().apply {
            moveTo(x.toFloat(), y.toFloat())
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    path, 0, 100
                )
            )
            .build()

        currentService.dispatchGesture(
            gesture,
            object : AccessibilityService.GestureResultCallback() {
                override fun onCompleted(
                    gestureDescription: GestureDescription?
                ) {
                    onComplete?.invoke()
                }
            },
            null
        )
    }
}
