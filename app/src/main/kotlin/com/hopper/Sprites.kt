package com.hopper

import android.graphics.Canvas
import android.graphics.Paint

/*
 * Shape-only sprites from the design canvas, shared by the game, menu backdrop and cosmetics previews.
 * All take one reusable FILL Paint and only change its colour (and briefly its style), so calling them
 * every frame allocates nothing. Geometry is in units of the sprite's radius / size, measured off the design.
 */

/** Linear blend of two ARGB colours; t=0 → a, t=1 → b. */
fun mix(a: Int, b: Int, t: Float): Int {
    fun ch(shift: Int) = (((a ushr shift) and 0xFF) * (1 - t) + ((b ushr shift) and 0xFF) * t).toInt() shl shift
    return ch(24) or ch(16) or ch(8) or ch(0)
}

/**
 * The character: body circle of radius [r] centred at ([x],[y]) in the body's colours and pattern, then wing, eye,
 * beak (Wings.kt, Eyes.kt, Beaks.kt) and hat (null or "No hat" = bare head; hats sit in y−2.1r..y−0.6r).
 * [tiltDeg] rotates it (nose up is negative). [dead] draws the eye's dead variant.
 */
fun drawHopper(c: Canvas, x: Float, y: Float, r: Float, tiltDeg: Float, outfit: Outfit, dead: Boolean, p: Paint) {
    val body = outfit.body
    val save = c.save()
    c.rotate(tiltDeg, x, y)
    p.color = body.color
    c.drawCircle(x, y, r, p)
    drawBodyPattern(c, x, y, r, body, p)
    drawWing(c, x, y, r, outfit.wing, body, p)
    drawEye(c, x, y, r, outfit.eye, body, dead, p)
    drawBeak(c, x, y, r, outfit.beak, p)
    outfit.hat?.let { drawHat(c, x, y, r, it, p) }
    c.restoreToCount(save)
}
