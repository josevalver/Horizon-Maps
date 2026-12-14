package com.headunit.launcher

/** Pure policy for which Android Auto area report to trust. */
object CarArea {
    /** Smallest strip (surface px) accepted as a real layout; thinner reports are glitches. */
    const val MIN_STRIP = 64

    /** Rect in surface pixels, decoupled from android.graphics.Rect so it is unit-testable. */
    data class Rect(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        val width: Int get() = right - left
        val height: Int get() = bottom - top
    }

    /** Pulls [r] into the surface: anything outside the surface becomes an edge. */
    fun clamp(r: Rect, w: Int, h: Int): Rect = Rect(
        r.left.coerceIn(0, w), r.top.coerceIn(0, h),
        r.right.coerceIn(0, w), r.bottom.coerceIn(0, h)
    )

    /** A report is a real layout when it keeps a usable strip of this surface:
     *  at least 20% of the width (as before, max 240px) and [MIN_STRIP] tall. */
    fun plausible(r: Rect, w: Int, h: Int): Boolean =
        r.width >= minOf(w * 0.2, 240.0) && r.height >= MIN_STRIP

    /** The best area to use: the fresh report when real, else the last good area,
     *  else the stable area, else nothing. Accepted rects are clamped into the surface. */
    fun fit(reported: Rect?, previous: Rect?, stable: Rect?, w: Int, h: Int): Rect? {
        for (r in listOf(reported, previous, stable)) {
            if (r == null) continue
            val c = clamp(r, w, h)
            if (plausible(c, w, h)) return c
        }
        return null
    }
}
