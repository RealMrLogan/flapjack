package com.hopper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

// All tuning is in screen heights (H) so it plays the same on every resolution.
private const val GRAVITY = 2.6f
private const val FLAP = -0.75f
private const val SPEED = 0.35f
private const val GAP = 0.27f
private const val PIPE_W = 0.15f
private const val SPACING = 0.6f
private const val RADIUS = 0.028f
private const val GROUND = 0.88f
private const val N = 4 // pipe slots, recycled

private const val READY = 0
private const val PLAYING = 1
private const val DEAD = 2

private fun paint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

/** Circle vs the two pipe rectangles (above gapTop, below gapBot). */
fun hits(cx: Float, cy: Float, r: Float, px: Float, pw: Float, gapTop: Float, gapBot: Float): Boolean {
    val dx = cx - cx.coerceIn(px, px + pw)
    val dyTop = maxOf(0f, cy - gapTop)
    val dyBot = maxOf(0f, gapBot - cy)
    val r2 = r * r - dx * dx
    return dyTop * dyTop < r2 || dyBot * dyBot < r2
}

/** Point on the pipe closest to the ball centre: where the hit happened. Writes into out[0..1]. */
fun contact(cx: Float, cy: Float, px: Float, pw: Float, gapTop: Float, gapBot: Float, out: FloatArray) {
    out[0] = cx.coerceIn(px, px + pw)
    out[1] = if (cy < (gapTop + gapBot) / 2) minOf(cy, gapTop) else maxOf(cy, gapBot)
}

private const val BURST_NS = 400_000_000L

/** Whole game in one hardware-accelerated View: no bitmaps, no allocations per frame. */
class GameView(c: Context) : View(c) {
    private val sky = paint(0xFF1E2A44.toInt())
    private val pipe = paint(0xFFE0855A.toInt())
    private val ground = paint(0xFF3C3550.toInt())
    private val body = paint(0xFFF2D45C.toInt())
    private val eye = paint(0xFF1E2A44.toInt())
    private val text = paint(0xFFFFFFFF.toInt()).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val burst = paint(0xFFFFFFFF.toInt())
    private val hit = FloatArray(2) // collision point, shown by the burst

    private val px = FloatArray(N)
    private val gapTop = FloatArray(N)
    private val passed = BooleanArray(N)

    private var w = 0f; private var h = 0f
    private var birdX = 0f; private var birdY = 0f; private var vel = 0f
    private var state = READY
    private var score = 0
    private var scoreText = "0"
    private var lastNs = 0L
    private var deadAtNs = 0L

    override fun onSizeChanged(nw: Int, nh: Int, ow: Int, oh: Int) {
        w = nw.toFloat(); h = nh.toFloat()
        text.textSize = 0.08f * h
        reset()
    }

    private fun reset() {
        state = READY; score = 0; scoreText = "0"
        birdX = w * 0.3f; birdY = h * 0.45f; vel = 0f
        for (i in 0 until N) respawn(i, w + h * (0.3f + i * SPACING))
    }

    private fun respawn(i: Int, x: Float) {
        px[i] = x; passed[i] = false
        gapTop[i] = h * (0.12f + Random.nextFloat() * (GROUND - 0.24f - GAP))
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked != MotionEvent.ACTION_DOWN) return true
        if (state == DEAD) {
            if (System.nanoTime() - deadAtNs > 500_000_000L) reset() // delay so a panic tap doesn't skip the score
            return true
        }
        state = PLAYING
        vel = FLAP * h
        performClick()
        return true
    }

    override fun performClick() = super.performClick()

    private fun update(dt: Float) {
        if (state != PLAYING) return // dead = frozen in place
        val groundY = GROUND * h
        val r = RADIUS * h
        vel += GRAVITY * h * dt
        birdY = maxOf(r, birdY + vel * dt)
        if (birdY + r >= groundY) {
            birdY = groundY - r
            hit[0] = birdX; hit[1] = groundY
            die()
            return
        }

        val pw = PIPE_W * h
        val gap = GAP * h
        for (i in 0 until N) {
            px[i] -= SPEED * h * dt
            if (px[i] + pw < 0) respawn(i, px[i] + N * SPACING * h)
            if (!passed[i] && px[i] + pw < birdX) { passed[i] = true; scoreText = (++score).toString() }
            if (hits(birdX, birdY, r, px[i], pw, gapTop[i], gapTop[i] + gap)) {
                contact(birdX, birdY, px[i], pw, gapTop[i], gapTop[i] + gap, hit)
                die()
                return
            }
        }
    }

    private fun die() {
        state = DEAD
        deadAtNs = System.nanoTime()
    }

    override fun onDraw(c: Canvas) {
        val now = System.nanoTime()
        // clamp: no tunnelling after a stall/resume
        val dt = if (lastNs == 0L) 0f else minOf((now - lastNs) / 1e9f, 1 / 30f)
        lastNs = now
        update(dt)

        c.drawPaint(sky)
        val pw = PIPE_W * h
        val gap = GAP * h
        val groundY = GROUND * h
        val r = RADIUS * h
        for (i in 0 until N) {
            if (px[i] > w) continue
            c.drawRect(px[i], 0f, px[i] + pw, gapTop[i], pipe)
            c.drawRect(px[i], gapTop[i] + gap, px[i] + pw, groundY, pipe)
        }
        c.drawRect(0f, groundY, w, h, ground)
        c.drawCircle(birdX, birdY, r, body)
        c.drawCircle(birdX + r * 0.4f, birdY - r * 0.3f, r * 0.22f, eye)
        if (state == DEAD && now - deadAtNs < BURST_NS) {
            // Burst at the hit point: a flash that shrinks while a ring expands, both fading out.
            val t = (now - deadAtNs).toFloat() / BURST_NS
            burst.alpha = (255 * (1 - t)).toInt()
            burst.style = Paint.Style.FILL
            c.drawCircle(hit[0], hit[1], r * 0.8f * (1 - t), burst)
            burst.style = Paint.Style.STROKE
            burst.strokeWidth = r * 0.3f
            c.drawCircle(hit[0], hit[1], r * (0.5f + 2.5f * t), burst)
        }
        c.drawText(if (state == READY) "TAP" else scoreText, w / 2, h * 0.15f, text)

        postInvalidateOnAnimation() // vsync-paced loop; stops by itself when the activity isn't visible
    }
}
