package com.hopper.cosmetics

import com.hopper.Slot
import com.hopper.Cosmetic

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.View
import com.hopper.Fonts
import com.hopper.Hat
import com.hopper.Palette
import com.hopper.drawCoin
import com.hopper.drawHat
import com.hopper.drawBeak
import com.hopper.drawBodyPattern
import com.hopper.drawEye
import com.hopper.drawHopper
import com.hopper.drawWing
import com.hopper.drawPillarDown
import com.hopper.drawPillarUp
import com.hopper.mix
import com.hopper.drawSkyDecor
import com.hopper.GOLD_COIN
import com.hopper.Outfit
import com.hopper.wingOf

/*
 * The wardrobe's custom views. Each draws itself with preallocated Paints/RectF/Path and allocates nothing in draw().
 */

private fun View.px(dp: Float) = dp * resources.displayMetrics.density

/**
 * One item in the grid: a single square View drawing the item's art, border, wearing check and price badge.
 * Character parts are shown on the character, wearing what [wearer] gives for the other parts (no hat).
 */
class ItemTile(c: Context, val item: Cosmetic, wearer: (Slot) -> Cosmetic) : View(c) {
    private var picked = false
    private var action = WardrobeAction.WEAR
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Fonts.display
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 16f, resources.displayMetrics)
    }
    private val price = item.price.toString()
    private val box = RectF()
    private val r = RectF()
    private val sky = Path()
    private val check = Path()
    private val body = wearer(Slot.BODY) // eye and wing tiles take some colours from the player's body
    private var dash: DashPathEffect? = null

    init {
        isFocusable = true
        isClickable = true
    }

    /** Updates the tile's state; redraws only if something changed. */
    fun bind(selected: Boolean, a: WardrobeAction) {
        if (selected == picked && a == action && contentDescription != null) return
        picked = selected
        action = a
        isSelected = selected // TalkBack says "selected"
        contentDescription = when (a) {
            WardrobeAction.WEARING -> "${item.name}, wearing"
            WardrobeAction.WEAR -> item.name
            WardrobeAction.BUY -> "${item.name}, ${item.price} coins"
            WardrobeAction.LOCKED -> "${item.name}, ${item.price} coins, locked"
        }
        invalidate()
    }

    override fun onMeasure(w: Int, h: Int) {
        val size = getDefaultSize(suggestedMinimumWidth, w)
        setMeasuredDimension(size, size) // tiles stay square
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val pad = px(10f) // room for the badges that overlap the tile's edges; also the gap between tiles
        box.set(pad, pad, w - pad, h - pad)
        val u = box.width() / 112f
        r.set(box.centerX() - 38 * u, box.centerY() - 38 * u, box.centerX() + 38 * u, box.centerY() + 38 * u)
        sky.reset()
        sky.addRoundRect(r, 14 * u, 14 * u, Path.Direction.CW)
        dash = DashPathEffect(floatArrayOf(9 * u, 7 * u), 0f)
        // Check mark from a 24-unit icon, 18 dp across, centred on the badge.
        val s = px(18f) / 24
        val bx = box.right - px(10f)
        val by = box.top + px(10f)
        check.reset()
        check.moveTo(bx + (5 - 12) * s, by + (12.5f - 12) * s)
        check.lineTo(bx + (9.5f - 12) * s, by + (17 - 12) * s)
        check.lineTo(bx + (19 - 12) * s, by + (7.5f - 12) * s)
    }

    override fun onDraw(c: Canvas) {
        val radius = px(22f)
        val wearing = action == WardrobeAction.WEARING
        val locked = action == WardrobeAction.LOCKED
        fill.color = Palette.PANEL
        c.drawRoundRect(box, radius, radius, fill)

        val save = c.save()
        drawArt(c)
        c.restoreToCount(save)
        if (locked) {
            // Fade locked art with a 55% tile-coloured veil: same look as a 45% alpha layer, no offscreen buffer.
            fill.color = (Palette.PANEL and 0x00FFFFFF) or (140 shl 24)
            c.drawRoundRect(box, radius, radius, fill)
        }

        val bw = px(if (picked) 4f else if (wearing) 3f else 2f)
        line.color = if (picked) Palette.CORAL else if (wearing) Palette.MINT else Palette.LINE
        line.strokeWidth = bw
        r.set(box)
        r.inset(bw / 2, bw / 2)
        c.drawRoundRect(r, radius - bw / 2, radius - bw / 2, line)

        if (wearing) {
            val bx = box.right - px(10f)
            val by = box.top + px(10f)
            fill.color = Palette.SCREEN
            c.drawCircle(bx, by, px(17f), fill)
            fill.color = Palette.MINT
            c.drawCircle(bx, by, px(14f), fill)
            line.color = Palette.INK
            line.strokeWidth = px(3f)
            c.drawPath(check, line)
        }
        if (action == WardrobeAction.BUY || locked) drawPrice(c, locked)
    }

    private fun drawArt(c: Canvas) {
        val u = box.width() / 112f
        val cx = box.centerX()
        val cy = box.centerY()
        when (item.slot) {
            // Each tile shows only its own part; the preview shows the whole character.
            Slot.BODY -> {
                fill.color = item.color
                c.drawCircle(cx, cy, 34 * u, fill)
                drawBodyPattern(c, cx, cy, 34 * u, item, fill)
            }
            // Parts are drawn by the character's functions, placed so the part's own area is centred.
            // Eye and wing colours can depend on the body, so they use the player's current body.
            Slot.EYE -> { val hr = 90 * u; drawEye(c, cx - 0.4f * hr, cy + 0.29f * hr, hr, item, body, false, fill) }
            Slot.BEAK -> { val hr = 80 * u; drawBeak(c, cx - 1.05f * hr, cy - 0.27f * hr, hr, item, fill) }
            Slot.WING -> { val hr = 52 * u; drawWing(c, cx + 0.72f * hr, cy - 0.06f * hr, hr, item, body, fill) }
            Slot.HAT -> if (item.hat == Hat.NONE) {
                line.color = Palette.MUTED
                line.strokeWidth = 4 * u
                line.pathEffect = dash
                c.drawCircle(cx, cy, 24 * u, line)
                line.pathEffect = null
            } else {
                val hr = 38 * u
                drawHat(c, cx - 0.1f * hr, cy + 1.3f * hr, hr, item, fill) // hat band centred
            }
            Slot.BACKGROUND -> {
                r.set(cx - 38 * u, cy - 38 * u, cx + 38 * u, cy + 38 * u)
                val save = c.save()
                c.clipPath(sky)
                c.drawColor(item.color)
                drawSkyDecor(c, r.left, r.top, r.right, r.bottom - 16 * u, item, fill)
                fill.color = mix(item.color, Palette.WHITE, 0.08f)
                c.drawCircle(cx - 12 * u, r.bottom + 18 * u, 44 * u, fill)
                fill.color = item.accent
                c.drawRect(r.left, r.bottom - 16 * u, r.right, r.bottom, fill)
                fill.color = Palette.LINE
                c.drawRect(r.left, r.bottom - 16 * u, r.right, r.bottom - 13 * u, fill)
                c.restoreToCount(save)
            }
            Slot.COIN -> drawCoin(c, cx, cy, 32 * u, item, fill)
            Slot.OBSTACLE -> {
                val w = 30 * u
                drawPillarDown(c, cx - w / 2, w, box.top + 14 * u, cy - 12 * u, 8 * u, item, fill)
                drawPillarUp(c, cx - w / 2, w, cy + 12 * u, box.bottom - 14 * u, 8 * u, item, fill)
            }
        }
    }

    /** Coin (or lock) + price pill overlapping the tile's bottom edge. */
    private fun drawPrice(c: Canvas, locked: Boolean) {
        val icon = px(8f)
        val w = px(4f) + 2 * icon + px(4f) + text.measureText(price) + px(10f)
        val h = px(24f)
        val cy = box.bottom - px(4f)
        r.set(box.centerX() - w / 2, cy - h / 2, box.centerX() + w / 2, cy + h / 2)
        r.inset(-px(3f), -px(3f))
        fill.color = Palette.SCREEN
        c.drawRoundRect(r, h, h, fill)
        r.inset(px(3f), px(3f))
        fill.color = if (locked) Palette.QUIET else Palette.INK
        c.drawRoundRect(r, h, h, fill)
        val ix = r.left + px(4f) + icon
        if (locked) {
            line.color = Palette.MUTED
            line.strokeWidth = px(2f)
            c.drawRoundRect(ix - px(6f), cy - px(1f), ix + px(6f), cy + px(7f), px(2f), px(2f), line)
            c.drawLine(ix - px(4f), cy - px(1f), ix - px(4f), cy - px(4f), line)
            c.drawLine(ix + px(4f), cy - px(1f), ix + px(4f), cy - px(4f), line)
            c.drawArc(ix - px(4f), cy - px(8f), ix + px(4f), cy, 180f, 180f, false, line)
        } else {
            drawCoin(c, ix, cy, icon, GOLD_COIN, fill)
        }
        text.color = if (locked) Palette.MUTED else Palette.SUN
        c.drawText(price, ix + icon + px(4f), cy - (text.ascent() + text.descent()) / 2, text)
    }
}

/** The try-on scene: sky, hill, ground, a pillar pair with a coin, and the character in its outfit. */
class PreviewScene(c: Context) : View(c) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val oval = RectF()
    private lateinit var outfit: Outfit
    private lateinit var bg: Cosmetic
    private lateinit var coin: Cosmetic
    private lateinit var obstacle: Cosmetic

    init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO } // the name and button say it

    fun show(look: (Slot) -> Cosmetic) {
        outfit = Outfit(look); bg = look(Slot.BACKGROUND); coin = look(Slot.COIN); obstacle = look(Slot.OBSTACLE)
        invalidate()
    }

    override fun onDraw(c: Canvas) {
        if (!::outfit.isInitialized) return
        val w = width.toFloat()
        val h = height.toFloat()
        c.drawColor(bg.color)
        drawSkyDecor(c, 0f, 0f, w, h - 0.09f * h, bg, fill)
        fill.color = mix(bg.color, Palette.WHITE, 0.06f)
        oval.set(-0.2f * w, 0.78f * h, 1.4f * w, 1.6f * h)
        c.drawOval(oval, fill)
        val ground = h - 0.09f * h
        fill.color = bg.accent
        c.drawRect(0f, ground, w, h, fill)
        fill.color = Palette.LINE
        c.drawRect(0f, ground, w, ground + px(4f), fill)

        val pw = 0.13f * w
        val px0 = 0.8f * w
        val cap = 0.3f * pw
        drawPillarDown(c, px0, pw, 0f, 0.18f * h, cap, obstacle, fill)
        drawPillarUp(c, px0, pw, 0.56f * h, ground, cap, obstacle, fill)
        drawCoin(c, px0 + pw / 2, 0.37f * h, 0.45f * pw, coin, fill)

        val r = minOf(0.25f * w, 0.19f * h)
        drawHopper(c, 0.4f * w, 0.58f * h, r, -8f, outfit, false, fill)
    }
}

private val ICON_PILLAR = Cosmetic("icon_pillar", Slot.OBSTACLE, "", 0, Palette.MINT, 0xFF4FB88C.toInt())

/** Small picture for a slot's tab, filling the icon. [on]: the tab is selected (its background is coral). */
class SlotIcon(private val slot: Slot, private val size: Int) : Drawable() {
    var on = false
        set(v) { field = v; invalidateSelf() }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun getIntrinsicWidth() = size
    override fun getIntrinsicHeight() = size

    override fun draw(c: Canvas) {
        val b = bounds
        val cx = b.exactCenterX()
        val cy = b.exactCenterY()
        val q = minOf(b.width(), b.height()) / 30f
        when (slot) {
            Slot.BODY -> { p.color = Palette.SUN; c.drawCircle(cx, cy, 13 * q, p) }
            Slot.EYE -> {
                p.color = Palette.WHITE; c.drawCircle(cx, cy, 13 * q, p)
                p.color = Palette.INK; c.drawCircle(cx + 4 * q, cy, 6 * q, p)
            }
            Slot.BEAK -> {
                p.color = if (on) Palette.INK else Palette.CORAL // a coral beak would vanish on the coral tab
                path.reset()
                path.moveTo(cx - 11 * q, cy - 11 * q); path.lineTo(cx + 14 * q, cy); path.lineTo(cx - 11 * q, cy + 11 * q); path.close()
                c.drawPath(path, p)
            }
            Slot.WING -> { // three feathers, longest on top
                p.color = wingOf(Palette.SUN)
                c.drawRoundRect(cx - 14 * q, cy - 12 * q, cx + 13 * q, cy - 4 * q, 4 * q, 4 * q, p)
                c.drawRoundRect(cx - 8 * q, cy - 4 * q, cx + 13 * q, cy + 4 * q, 4 * q, 4 * q, p)
                c.drawRoundRect(cx - 2 * q, cy + 4 * q, cx + 13 * q, cy + 12 * q, 4 * q, 4 * q, p)
            }
            Slot.HAT -> {
                p.color = if (on) Palette.INK else Palette.CORAL // a coral hat would vanish on the coral tab
                path.reset()
                path.moveTo(cx, cy - 15 * q); path.lineTo(cx + 13 * q, cy + 14 * q); path.lineTo(cx - 13 * q, cy + 14 * q); path.close()
                c.drawPath(path, p)
            }
            Slot.BACKGROUND -> {
                p.color = 0xFF7B6FD0.toInt()
                val l = cx - 16 * q; val t = cy - 10 * q; val w = 32 * q; val h = 20 * q
                path.reset()
                path.moveTo(l, t + h); path.lineTo(l + 0.35f * w, t + 0.2f * h); path.lineTo(l + 0.55f * w, t + 0.6f * h)
                path.lineTo(l + 0.75f * w, t); path.lineTo(l + w, t + h); path.close()
                c.drawPath(path, p)
            }
            Slot.COIN -> drawCoin(c, cx, cy, 13 * q, GOLD_COIN, p)
            Slot.OBSTACLE -> drawPillarUp(c, cx - 8 * q, 16 * q, cy - 15 * q, cy + 15 * q, 4 * q, ICON_PILLAR, p)
        }
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(cf: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
