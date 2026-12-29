package com.plusrobot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Toast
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

    private val scanner = PlusScanController()

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.CYAN
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val buttonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(0, 130, 150)
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 17f
        textAlign = Paint.Align.CENTER
    }

    private val scanButton = RectF(5f, 5f, 95f, 42f)

    private var lastX = 0f
    private var lastY = 0f
    private var resizing = false
    private var scanPressed = false

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRect(3f, 3f, width - 3f, height - 3f, borderPaint)

        canvas.drawRoundRect(scanButton, 8f, 8f, buttonPaint)
        canvas.drawText(
            "SCAN",
            scanButton.centerX(),
            scanButton.centerY() + 6f,
            textPaint
        )

        canvas.drawCircle(width - 18f, height - 18f, 15f, buttonPaint)

        // Store the selected area in screen coordinates.
        val location = IntArray(2)
        getLocationOnScreen(location)

        selectedRect = RectF(
            location[0].toFloat(),
            location[1].toFloat(),
            (location[0] + width).toFloat(),
            (location[1] + height).toFloat()
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.rawX
                lastY = event.rawY
                scanPressed = scanButton.contains(event.x, event.y)

                resizing =
                    event.x > width - 55f &&
                    event.y > height - 55f

                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (scanPressed) return true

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

            MotionEvent.ACTION_UP -> {
                if (scanPressed && scanButton.contains(event.x, event.y)) {
                    scanPressed = false

                    if (RobotController.service == null) {
                        Toast.makeText(
                            context,
                            "ENABLE ACCESSIBILITY",
                            Toast.LENGTH_SHORT
                        ).show()
                        return true
                    }

                    Toast.makeText(
                        context,
                        "SCANNING...",
                        Toast.LENGTH_SHORT
                    ).show()

                    scanner.start { result ->
                        Toast.makeText(
                            context,
                            result,
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    return true
                }

                scanPressed = false
                resizing = false
                return true
            }
        }

        return true
    }

    override fun onDetachedFromWindow() {
        scanner.stop()
        super.onDetachedFromWindow()
    }
}
