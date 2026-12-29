package com.plusrobot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View

class SelectionOverlay(context: Context) : View(context) {

    val selection = RectF(100f, 200f, 700f, 900f)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.CYAN
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private var lastX = 0f
    private var lastY = 0f
    private var resizing = false

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(selection, paint)

        paint.style = Paint.Style.FILL
        canvas.drawCircle(selection.right, selection.bottom, 18f, paint)
        paint.style = Paint.Style.STROKE
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.rawX
                lastY = event.rawY

                resizing = selection.contains(
                    lastX - left,
                    lastY - top
                ) && lastX - left > selection.right - 70

                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - lastX
                val dy = event.rawY - lastY

                if (resizing) {
                    selection.right = (selection.right + dx)
                        .coerceAtMost(width.toFloat())
                    selection.bottom = (selection.bottom + dy)
                        .coerceAtMost(height.toFloat())
                } else {
                    selection.offset(dx, dy)
                }

                lastX = event.rawX
                lastY = event.rawY
                invalidate()
                return true
            }

            MotionEvent.ACTION_UP -> return true
        }
        return true
    }
}
