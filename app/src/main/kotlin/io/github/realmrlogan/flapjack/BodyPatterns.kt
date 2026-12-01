package io.github.realmrlogan.flapjack

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/** Markings on the character's body. Drawing only. */
enum class BodyPattern { PLAIN, CHEEKS, SPOTS, STRIPES, BELLY, STAR, HEART, ZIGZAG, HALF, ROBOT, RAINBOW, GALAXY }

// Scratch geometry reused every frame so drawing allocates nothing.
private val zig = Path()
private val oval = RectF()

// Marks as (x, y, radius) in units of r, all clear of the eye, beak and wing and inside the body.
private val SPOTS = floatArrayOf(-0.45f, -0.6f, 0.2f, -0.05f, -0.78f, 0.12f, 0.1f, 0.6f, 0.22f, -0.5f, 0.55f, 0.15f, 0.55f, 0.5f, 0.14f)
private val STARDUST = floatArrayOf(0.25f, 0.35f, 0.07f, 0.45f, 0.62f, 0.09f, -0.05f, 0.8f, 0.07f, -0.6f, 0.5f, 0.08f, -0.15f, -0.8f, 0.07f, -0.7f, -0.3f, 0.06f)
// Short vertical stripes as (x, yTop, yBottom) in units of r, ends kept inside the circle.
private val STRIPES = floatArrayOf(-0.6f, -0.67f, -0.42f, -0.3f, -0.82f, -0.48f, 0f, -0.87f, -0.55f, -0.3f, 0.45f, 0.82f, 0f, 0.5f, 0.87f, 0.3f, 0.45f, 0.82f)

/**
 * Markings on a body circle of radius [r] at ([x],[y]), drawn after the body and before the wing, eye and beak.
 * The canvas is already rotated with the character.
 */
fun drawBodyPattern(c: Canvas, x: Float, y: Float, r: Float, look: Cosmetic, p: Paint) {
    val width = p.strokeWidth
    val cap = p.strokeCap
    val join = p.strokeJoin
    p.color = look.extra
    when (look.pattern) {
        BodyPattern.PLAIN -> Unit
        BodyPattern.CHEEKS -> {
            oval.set(x + 0.22f * r, y + 0.09f * r, x + 0.62f * r, y + 0.35f * r)
            c.drawOval(oval, p)
        }
        BodyPattern.SPOTS -> dots(c, x, y, r, SPOTS, p)
        BodyPattern.STRIPES -> {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.16f * r
            p.strokeCap = Paint.Cap.ROUND
            for (i in STRIPES.indices step 3) {
                c.drawLine(x + STRIPES[i] * r, y + STRIPES[i + 1] * r, x + STRIPES[i] * r, y + STRIPES[i + 2] * r, p)
            }
        }
        BodyPattern.BELLY -> {
            oval.set(x - 0.4f * r, y + 0.05f * r, x + 0.7f * r, y + 0.85f * r)
            c.drawOval(oval, p)
        }
        BodyPattern.STAR -> drawStar(c, x + 0.1f * r, y + 0.52f * r, 0.36f * r, 0.16f * r, 5, p)
        BodyPattern.HEART -> drawHeart(c, x + 0.12f * r, y + 0.5f * r, 0.3f * r, p)
        BodyPattern.ZIGZAG -> {
            zig.reset()
            zig.moveTo(x - 0.7f * r, y + 0.45f * r)
            for (i in 0 until 4) zig.lineTo(x + (-0.42f + 0.28f * i) * r, y + (if (i % 2 == 0) 0.3f else 0.56f) * r)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.16f * r
            p.strokeCap = Paint.Cap.ROUND
            p.strokeJoin = Paint.Join.ROUND
            c.drawPath(zig, p)
        }
        BodyPattern.HALF -> {
            oval.set(x - r, y - r, x + r, y + r)
            c.drawArc(oval, 10f, 160f, false, p)
        }
        BodyPattern.ROBOT -> {
            c.drawCircle(x - 0.55f * r, y - 0.5f * r, 0.08f * r, p)
            c.drawCircle(x - 0.2f * r, y - 0.75f * r, 0.08f * r, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.09f * r
            c.drawRoundRect(x - 0.3f * r, y + 0.18f * r, x + 0.5f * r, y + 0.7f * r, 0.14f * r, 0.14f * r, p)
            p.style = Paint.Style.FILL
            p.color = look.accent
            c.drawCircle(x - 0.02f * r, y + 0.44f * r, 0.11f * r, p)
            c.drawCircle(x + 0.24f * r, y + 0.44f * r, 0.11f * r, p)
        }
        BodyPattern.RAINBOW -> {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.14f * r
            arch(c, x, y, r, 0.5f, Palette.CORAL, p)
            arch(c, x, y, r, 0.36f, Palette.SUN, p)
            arch(c, x, y, r, 0.22f, look.extra, p)
        }
        BodyPattern.GALAXY -> {
            dots(c, x, y, r, STARDUST, p)
            drawStar(c, x - 0.12f * r, y + 0.5f * r, 0.24f * r, 0.07f * r, 4, p)
            drawStar(c, x - 0.45f * r, y - 0.55f * r, 0.18f * r, 0.05f * r, 4, p)
        }
    }
    p.style = Paint.Style.FILL
    p.strokeWidth = width
    p.strokeCap = cap
    p.strokeJoin = join
}

private fun dots(c: Canvas, x: Float, y: Float, r: Float, d: FloatArray, p: Paint) {
    for (i in d.indices step 3) c.drawCircle(x + d[i] * r, y + d[i + 1] * r, d[i + 2] * r, p)
}

/** One rainbow band: upper half-ring of radius [k]·r centred low on the belly. */
private fun arch(c: Canvas, x: Float, y: Float, r: Float, k: Float, color: Int, p: Paint) {
    p.color = color
    oval.set(x + (0.05f - k) * r, y + (0.7f - k) * r, x + (0.05f + k) * r, y + (0.7f + k) * r)
    c.drawArc(oval, 180f, 180f, false, p)
}
