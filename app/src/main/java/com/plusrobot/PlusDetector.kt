package com.plusrobot

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs

class PlusDetector {

    data class PlusPoint(val x: Int, val y: Int)

    fun detect(
        bitmap: Bitmap,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): List<PlusPoint> {

        val points = mutableListOf<PlusPoint>()
        val width = bitmap.width
        val height = bitmap.height

        val x1 = left.coerceIn(0, width)
        val x2 = right.coerceIn(0, width)
        val y1 = top.coerceIn(0, height)
        val y2 = bottom.coerceIn(0, height)

        if (x2 <= x1 || y2 <= y1) return emptyList()

        for (y in y1 + 5 until y2 - 5 step 3) {
            for (x in x1 + 5 until x2 - 5 step 3) {

                val center = bitmap.getPixel(x, y)
                val centerBrightness = brightness(center)

                if (centerBrightness < 180) continue

                var horizontal = 0
                var vertical = 0

                for (d in 2..6) {
                    if (brightness(bitmap.getPixel(x - d, y)) > 180 &&
                        brightness(bitmap.getPixel(x + d, y)) > 180) {
                        horizontal++
                    }

                    if (brightness(bitmap.getPixel(x, y - d)) > 180 &&
                        brightness(bitmap.getPixel(x, y + d)) > 180) {
                        vertical++
                    }
                }

                if (horizontal >= 4 && vertical >= 4) {
                    if (points.none {
                            abs(it.x - x) < 15 && abs(it.y - y) < 15
                        }) {
                        points.add(PlusPoint(x, y))
                    }
                }
            }
        }

        return points
    }

    private fun brightness(color: Int): Int {
        return (Color.red(color) + Color.green(color) + Color.blue(color)) / 3
    }
}
