package com.hopper

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/*
 * Shape-only sprites from the design canvas, shared by the game, menu backdrop and cosmetics previews.
 * All take one reusable FILL Paint and only change its colour (and briefly its style), so calling them
 * every frame allocates nothing. Geometry is in units of the sprite's radius / size, measured off the design.
 */

/** Hat shapes. Drawing only: hats never take part in collisions. */
enum class Hat { NONE, PARTY, CAP, CROWN, TOP }

// Scratch shapes reused by every call (sprites are only drawn on the UI thread), so hats allocate nothing.
private val path = Path()
private val oval = RectF()

/** Linear blend of two ARGB colours; t=0 → a, t=1 → b. */
fun mix(a: Int, b: Int, t: Float): Int {
    fun ch(shift: Int) = (((a ushr shift) and 0xFF) * (1 - t) + ((b ushr shift) and 0xFF) * t).toInt() shl shift
    return ch(24) or ch(16) or ch(8) or ch(0)
}

/** Wing shade for a body colour. */
fun wingOf(body: Int) = mix(body, 0xFF000000.toInt(), 0.12f)

/**
 * The character: body circle of radius [r] centred at ([x],[y]), wing, eye, beak, and an optional [hat].
 * [tiltDeg] rotates it (nose up is negative). [dead] draws X eyes.
 */
fun drawHopper(
    c: Canvas, x: Float, y: Float, r: Float, tiltDeg: Float, body: Int, eye: Int, dead: Boolean, p: Paint,
    hat: Hat = Hat.NONE, hatColor: Int = 0, hatAccent: Int = 0,
) {
    val save = c.save()
    c.rotate(tiltDeg, x, y)
    p.color = body
    c.drawCircle(x, y, r, p)
    p.color = wingOf(body)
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
    drawHat(c, x, y, r, hat, hatColor, hatAccent, p)
    c.restoreToCount(save)
}

/**
 * A hat for a character of radius [r] centred at ([x],[y]): it sits on the head, spanning about
 * y - 1.9r .. y - 0.7r. To draw a hat on its own (store tiles), pick ([x],[y]) so that band lands where you want it.
 */
fun drawHat(c: Canvas, x: Float, y: Float, r: Float, hat: Hat, color: Int, accent: Int, p: Paint) {
    when (hat) {
        Hat.NONE -> Unit
        Hat.PARTY -> {
            p.color = color
            path.reset()
            path.moveTo(x - 0.5f * r, y - 0.8f * r)
            path.lineTo(x + 0.4f * r, y - 0.8f * r)
            path.lineTo(x + 0.1f * r, y - 1.85f * r)
            path.close()
            c.drawPath(path, p)
            p.color = accent
            c.drawCircle(x + 0.1f * r, y - 1.85f * r, 0.18f * r, p)
            c.drawRoundRect(x - 0.4f * r, y - 1.12f * r, x + 0.3f * r, y - 1.0f * r, 0.06f * r, 0.06f * r, p)
        }
        Hat.CAP -> {
            p.color = color
            oval.set(x - 0.62f * r, y - 1.38f * r, x + 0.62f * r, y - 0.14f * r)
            c.drawArc(oval, 180f, 180f, true, p)
            p.color = accent
            c.drawRoundRect(x + 0.2f * r, y - 0.84f * r, x + 1.1f * r, y - 0.68f * r, 0.08f * r, 0.08f * r, p)
            c.drawCircle(x, y - 1.38f * r, 0.1f * r, p)
        }
        Hat.CROWN -> {
            p.color = color
            path.reset()
            path.moveTo(x - 0.55f * r, y - 0.72f * r)
            path.lineTo(x - 0.55f * r, y - 1.42f * r)
            path.lineTo(x - 0.27f * r, y - 1.08f * r)
            path.lineTo(x, y - 1.52f * r)
            path.lineTo(x + 0.27f * r, y - 1.08f * r)
            path.lineTo(x + 0.55f * r, y - 1.42f * r)
            path.lineTo(x + 0.55f * r, y - 0.72f * r)
            path.close()
            c.drawPath(path, p)
            p.color = accent
            c.drawCircle(x, y - 0.9f * r, 0.12f * r, p)
        }
        Hat.TOP -> {
            p.color = color
            c.drawRoundRect(x - 0.42f * r, y - 1.62f * r, x + 0.42f * r, y - 0.78f * r, 0.08f * r, 0.08f * r, p)
            c.drawRoundRect(x - 0.72f * r, y - 0.88f * r, x + 0.72f * r, y - 0.74f * r, 0.07f * r, 0.07f * r, p)
            p.color = accent
            c.drawRect(x - 0.42f * r, y - 1.04f * r, x + 0.42f * r, y - 0.9f * r, p)
        }
    }
}

/** A coin of radius [r]: fill, rim ring, and a highlight. */
fun drawCoin(c: Canvas, x: Float, y: Float, r: Float, fill: Int, rim: Int, p: Paint) {
    p.color = rim
    c.drawCircle(x, y, r, p)
    p.color = fill
    c.drawCircle(x, y, r * 0.75f, p)
    p.color = mix(fill, Palette.WHITE, 0.6f)
    c.drawRoundRect(x - 0.45f * r, y - 0.6f * r, x - 0.05f * r, y + 0.1f * r, 0.2f * r, 0.2f * r, p)
}

/** Pillar hanging from [top] down to [bottom], cap band of height [capH] with rounded corners at the bottom end. */
fun drawPillarDown(c: Canvas, x: Float, w: Float, top: Float, bottom: Float, capH: Float, body: Int, cap: Int, p: Paint) {
    p.color = cap
    c.drawRoundRect(x, bottom - 2 * capH, x + w, bottom, capH, capH, p)
    p.color = body
    c.drawRect(x, top, x + w, bottom - capH, p)
}

/** Pillar standing from [bottom] up to [top], cap band with rounded corners at the top end. */
fun drawPillarUp(c: Canvas, x: Float, w: Float, top: Float, bottom: Float, capH: Float, body: Int, cap: Int, p: Paint) {
    p.color = cap
    c.drawRoundRect(x, top, x + w, top + 2 * capH, capH, capH, p)
    p.color = body
    c.drawRect(x, top + capH, x + w, bottom, p)
}
