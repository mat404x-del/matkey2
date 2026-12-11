package com.matkey.keyboard.gesture

import android.view.MotionEvent
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Simple swipe-typing tracker.
 * Collects path points while finger moves across keys and maps to nearest key labels.
 */
class SwipeTracker {

    data class Point(val x: Float, val y: Float, val key: String?)

    private val path = mutableListOf<Point>()
    private var active = false

    fun onDown(x: Float, y: Float, key: String?) {
        path.clear()
        path.add(Point(x, y, key))
        active = true
    }

    fun onMove(x: Float, y: Float, key: String?) {
        if (!active) return
        val last = path.lastOrNull()
        if (last != null) {
            val dist = hypot((x - last.x).toDouble(), (y - last.y).toDouble())
            if (dist < 12) return // ignore tiny moves
        }
        // only record when key changes or significant move
        if (key != null && key != last?.key) {
            path.add(Point(x, y, key))
        } else if (last == null || hypot((x - last.x).toDouble(), (y - last.y).toDouble()) > 40) {
            path.add(Point(x, y, key))
        }
    }

    fun onUp(): String? {
        if (!active) return null
        active = false
        val keys = path.mapNotNull { it.key }.filter { it.length == 1 }
        if (keys.size < 2) {
            path.clear()
            return null // treat as tap
        }
        // Build word from sequence, collapsing consecutive duplicates
        val word = StringBuilder()
        var prev: String? = null
        for (k in keys) {
            if (k != prev) {
                word.append(k)
                prev = k
            }
        }
        path.clear()
        val result = word.toString()
        return if (result.length >= 2) result else null
    }

    fun cancel() {
        active = false
        path.clear()
    }

    fun isActive() = active
}
