package com.hopper.run

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View

/** Colours the renderer needs; the game doesn't know where they come from. */
class Skin(
    val body: Int, val eye: Int,
    val sky: Int, val ground: Int,
    val coin: Int, val coinShine: Int,
    val pipe: Int, val pipeCap: Int,
)

private const val WHITE = 0xFFFFFFFF.toInt()
private const val DIM = 0x99000000.toInt()

private fun paint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

/**
 * Humble view: draws a [Run] and forwards taps. No bitmaps, no allocations per frame.
 * [onRunOver] gets the coins collected, once per run.
 * [onIdleChanged] says when the game is waiting for a tap (ready / result shown), so screen buttons can show.
 */
class GameView(
    c: Context,
    private val skin: Skin,
    private val onRunOver: (coins: Int) -> Unit,
    private val onIdleChanged: (idle: Boolean) -> Unit,
) : View(c) {
    private val ground = paint(skin.ground)
    private val pipe = paint(skin.pipe)
    private val cap = paint(skin.pipeCap)
    private val coin = paint(skin.coin)
    private val shine = paint(skin.coinShine)
    private val body = paint(skin.body)
    private val eye = paint(skin.eye)
    private val burst = paint(WHITE)
    private val big = paint(WHITE).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
    private val msg = paint(WHITE).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
    private val hud = paint(WHITE).apply { typeface = Typeface.DEFAULT_BOLD }

    private lateinit var run: Run
    private var lastNs = 0L
    // Strings are rebuilt only when their number changes.
    private var shownScore = -1
    private var scoreText = ""
    private var shownCoins = -1
    private var coinText = ""
    private var resultText = ""
    private var idle = true

    override fun onSizeChanged(nw: Int, nh: Int, ow: Int, oh: Int) {
        run = Run(nw.toFloat(), nh.toFloat())
        big.textSize = 0.08f * nh
        msg.textSize = 0.05f * nh
        hud.textSize = 0.045f * nh
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) {
            run.tap()
            performClick()
            invalidate()
        }
        return true
    }

    override fun performClick() = super.performClick()

    override fun onDraw(c: Canvas) {
        val now = System.nanoTime()
        // clamp: no tunnelling after a stall/resume
        val dt = if (lastNs == 0L) 0f else minOf((now - lastNs) / 1e9f, 1 / 30f)
        lastNs = now
        val wasPlaying = run.phase == Phase.PLAYING
        run.step(dt)
        if (wasPlaying && run.phase == Phase.DEAD) {
            resultText = if (run.coins == 1) "+1 coin" else "+${run.coins} coins"
            onRunOver(run.coins)
        }

        draw(c, run)

        // Only animate while something moves; idle screens cost nothing on battery.
        val nowIdle = !(run.phase == Phase.PLAYING || (run.phase == Phase.DEAD && !run.canRestart))
        if (nowIdle) lastNs = 0L else postInvalidateOnAnimation()
        if (nowIdle != idle) {
            idle = nowIdle
            post { onIdleChanged(nowIdle) } // not mid-draw: the listener changes other views
        }
    }

    private fun draw(c: Canvas, r: Run) {
        val w = r.w
        val h = r.h
        c.drawColor(skin.sky)
        val capH = 0.03f * h
        for (i in 0 until r.n) {
            if (r.px[i] > w) continue
            val x = r.px[i]
            val top = r.gapTop[i]
            val bot = top + r.gap
            c.drawRect(x, 0f, x + r.pipeW, top - capH, pipe)
            c.drawRect(x, top - capH, x + r.pipeW, top, cap)
            c.drawRect(x, bot, x + r.pipeW, bot + capH, cap)
            c.drawRect(x, bot + capH, x + r.pipeW, r.groundY, pipe)
            if (!r.coinTaken[i]) {
                val cx = r.coinX(i)
                c.drawCircle(cx, r.coinY[i], r.coinR, coin)
                c.drawCircle(cx - r.coinR * 0.3f, r.coinY[i] - r.coinR * 0.3f, r.coinR * 0.35f, shine)
            }
        }
        c.drawRect(0f, r.groundY, w, h, ground)

        c.drawCircle(r.birdX, r.birdY, r.radius, body)
        c.drawCircle(r.birdX + r.radius * 0.4f, r.birdY - r.radius * 0.3f, r.radius * 0.22f, eye)

        if (r.phase == Phase.DEAD && r.sinceDeath < BURST_S) {
            // Burst at the hit point: a flash that shrinks while a ring expands, both fading out.
            val t = r.sinceDeath / BURST_S
            burst.alpha = (255 * (1 - t)).toInt()
            burst.style = Paint.Style.FILL
            c.drawCircle(r.hit[0], r.hit[1], r.radius * 0.8f * (1 - t), burst)
            burst.style = Paint.Style.STROKE
            burst.strokeWidth = r.radius * 0.3f
            c.drawCircle(r.hit[0], r.hit[1], r.radius * (0.5f + 2.5f * t), burst)
        }

        if (r.score != shownScore) { shownScore = r.score; scoreText = r.score.toString() }
        if (r.coins != shownCoins) { shownCoins = r.coins; coinText = r.coins.toString() }
        c.drawText(if (r.phase == Phase.READY) "Tap to fly" else scoreText, w / 2, h * 0.15f, big)
        c.drawCircle(h * 0.05f, h * 0.065f, r.coinR, coin)
        c.drawText(coinText, h * 0.085f, h * 0.08f, hud)

        if (r.canRestart) {
            c.drawColor(DIM)
            c.drawText(resultText, w / 2, h * 0.42f, msg)
            c.drawText("Tap to restart", w / 2, h * 0.52f, msg)
        }
    }
}
