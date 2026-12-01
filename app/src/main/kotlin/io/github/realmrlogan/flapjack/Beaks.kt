package io.github.realmrlogan.flapjack

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/** Beak shapes; each [Cosmetic] of slot BEAK picks one. */
enum class BeakShape {
    CLASSIC, POINTY, BUTTON, OPEN, DUCK, TOUCAN, PARROT, MUSTACHE, NOSE, LOLLIPOP, FLOWER, BLOWER, BUBBLE, RAINBOW, GOLD
}

// Scratch shapes reused by every call (UI thread only), so beaks allocate nothing.
private val path = Path()
private val oval = RectF()

// Five petal offsets round a flower centre, unit radius; computed once at load.
private val petalX = FloatArray(5) { i -> kotlin.math.sin(i * 2 * Math.PI / 5).toFloat() }
private val petalY = FloatArray(5) { i -> -kotlin.math.cos(i * 2 * Math.PI / 5).toFloat() }

/** Fills a triangle given in units of [r] from ([x],[y]). */
private fun tri(c: Canvas, x: Float, y: Float, r: Float, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, p: Paint) {
    path.reset()
    path.moveTo(x + x1 * r, y + y1 * r)
    path.lineTo(x + x2 * r, y + y2 * r)
    path.lineTo(x + x3 * r, y + y3 * r)
    path.close()
    c.drawPath(path, p)
}

/** A short beak that props held items (lollipop, flower, blower, bubble). */
private fun stubBeak(c: Canvas, x: Float, y: Float, r: Float, color: Int, p: Paint) {
    p.color = color
    c.drawRoundRect(x + 0.7f * r, y + 0.08f * r, x + 1.04f * r, y + 0.36f * r, 0.12f * r, 0.12f * r, p)
}

/**
 * The beak of a character of radius [r] centred at ([x],[y]), drawn over the eye and wing.
 * Bounds: today's beak is x+0.714r..x+1.25r, y+0.07r..y+0.39r; stay within about x+0.6r..x+1.5r,
 * y−0.05r..y+0.6r so it clears the eye (centre x+0.4r, y−0.29r, radius 0.32r) and hats (y−2.1r..y−0.6r).
 * CLASSIC: a coral rounded rectangle. Other styles use [beak]'s colours (color/accent/extra).
 * Leaves [p] in FILL.
 */
fun drawBeak(c: Canvas, x: Float, y: Float, r: Float, beak: Cosmetic, p: Paint) {
    val color = beak.color
    val accent = beak.accent
    val extra = beak.extra
    when (beak.beak) {
        BeakShape.CLASSIC -> {
            p.color = Palette.CORAL
            c.drawRoundRect(x + 0.714f * r, y + 0.07f * r, x + 1.25f * r, y + 0.39f * r, 0.16f * r, 0.16f * r, p)
        }
        BeakShape.POINTY -> {
            p.color = color
            tri(c, x, y, r, 0.66f, 0.04f, 1.42f, 0.24f, 0.66f, 0.44f, p)
            p.color = accent // lower jaw shade
            tri(c, x, y, r, 0.66f, 0.24f, 1.42f, 0.24f, 0.66f, 0.44f, p)
        }
        BeakShape.BUTTON -> {
            p.color = color
            c.drawCircle(x + 0.94f * r, y + 0.22f * r, 0.18f * r, p)
            p.color = accent
            c.drawCircle(x + 0.88f * r, y + 0.16f * r, 0.06f * r, p)
        }
        BeakShape.OPEN -> {
            p.color = accent // mouth inside
            oval.set(x + 0.68f * r, y + 0.12f * r, x + 1.2f * r, y + 0.48f * r)
            c.drawOval(oval, p)
            p.color = extra // tongue
            c.drawCircle(x + 0.88f * r, y + 0.38f * r, 0.1f * r, p)
            p.color = color
            tri(c, x, y, r, 0.66f, 0.02f, 1.44f, 0.14f, 0.66f, 0.24f, p)
            tri(c, x, y, r, 0.66f, 0.36f, 1.3f, 0.5f, 0.66f, 0.58f, p)
        }
        BeakShape.DUCK -> {
            p.color = color
            c.drawRoundRect(x + 0.66f * r, y + 0.12f * r, x + 1.2f * r, y + 0.36f * r, 0.1f * r, 0.1f * r, p)
            oval.set(x + 1.02f * r, y + 0.04f * r, x + 1.48f * r, y + 0.42f * r)
            c.drawOval(oval, p)
            p.color = accent // mouth line and nostril
            c.drawRoundRect(x + 0.74f * r, y + 0.23f * r, x + 1.42f * r, y + 0.28f * r, 0.03f * r, 0.03f * r, p)
            c.drawCircle(x + 1.2f * r, y + 0.13f * r, 0.04f * r, p)
        }
        BeakShape.TOUCAN -> {
            p.color = color
            path.reset()
            path.moveTo(x + 0.64f * r, y + 0.0f * r)
            path.quadTo(x + 1.3f * r, y - 0.04f * r, x + 1.5f * r, y + 0.34f * r)
            path.quadTo(x + 1.1f * r, y + 0.28f * r, x + 0.64f * r, y + 0.3f * r)
            path.close()
            c.drawPath(path, p)
            p.color = accent
            path.reset()
            path.moveTo(x + 0.64f * r, y + 0.3f * r)
            path.quadTo(x + 1.1f * r, y + 0.28f * r, x + 1.5f * r, y + 0.34f * r)
            path.quadTo(x + 1.2f * r, y + 0.56f * r, x + 0.64f * r, y + 0.52f * r)
            path.close()
            c.drawPath(path, p)
            p.color = extra // dark tip
            c.drawCircle(x + 1.42f * r, y + 0.33f * r, 0.08f * r, p)
        }
        BeakShape.PARROT -> {
            p.color = accent // lower jaw, behind the hook
            c.drawRoundRect(x + 0.66f * r, y + 0.28f * r, x + 1.06f * r, y + 0.48f * r, 0.1f * r, 0.1f * r, p)
            p.color = color
            path.reset()
            path.moveTo(x + 0.64f * r, y + 0.02f * r)
            path.quadTo(x + 1.4f * r, y - 0.02f * r, x + 1.3f * r, y + 0.5f * r)
            path.quadTo(x + 1.14f * r, y + 0.3f * r, x + 0.64f * r, y + 0.32f * r)
            path.close()
            c.drawPath(path, p)
        }
        BeakShape.MUSTACHE -> {
            p.color = color
            c.drawRoundRect(x + 0.72f * r, y + 0.04f * r, x + 1.14f * r, y + 0.26f * r, 0.1f * r, 0.1f * r, p)
            p.color = accent
            c.drawCircle(x + 0.84f * r, y + 0.34f * r, 0.13f * r, p)
            c.drawCircle(x + 1.06f * r, y + 0.34f * r, 0.13f * r, p)
            c.drawCircle(x + 0.68f * r, y + 0.27f * r, 0.08f * r, p) // curly ends
            c.drawCircle(x + 1.22f * r, y + 0.27f * r, 0.08f * r, p)
        }
        BeakShape.NOSE -> {
            p.color = color
            c.drawCircle(x + 1.0f * r, y + 0.24f * r, 0.27f * r, p)
            p.color = accent // shine
            c.drawCircle(x + 0.92f * r, y + 0.14f * r, 0.07f * r, p)
        }
        BeakShape.LOLLIPOP -> {
            p.color = Palette.WHITE // stick
            c.drawRoundRect(x + 0.9f * r, y + 0.18f * r, x + 1.24f * r, y + 0.27f * r, 0.04f * r, 0.04f * r, p)
            stubBeak(c, x, y, r, extra, p)
            p.color = color
            c.drawCircle(x + 1.3f * r, y + 0.22f * r, 0.19f * r, p)
            p.color = accent // swirl
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.06f * r
            oval.set(x + 1.21f * r, y + 0.13f * r, x + 1.39f * r, y + 0.31f * r)
            c.drawArc(oval, 0f, 270f, false, p)
            p.style = Paint.Style.FILL
        }
        BeakShape.FLOWER -> {
            p.color = Palette.MINT // stem
            c.drawRoundRect(x + 0.9f * r, y + 0.22f * r, x + 1.2f * r, y + 0.3f * r, 0.04f * r, 0.04f * r, p)
            stubBeak(c, x, y, r, extra, p)
            p.color = color
            for (i in 0 until 5) c.drawCircle(x + 1.28f * r + petalX[i] * 0.12f * r, y + 0.26f * r + petalY[i] * 0.12f * r, 0.09f * r, p)
            p.color = accent
            c.drawCircle(x + 1.28f * r, y + 0.26f * r, 0.08f * r, p)
        }
        BeakShape.BLOWER -> {
            stubBeak(c, x, y, r, extra, p)
            p.color = color
            c.drawRoundRect(x + 0.98f * r, y + 0.12f * r, x + 1.4f * r, y + 0.28f * r, 0.06f * r, 0.06f * r, p)
            p.color = accent
            c.drawRect(x + 1.08f * r, y + 0.12f * r, x + 1.15f * r, y + 0.28f * r, p)
            c.drawRect(x + 1.23f * r, y + 0.12f * r, x + 1.3f * r, y + 0.28f * r, p)
            p.style = Paint.Style.STROKE // the curl at the end
            p.strokeWidth = 0.08f * r
            oval.set(x + 1.24f * r, y + 0.22f * r, x + 1.46f * r, y + 0.44f * r)
            c.drawArc(oval, 270f, 270f, false, p)
            p.style = Paint.Style.FILL
        }
        BeakShape.BUBBLE -> {
            stubBeak(c, x, y, r, extra, p)
            p.color = color
            c.drawCircle(x + 1.18f * r, y + 0.26f * r, 0.29f * r, p)
            p.color = accent // shine
            oval.set(x + 1.04f * r, y + 0.08f * r, x + 1.16f * r, y + 0.2f * r)
            c.drawOval(oval, p)
        }
        BeakShape.RAINBOW -> {
            // Nested chevrons sharing the tip: color, orange-ish blend, accent, extra.
            p.color = color
            tri(c, x, y, r, 0.66f, 0.02f, 1.44f, 0.24f, 0.66f, 0.46f, p)
            p.color = mix(color, accent, 0.5f)
            tri(c, x, y, r, 0.84f, 0.07f, 1.44f, 0.24f, 0.84f, 0.41f, p)
            p.color = accent
            tri(c, x, y, r, 1.02f, 0.12f, 1.44f, 0.24f, 1.02f, 0.36f, p)
            p.color = extra
            tri(c, x, y, r, 1.2f, 0.17f, 1.44f, 0.24f, 1.2f, 0.31f, p)
        }
        BeakShape.GOLD -> {
            p.color = color
            c.drawRoundRect(x + 0.66f * r, y + 0.04f * r, x + 1.06f * r, y + 0.44f * r, 0.12f * r, 0.12f * r, p)
            tri(c, x, y, r, 0.9f, 0.04f, 1.44f, 0.24f, 0.9f, 0.44f, p)
            p.color = accent // deeper lower half
            tri(c, x, y, r, 0.66f, 0.26f, 1.44f, 0.24f, 0.66f, 0.44f, p)
            p.color = extra // shine streak and sparkle
            c.drawRoundRect(x + 0.74f * r, y + 0.1f * r, x + 1.08f * r, y + 0.16f * r, 0.03f * r, 0.03f * r, p)
            tri(c, x, y, r, 1.36f, 0.4f, 1.42f, 0.46f, 1.36f, 0.58f, p)
            tri(c, x, y, r, 1.36f, 0.4f, 1.3f, 0.46f, 1.36f, 0.58f, p)
        }
    }
}
