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

/** Wing shade for a body colour. */
fun wingOf(body: Int) = mix(body, 0xFF000000.toInt(), 0.12f)

/**
 * The character: body circle of radius [r] centred at ([x],[y]) in [body]'s colours and pattern, wing, eye, beak,
 * and [hat] (null or "No hat" = bare head).
 * [tiltDeg] rotates it (nose up is negative). [dead] draws X eyes.
 */
fun drawHopper(c: Canvas, x: Float, y: Float, r: Float, tiltDeg: Float, body: Cosmetic, hat: Cosmetic?, dead: Boolean, p: Paint) {
    val eye = body.accent
    val save = c.save()
    c.rotate(tiltDeg, x, y)
    p.color = body.color
    c.drawCircle(x, y, r, p)
    drawBodyPattern(c, x, y, r, body, p)
    p.color = wingOf(body.color)
    c.drawRoundRect(x - 1.214f * r, y - 0.357f * r, x - 0.214f * r, y + 0.286f * r, 0.32f * r, 0.32f * r, p)
    val ex = x + 0.4f * r
    val ey = y - 0.29f * r
    if (dead) {
        p.color = eye
        p.style = Paint.Style.STROKE
        p.strokeWidth = 0.2f * r
        p.strokeCap = Paint.Cap.ROUND
        val d = 0.22f * r
        c.drawLine(ex - d, ey - d, ex + d, ey + d, p)
        c.drawLine(ex - d, ey + d, ex + d, ey - d, p)
        p.style = Paint.Style.FILL
    } else {
        p.color = Palette.WHITE
        c.drawCircle(ex, ey, 0.32f * r, p)
        p.color = eye
        c.drawCircle(x + 0.5f * r, ey, 0.143f * r, p)
    }
    p.color = Palette.CORAL
    c.drawRoundRect(x + 0.714f * r, y + 0.07f * r, x + 1.25f * r, y + 0.39f * r, 0.16f * r, 0.16f * r, p)
    if (hat != null) drawHat(c, x, y, r, hat, p)
    c.restoreToCount(save)
}
