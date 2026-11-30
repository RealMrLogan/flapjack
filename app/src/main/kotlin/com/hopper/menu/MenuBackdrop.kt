package com.hopper.menu

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import com.hopper.Palette
import com.hopper.drawPillarDown
import com.hopper.drawPillarUp
import com.hopper.mix

/**
 * Static menu scene from the 1280×800 design: sky, stars, moon, hills, edge pillars, ground.
 * Scaled to the view height; things on the left/right third stay pinned to that edge, the rest stays centred.
 * Horizontal sizes shrink further on narrow (phone portrait) screens so the edge pillars don't meet.
 */
class MenuBackdrop(c: Context) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()
    private var sky = Palette.SKY
    private var ground = Palette.INK
    private var pillar = Palette.MINT
    private var cap = Palette.MINT

    init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO }

    fun setColors(sky: Int, ground: Int, pillar: Int, cap: Int) {
        this.sky = sky; this.ground = ground; this.pillar = pillar; this.cap = cap
        invalidate()
    }

    private var s = 1f  // vertical: design px → screen px
    private var sx = 1f // horizontal and round things

    /** Design x → screen x, anchored by the design x [anchor] (default: the point itself). */
    private fun x(v: Float, anchor: Float = v) = v * sx + when {
        anchor < 427 -> 0f
        anchor > 853 -> width - 1280 * sx
        else -> width / 2f - 640 * sx
    }

    override fun onDraw(c: Canvas) {
        s = height / 800f
        sx = minOf(s, width / 500f) // 500: tablet portrait (800 dp wide) still gets the full height scale
        c.drawColor(sky)

        p.color = Palette.MUTED
        star(c, 142f, 92f, 2f); star(c, 361.5f, 181.5f, 1.5f); star(c, 982f, 122f, 2f)
        star(c, 1151.5f, 241.5f, 1.5f); star(c, 761.5f, 61.5f, 1.5f)

        p.color = Palette.MOON
        c.drawCircle(x(1088f), 118 * s, 48 * sx, p)
        p.color = sky
        c.drawCircle(x(1114f), 106 * s, 48 * sx, p)

        p.color = mix(sky, Palette.WHITE, 0.06f)
        hill(c, -200f, 520f, 760f, 520f)
        hill(c, 700f, 470f, 900f, 600f)
        p.color = mix(sky, Palette.WHITE, 0.12f)
        hill(c, 260f, 590f, 820f, 420f)

        drawPillarDown(c, x(70f), 120 * sx, -20 * s, 280 * s, 22 * s, pillar, cap, p)
        drawPillarUp(c, x(70f), 120 * sx, 500 * s, height.toFloat(), 22 * s, pillar, cap, p)
        drawPillarDown(c, x(1090f), 120 * sx, -20 * s, 180 * s, 22 * s, pillar, cap, p)
        drawPillarUp(c, x(1090f), 120 * sx, 410 * s, height.toFloat(), 22 * s, pillar, cap, p)

        p.color = ground
        c.drawRect(0f, 704 * s, width.toFloat(), height.toFloat(), p)
        p.color = Palette.LINE
        c.drawRect(0f, 704 * s, width.toFloat(), 710 * s, p)
    }

    private fun star(c: Canvas, cx: Float, cy: Float, rad: Float) = c.drawCircle(x(cx), cy * s, rad * sx, p)

    private fun hill(c: Canvas, left: Float, top: Float, w: Float, h: Float) {
        val mid = left + w / 2
        r.set(x(left, mid), top * s, x(left + w, mid), (top + h) * s)
        c.drawRoundRect(r, h / 2 * s, h / 2 * s, p)
    }
}
