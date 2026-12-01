package io.github.realmrlogan.flapjack

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/** Wing shapes; each [Cosmetic] of slot WING picks one. */
enum class WingShape {
    CLASSIC, FEATHERS, LEAF, PAPER, BUTTERFLY, ANGEL, BAT, RAINBOW, PROPELLER, CAPE, FLAME, ICE, DRAGON, ROBOT, ROCKET
}

/** Wing shade for a body colour. */
fun wingOf(body: Int) = mix(body, 0xFF000000.toInt(), 0.12f)

// Scratch shapes reused by every call (UI thread only), so wings allocate nothing.
private val path = Path()
private val oval = RectF()

// Rainbow stripes, top to bottom: fixed so every rainbow is a real rainbow.
private val RAINBOW = intArrayOf(
    0xFFFF5A5A.toInt(), 0xFFFF9F43.toInt(), 0xFFFFD166.toInt(), 0xFF6FD6A8.toInt(), 0xFF4FA3F7.toInt(), 0xFF9B7BFF.toInt(),
)

// Path helpers in body units: (dx, dy) is the point (x + dx·r, y + dy·r).
private fun mv(x: Float, y: Float, r: Float, dx: Float, dy: Float) = path.moveTo(x + dx * r, y + dy * r)
private fun ln(x: Float, y: Float, r: Float, dx: Float, dy: Float) = path.lineTo(x + dx * r, y + dy * r)
private fun qd(x: Float, y: Float, r: Float, cx: Float, cy: Float, dx: Float, dy: Float) =
    path.quadTo(x + cx * r, y + cy * r, x + dx * r, y + dy * r)

/** A three-tongued flame, tongues trailing left, anchored at ([ax],[ay]) and [s] body-units big. Replaces [path]. */
private fun flamePath(ax: Float, ay: Float, s: Float) {
    path.reset()
    path.moveTo(ax - 0.05f * s, ay + 0.35f * s)
    path.quadTo(ax - 0.7f * s, ay + 0.45f * s, ax - 1.22f * s, ay + 0.1f * s)
    path.quadTo(ax - 0.8f * s, ay + 0.05f * s, ax - 1.1f * s, ay - 0.25f * s)
    path.quadTo(ax - 0.75f * s, ay - 0.2f * s, ax - 0.8f * s, ay - 0.55f * s)
    path.quadTo(ax - 0.3f * s, ay - 0.5f * s, ax - 0.05f * s, ay - 0.35f * s)
    path.quadTo(ax + 0.15f * s, ay, ax - 0.05f * s, ay + 0.35f * s)
    path.close()
}

/** Strokes [path] in [color] at [w] px, then puts [p] back to FILL. */
private fun outline(c: Canvas, color: Int, w: Float, p: Paint) {
    p.color = color
    p.style = Paint.Style.STROKE
    p.strokeWidth = w
    c.drawPath(path, p)
    p.style = Paint.Style.FILL
}

/**
 * The wing of a character of radius [r] centred at ([x],[y]), drawn over the body, under the eye and beak.
 * Bounds: today's wing is x−1.214r..x−0.214r, y−0.357r..y+0.286r; stay within about x−1.45r..x−0.05r,
 * y−0.55r..y+0.75r so it clears the eye (centre x+0.4r, y−0.29r, radius 0.32r) and hats (y−2.1r..y−0.6r).
 * CLASSIC: a rounded rectangle in [wingOf] the body colour. Other styles use [wing]'s own colours
 * (color = main, accent = detail, extra = third). Leaves [p] in FILL; allocates nothing.
 */
fun drawWing(c: Canvas, x: Float, y: Float, r: Float, wing: Cosmetic, body: Cosmetic, p: Paint) {
    val color = wing.color
    val accent = wing.accent
    val extra = wing.extra
    when (wing.wing) {
        WingShape.CLASSIC -> {
            p.color = wingOf(body.color)
            c.drawRoundRect(x - 1.214f * r, y - 0.357f * r, x - 0.214f * r, y + 0.286f * r, 0.32f * r, 0.32f * r, p)
        }
        WingShape.FEATHERS -> { // three fat feathers, longest in the middle
            p.color = extra
            c.drawRoundRect(x - 1.2f * r, y + 0.16f * r, x - 0.3f * r, y + 0.44f * r, 0.14f * r, 0.14f * r, p)
            p.color = accent
            c.drawRoundRect(x - 1.42f * r, y - 0.13f * r, x - 0.3f * r, y + 0.15f * r, 0.14f * r, 0.14f * r, p)
            p.color = color
            c.drawRoundRect(x - 1.3f * r, y - 0.44f * r, x - 0.3f * r, y - 0.16f * r, 0.14f * r, 0.14f * r, p)
            c.drawCircle(x - 0.38f * r, y, 0.3f * r, p)
        }
        WingShape.LEAF -> {
            path.reset()
            mv(x, y, r, -0.2f, 0.05f)
            qd(x, y, r, -0.6f, -0.65f, -1.42f, -0.3f)
            qd(x, y, r, -0.9f, 0.55f, -0.2f, 0.05f)
            path.close()
            p.color = color
            c.drawPath(path, p)
            path.reset() // midrib and two side veins
            mv(x, y, r, -0.25f, 0.04f); qd(x, y, r, -0.8f, -0.05f, -1.3f, -0.28f)
            mv(x, y, r, -0.6f, -0.04f); ln(x, y, r, -0.8f, -0.3f)
            mv(x, y, r, -0.9f, -0.1f); ln(x, y, r, -0.95f, 0.1f)
            outline(c, accent, 0.08f * r, p)
        }
        WingShape.PAPER -> { // folded paper-plane wing: light top face, darker underside
            path.reset()
            mv(x, y, r, -0.15f, 0.1f); ln(x, y, r, -1.42f, -0.45f); ln(x, y, r, -0.55f, 0.45f)
            path.close()
            p.color = accent
            c.drawPath(path, p)
            path.reset()
            mv(x, y, r, -0.15f, 0.1f); ln(x, y, r, -1.42f, -0.45f); ln(x, y, r, -0.35f, -0.25f)
            path.close()
            p.color = color
            c.drawPath(path, p)
        }
        WingShape.BUTTERFLY -> { // big top lobe, small bottom lobe, a spot on each
            p.color = color
            c.drawCircle(x - 0.88f * r, y - 0.2f * r, 0.34f * r, p)
            c.drawCircle(x - 0.68f * r, y + 0.32f * r, 0.26f * r, p)
            p.color = accent
            c.drawCircle(x - 0.92f * r, y - 0.22f * r, 0.14f * r, p)
            c.drawCircle(x - 0.7f * r, y + 0.36f * r, 0.1f * r, p)
            p.color = extra
            c.drawCircle(x - 0.42f * r, y + 0.05f * r, 0.13f * r, p)
        }
        WingShape.ANGEL -> { // soft top with three scalloped feathers; the outline draws the feather edges
            path.reset()
            oval.set(x - 1.3f * r, y - 0.42f * r, x - 0.2f * r, y + 0.15f * r)
            path.addOval(oval, Path.Direction.CW)
            path.addCircle(x - 1.1f * r, y + 0.08f * r, 0.18f * r, Path.Direction.CW)
            path.addCircle(x - 0.78f * r, y + 0.2f * r, 0.21f * r, Path.Direction.CW)
            path.addCircle(x - 0.44f * r, y + 0.24f * r, 0.2f * r, Path.Direction.CW)
            p.color = color
            c.drawPath(path, p)
            outline(c, accent, 0.06f * r, p)
        }
        WingShape.BAT -> { // straight top edge, three soft scallops underneath
            path.reset()
            mv(x, y, r, -0.25f, -0.3f)
            qd(x, y, r, -0.8f, -0.55f, -1.42f, -0.4f)
            qd(x, y, r, -1.0f, -0.12f, -1.1f, 0.25f)
            qd(x, y, r, -0.86f, 0.06f, -0.7f, 0.38f)
            qd(x, y, r, -0.48f, 0.1f, -0.25f, 0.3f)
            path.close()
            p.color = color
            c.drawPath(path, p)
            p.color = accent // little shoulder thumb
            c.drawCircle(x - 0.3f * r, y - 0.3f * r, 0.1f * r, p)
        }
        WingShape.RAINBOW -> { // six stripes stacked into a rounded wing
            val h = 0.15f * r
            for (i in 0 until 6) {
                val top = y - 0.45f * r + i * h
                val left = x - (1.42f - 0.06f * (i - 2.5f) * (i - 2.5f)) * r
                p.color = RAINBOW[i]
                c.drawRoundRect(left, top, x - 0.25f * r, top + h + 0.01f * r, h / 2, h / 2, p)
            }
        }
        WingShape.PROPELLER -> { // shaft, two tilted blades, hub
            p.color = extra
            c.drawRoundRect(x - 0.8f * r, y - 0.07f * r, x - 0.2f * r, y + 0.07f * r, 0.07f * r, 0.07f * r, p)
            val save = c.save()
            c.rotate(25f, x - 0.8f * r, y)
            p.color = color
            oval.set(x - 0.94f * r, y - 0.56f * r, x - 0.66f * r, y)
            c.drawOval(oval, p)
            oval.set(x - 0.94f * r, y, x - 0.66f * r, y + 0.56f * r)
            c.drawOval(oval, p)
            c.restoreToCount(save)
            p.color = accent
            c.drawCircle(x - 0.8f * r, y, 0.15f * r, p)
        }
        WingShape.CAPE -> { // short cape from the shoulder, wavy hem trailing back
            path.reset()
            mv(x, y, r, -0.12f, -0.45f)
            qd(x, y, r, -0.6f, -0.55f, -1.0f, -0.35f)
            ln(x, y, r, -1.42f, 0.3f)
            qd(x, y, r, -1.15f, 0.35f, -1.0f, 0.6f)
            qd(x, y, r, -0.8f, 0.45f, -0.6f, 0.72f)
            qd(x, y, r, -0.4f, 0.5f, -0.18f, 0.7f)
            qd(x, y, r, -0.35f, 0.1f, -0.12f, -0.45f)
            path.close()
            p.color = color
            c.drawPath(path, p)
            path.reset() // one fold line
            mv(x, y, r, -0.55f, -0.38f); qd(x, y, r, -0.75f, 0.1f, -0.8f, 0.52f)
            outline(c, accent, 0.07f * r, p)
            p.color = extra // clasp
            c.drawCircle(x - 0.16f * r, y - 0.4f * r, 0.12f * r, p)
        }
        WingShape.FLAME -> {
            flamePath(x - 0.2f * r, y, r)
            p.color = color
            c.drawPath(path, p)
            flamePath(x - 0.3f * r, y + 0.05f * r, 0.6f * r)
            p.color = accent
            c.drawPath(path, p)
            p.color = extra
            c.drawCircle(x - 0.42f * r, y + 0.05f * r, 0.12f * r, p)
        }
        WingShape.ICE -> { // three crystal shards fanned from the shoulder
            path.reset()
            mv(x, y, r, -0.22f, 0f); ln(x, y, r, -0.8f, -0.16f); ln(x, y, r, -1.42f, 0f); ln(x, y, r, -0.8f, 0.16f); path.close()
            mv(x, y, r, -0.25f, -0.05f); ln(x, y, r, -0.6f, -0.45f); ln(x, y, r, -1.12f, -0.52f); ln(x, y, r, -0.75f, -0.2f); path.close()
            mv(x, y, r, -0.25f, 0.05f); ln(x, y, r, -0.62f, 0.42f); ln(x, y, r, -1.1f, 0.48f); ln(x, y, r, -0.75f, 0.2f); path.close()
            p.color = color
            c.drawPath(path, p)
            outline(c, accent, 0.06f * r, p)
        }
        WingShape.DRAGON -> { // spiky arm on top, ribbed membrane with soft scallops below
            path.reset()
            mv(x, y, r, -0.25f, -0.22f)
            ln(x, y, r, -1.32f, -0.38f)
            qd(x, y, r, -1.0f, -0.05f, -1.0f, 0.35f)
            qd(x, y, r, -0.78f, 0.12f, -0.55f, 0.42f)
            qd(x, y, r, -0.4f, 0.1f, -0.25f, 0.25f)
            path.close()
            p.color = accent
            c.drawPath(path, p)
            path.reset() // three little spikes along the arm
            mv(x, y, r, -0.5f, -0.24f); ln(x, y, r, -0.58f, -0.5f); ln(x, y, r, -0.7f, -0.27f)
            mv(x, y, r, -0.8f, -0.29f); ln(x, y, r, -0.9f, -0.54f); ln(x, y, r, -1.0f, -0.32f)
            mv(x, y, r, -1.08f, -0.34f); ln(x, y, r, -1.22f, -0.55f); ln(x, y, r, -1.28f, -0.37f)
            p.color = extra
            c.drawPath(path, p)
            path.reset() // arm and ribs
            mv(x, y, r, -0.25f, -0.22f); ln(x, y, r, -1.32f, -0.38f)
            mv(x, y, r, -0.85f, -0.3f); ln(x, y, r, -1.0f, 0.35f)
            mv(x, y, r, -0.55f, -0.26f); ln(x, y, r, -0.55f, 0.42f)
            outline(c, color, 0.1f * r, p)
        }
        WingShape.ROBOT -> { // three stepped metal plates, a rivet on each, big bolt at the shoulder
            p.color = color
            c.drawRoundRect(x - 1.38f * r, y - 0.44f * r, x - 0.25f * r, y - 0.14f * r, 0.08f * r, 0.08f * r, p)
            c.drawRoundRect(x - 1.0f * r, y + 0.2f * r, x - 0.25f * r, y + 0.48f * r, 0.08f * r, 0.08f * r, p)
            p.color = accent
            c.drawRoundRect(x - 1.2f * r, y - 0.12f * r, x - 0.25f * r, y + 0.18f * r, 0.08f * r, 0.08f * r, p)
            p.color = extra
            c.drawCircle(x - 1.22f * r, y - 0.29f * r, 0.08f * r, p)
            c.drawCircle(x - 1.04f * r, y + 0.03f * r, 0.08f * r, p)
            c.drawCircle(x - 0.84f * r, y + 0.34f * r, 0.08f * r, p)
            c.drawCircle(x - 0.3f * r, y + 0.03f * r, 0.15f * r, p)
        }
        WingShape.ROCKET -> { // booster tube with a nozzle and a flame out the back
            flamePath(x - 0.95f * r, y, 0.4f * r)
            p.color = 0xFFFF8A3D.toInt()
            c.drawPath(path, p)
            flamePath(x - 0.97f * r, y + 0.02f * r, 0.22f * r)
            p.color = 0xFFFFE066.toInt()
            c.drawPath(path, p)
            path.reset() // nozzle
            mv(x, y, r, -0.82f, -0.18f); ln(x, y, r, -1.0f, -0.26f); ln(x, y, r, -1.0f, 0.26f); ln(x, y, r, -0.82f, 0.18f)
            path.close()
            p.color = accent
            c.drawPath(path, p)
            p.color = color
            c.drawRoundRect(x - 0.86f * r, y - 0.28f * r, x - 0.12f * r, y + 0.28f * r, 0.28f * r, 0.28f * r, p)
            p.color = extra // stripe
            c.drawRect(x - 0.5f * r, y - 0.27f * r, x - 0.38f * r, y + 0.27f * r, p)
        }
    }
}
