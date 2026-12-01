package io.github.realmrlogan.flapjack

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/** Hat shapes. Drawing only: hats never take part in collisions. */
enum class Hat { NONE, PARTY, CAP, CROWN, TOP, BOW, HALO, BEANIE, CAT_EARS, BOPPERS, BUNNY_EARS, CHEF, COWBOY, VIKING, WIZARD }

// Scratch shapes reused by every call (sprites are only drawn on the UI thread), so hats allocate nothing.
private val path = Path()
private val oval = RectF()

// Unit 5-point star outline (outer radius 1, inner 0.45), point up; computed once at load.
private val starX = FloatArray(10) { i -> (if (i % 2 == 0) 1f else 0.45f) * kotlin.math.sin(i * Math.PI / 5).toFloat() }
private val starY = FloatArray(10) { i -> -(if (i % 2 == 0) 1f else 0.45f) * kotlin.math.cos(i * Math.PI / 5).toFloat() }

private fun drawStar(c: Canvas, cx: Float, cy: Float, s: Float, p: Paint) {
    path.reset()
    path.moveTo(cx + starX[0] * s, cy + starY[0] * s)
    for (i in 1 until 10) path.lineTo(cx + starX[i] * s, cy + starY[i] * s)
    path.close()
    c.drawPath(path, p)
}

/** A headband hugging the top of the head (for ears and boppers). Leaves [p] in FILL. */
private fun drawHeadband(c: Canvas, x: Float, y: Float, r: Float, p: Paint) {
    p.style = Paint.Style.STROKE
    p.strokeWidth = 0.16f * r
    oval.set(x - 0.96f * r, y - 0.96f * r, x + 0.96f * r, y + 0.96f * r)
    c.drawArc(oval, 215f, 105f, false, p) // stops short of the eye
    p.style = Paint.Style.FILL
}

/** Fills a triangle. */
private fun tri(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, p: Paint) {
    path.reset()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.close()
    c.drawPath(path, p)
}

/**
 * A hat for a character of radius [r] centred at ([x],[y]): it sits on the head, within about
 * y - 2.1r .. y - 0.6r and x - 1.1r .. x + 1.2r, clear of the eye and beak. To draw a hat on its own (store tiles), pick ([x],[y]) so that band lands where you want it.
 */
fun drawHat(c: Canvas, x: Float, y: Float, r: Float, look: Cosmetic, p: Paint) {
    val color = look.color
    val accent = look.accent
    val extra = look.extra
    when (look.hat) {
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
        Hat.BOW -> {
            p.color = color
            tri(c, x - 0.12f * r, y - 1.08f * r, x - 0.7f * r, y - 1.42f * r, x - 0.66f * r, y - 0.78f * r, p)
            tri(c, x - 0.08f * r, y - 1.08f * r, x + 0.5f * r, y - 1.42f * r, x + 0.46f * r, y - 0.78f * r, p)
            p.color = accent
            c.drawCircle(x - 0.1f * r, y - 1.08f * r, 0.17f * r, p)
        }
        Hat.HALO -> {
            p.style = Paint.Style.STROKE
            oval.set(x - 0.58f * r, y - 1.62f * r, x + 0.58f * r, y - 1.28f * r)
            p.color = accent // soft glow under the ring
            p.strokeWidth = 0.3f * r
            c.drawOval(oval, p)
            p.color = color
            p.strokeWidth = 0.14f * r
            c.drawOval(oval, p)
            p.style = Paint.Style.FILL
            p.color = extra
            drawStar(c, x + 0.72f * r, y - 1.72f * r, 0.16f * r, p)
            drawStar(c, x - 0.74f * r, y - 1.2f * r, 0.12f * r, p)
        }
        Hat.BEANIE -> {
            p.color = color
            oval.set(x - 0.64f * r, y - 1.5f * r, x + 0.64f * r, y - 0.1f * r)
            c.drawArc(oval, 180f, 180f, true, p)
            p.color = accent
            c.drawRoundRect(x - 0.7f * r, y - 0.94f * r, x + 0.7f * r, y - 0.7f * r, 0.1f * r, 0.1f * r, p)
            c.drawRect(x - 0.62f * r, y - 1.22f * r, x + 0.62f * r, y - 1.1f * r, p)
            p.color = extra
            c.drawCircle(x, y - 1.56f * r, 0.22f * r, p)
        }
        Hat.CAT_EARS -> {
            p.color = color
            drawHeadband(c, x, y, r, p)
            tri(c, x - 0.8f * r, y - 0.62f * r, x - 0.2f * r, y - 0.98f * r, x - 0.72f * r, y - 1.5f * r, p)
            tri(c, x - 0.08f * r, y - 1.0f * r, x + 0.52f * r, y - 0.86f * r, x + 0.3f * r, y - 1.5f * r, p)
            p.color = accent
            tri(c, x - 0.64f * r, y - 0.78f * r, x - 0.36f * r, y - 0.94f * r, x - 0.68f * r, y - 1.24f * r, p)
            tri(c, x + 0.06f * r, y - 1.0f * r, x + 0.36f * r, y - 0.92f * r, x + 0.28f * r, y - 1.26f * r, p)
        }
        Hat.BOPPERS -> {
            p.color = color
            drawHeadband(c, x, y, r, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.1f * r
            c.drawLine(x - 0.3f * r, y - 0.94f * r, x - 0.6f * r, y - 1.68f * r, p)
            c.drawLine(x + 0.2f * r, y - 0.96f * r, x + 0.42f * r, y - 1.7f * r, p)
            p.style = Paint.Style.FILL
            p.color = accent
            c.drawCircle(x - 0.6f * r, y - 1.7f * r, 0.22f * r, p)
            c.drawCircle(x + 0.42f * r, y - 1.72f * r, 0.22f * r, p)
            p.color = extra
            c.drawCircle(x - 0.66f * r, y - 1.77f * r, 0.07f * r, p)
            c.drawCircle(x + 0.36f * r, y - 1.79f * r, 0.07f * r, p)
        }
        Hat.BUNNY_EARS -> {
            p.color = color
            drawHeadband(c, x, y, r, p)
            for (side in 0..1) {
                val bx = if (side == 0) x - 0.3f * r else x + 0.2f * r
                val save = c.save()
                c.rotate(if (side == 0) -12f else 10f, bx, y - 0.92f * r)
                p.color = color
                oval.set(bx - 0.19f * r, y - 2.02f * r, bx + 0.19f * r, y - 0.82f * r)
                c.drawOval(oval, p)
                p.color = accent
                oval.set(bx - 0.09f * r, y - 1.86f * r, bx + 0.09f * r, y - 1.0f * r)
                c.drawOval(oval, p)
                c.restoreToCount(save)
            }
        }
        Hat.CHEF -> {
            p.color = color
            c.drawCircle(x - 0.36f * r, y - 1.32f * r, 0.32f * r, p)
            c.drawCircle(x + 0.3f * r, y - 1.32f * r, 0.32f * r, p)
            c.drawCircle(x - 0.03f * r, y - 1.5f * r, 0.38f * r, p)
            c.drawRoundRect(x - 0.52f * r, y - 1.2f * r, x + 0.46f * r, y - 0.76f * r, 0.08f * r, 0.08f * r, p)
            p.color = accent
            c.drawRect(x - 0.52f * r, y - 0.96f * r, x + 0.46f * r, y - 0.86f * r, p)
        }
        Hat.COWBOY -> {
            p.color = color
            path.reset() // crown with a dented top
            path.moveTo(x - 0.44f * r, y - 0.92f * r)
            path.lineTo(x - 0.5f * r, y - 1.5f * r)
            path.quadTo(x - 0.25f * r, y - 1.64f * r, x, y - 1.46f * r)
            path.quadTo(x + 0.25f * r, y - 1.64f * r, x + 0.5f * r, y - 1.5f * r)
            path.lineTo(x + 0.44f * r, y - 0.92f * r)
            path.close()
            c.drawPath(path, p)
            p.color = accent
            c.drawRect(x - 0.46f * r, y - 1.14f * r, x + 0.46f * r, y - 1.0f * r, p)
            p.color = color
            path.reset() // brim curling up at both ends
            path.moveTo(x - 1.05f * r, y - 1.16f * r)
            path.quadTo(x + 0.02f * r, y - 0.76f * r, x + 1.1f * r, y - 1.16f * r)
            path.quadTo(x + 0.02f * r, y - 0.46f * r, x - 1.05f * r, y - 1.16f * r)
            path.close()
            c.drawPath(path, p)
        }
        Hat.VIKING -> {
            p.color = extra
            path.reset()
            for (side in 0..1) { // horns
                val s = if (side == 0) -1f else 1f
                path.moveTo(x + s * 0.5f * r, y - 0.98f * r)
                path.quadTo(x + s * 1.06f * r, y - 1.06f * r, x + s * 1.0f * r, y - 1.8f * r)
                path.quadTo(x + s * 0.84f * r, y - 1.3f * r, x + s * 0.42f * r, y - 1.26f * r)
                path.close()
            }
            c.drawPath(path, p)
            p.color = color
            oval.set(x - 0.62f * r, y - 1.48f * r, x + 0.62f * r, y - 0.22f * r)
            c.drawArc(oval, 180f, 180f, true, p)
            p.color = accent
            c.drawRoundRect(x - 0.68f * r, y - 0.96f * r, x + 0.68f * r, y - 0.74f * r, 0.1f * r, 0.1f * r, p)
            c.drawRect(x - 0.07f * r, y - 1.46f * r, x + 0.07f * r, y - 0.96f * r, p)
        }
        Hat.WIZARD -> {
            p.color = color
            path.reset() // cone with the tip flopping back
            path.moveTo(x - 0.56f * r, y - 0.9f * r)
            path.quadTo(x - 0.22f * r, y - 1.5f * r, x - 0.56f * r, y - 2.06f * r)
            path.quadTo(x + 0.18f * r, y - 1.62f * r, x + 0.5f * r, y - 0.9f * r)
            path.close()
            c.drawPath(path, p)
            p.color = accent
            c.drawRoundRect(x - 0.82f * r, y - 0.98f * r, x + 0.74f * r, y - 0.78f * r, 0.1f * r, 0.1f * r, p)
            drawStar(c, x - 0.02f * r, y - 1.24f * r, 0.2f * r, p)
            drawStar(c, x - 0.3f * r, y - 1.62f * r, 0.12f * r, p)
            c.drawCircle(x - 0.56f * r, y - 2.04f * r, 0.1f * r, p)
        }
    }
}
