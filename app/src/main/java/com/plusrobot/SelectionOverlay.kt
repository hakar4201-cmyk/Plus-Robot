
package com.plusrobot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.max

class SelectionOverlay(
    context: Context,
    private val windowManager: WindowManager,
    private val params: WindowManager.LayoutParams
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.CYAN
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.CYAN
        style = Paint.Style.FILL
    }

    private var lastX = 0f
    private var lastY = 0f
    private var resizing = false

    private val minSize = 100

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRect(
            4f, 4f,
            width - 4f, height - 4f,
            paint
        )

        canvas.drawCircle(
            width - 18f,
            height - 18f,
            15f,
            handlePaint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.rawX
                lastY = event.rawY

                resizing =
                    event.x > width - 55f &&
                    event.y > height - 55f

                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - lastX).toInt()
                val dy = (event.rawY - lastY).toInt()

                if (resizing) {
                    params.width = max(minSize, params.width + dx)
                    params.height = max(minSize, params.height + dy)
                } else {
                    params.x += dx
                    params.y += dy
                }

                try {
                    windowManager.updateViewLayout(this, params)
                } catch (_: Exception) {
                }

                lastX = event.rawX
                lastY = event.rawY
                invalidate()
                return true
            }

            MotionEvent.ACTION_UP -> {
                resizing = false
                return true
            }
        }

        return true
    }
}
