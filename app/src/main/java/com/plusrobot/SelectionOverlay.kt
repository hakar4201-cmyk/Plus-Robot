
package com.plusrobot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.max

class SelectionOverlay(
    context: Context,
    private val windowManager: WindowManager,
    private val params: WindowManager.LayoutParams
) : View(context) {

    companion object {
        @Volatile
        var selectedRect = RectF(0f, 0f, 0f, 0f)
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.CYAN
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.CYAN
        style = Paint.Style.FILL
    }

    private var lastX = 0f
    private var lastY = 0f
    private var resizing = false

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())

        canvas.drawRect(rect, paint)
        canvas.drawCircle(
            width - 18f,
            height - 18f,
            15f,
            handlePaint
        )

        selectedRect = RectF(
            params.x.toFloat(),
            params.y.toFloat(),
            (params.x + params.width).toFloat(),
            (params.y + params.height).toFloat()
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
                    params.width = max(100, params.width + dx)
                    params.height = max(100, params.height + dy)
                } else {
                    params.x += dx
                    params.y += dy
                }

                lastX = event.rawX
                lastY = event.rawY

                try {
                    windowManager.updateViewLayout(this, params)
                } catch (_: Exception) {
                }

                invalidate()
                return true
            }

            MotionEvent.ACTION_UP -> return true
        }

        return true
    }
}
