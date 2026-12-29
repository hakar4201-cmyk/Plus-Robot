package com.plusrobot

import android.graphics.Bitmap
import android.graphics.Color
import java.util.ArrayDeque

class PlusDetector {

    data class PlusPoint(val x: Int, val y: Int)

    fun detect(
        bitmap: Bitmap,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): List<PlusPoint> {

        val w = bitmap.width
        val h = bitmap.height

        val x1 = left.coerceIn(0, w)
        val y1 = top.coerceIn(0, h)
        val x2 = right.coerceIn(0, w)
        val y2 = bottom.coerceIn(0, h)

        if (x2 <= x1 || y2 <= y1) return emptyList()

        val visited = Array(w * h) { false }
        val points = mutableListOf<PlusPoint>()
        val queue = ArrayDeque<Int>()

        fun isPink(x: Int, y: Int): Boolean {
            val c = bitmap.getPixel(x, y)
            val r = Color.red(c)
            val g = Color.green(c)
            val b = Color.blue(c)

            return r > 180 && g < 110 && b < 170 &&
                   r > g * 1.5
        }

        for (y in y1 until y2) {
            for (x in x1 until x2) {

                val start = y * w + x

                if (visited[start] || !isPink(x, y)) continue

                queue.clear()
                queue.add(start)
                visited[start] = true

                var minX = x
                var maxX = x
                var minY = y
                var maxY = y
                var count = 0

                while (queue.isNotEmpty()) {
                    val p = queue.removeFirst()
                    val px = p % w
                    val py = p / w

                    count++
                    minX = minOf(minX, px)
                    maxX = maxOf(maxX, px)
                    minY = minOf(minY, py)
                    maxY = maxOf(maxY, py)

                    for (dy in -1..1) {
                        for (dx in -1..1) {
                            val nx = px + dx
                            val ny = py + dy

                            if (nx < x1 || nx >= x2 ||
                                ny < y1 || ny >= y2) continue

                            val ni = ny * w + nx

                            if (!visited[ni] && isPink(nx, ny)) {
                                visited[ni] = true
                                queue.add(ni)
                            }
                        }
                    }
                }

                val bw = maxX - minX + 1
                val bh = maxY - minY + 1

                if (count < 100 || count > 10000) continue
                if (bw < 15 || bh < 15) continue
                if (bw > 100 || bh > 100) continue
                if (kotlin.math.abs(bw - bh) > 15) continue

                val cx = (minX + maxX) / 2
                val cy = (minY + maxY) / 2

                if (hasWhitePlus(bitmap, cx, cy, bw, bh)) {
                    points.add(PlusPoint(cx, cy))
                }
            }
        }

        return points
    }

    private fun hasWhitePlus(
        bitmap: Bitmap,
        cx: Int,
        cy: Int,
        bw: Int,
        bh: Int
    ): Boolean {

        var horizontal = 0
        var vertical = 0

        val radius = (minOf(bw, bh) / 3).coerceIn(5, 15)

        for (d in -radius..radius) {
            if (isWhite(bitmap, cx + d, cy)) horizontal++
            if (isWhite(bitmap, cx, cy + d)) vertical++
        }

        return horizontal >= radius &&
               vertical >= radius
    }

    private fun isWhite(bitmap: Bitmap, x: Int, y: Int): Boolean {
        if (x !in 0 until bitmap.width ||
            y !in 0 until bitmap.height) return false

        val c = bitmap.getPixel(x, y)

        return Color.red(c) > 210 &&
               Color.green(c) > 210 &&
               Color.blue(c) > 210
    }
}
