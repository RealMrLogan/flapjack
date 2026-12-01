package io.github.realmrlogan.flapjack.run

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin
import kotlin.random.Random

// All tuning is in screen heights (H) so it plays the same on every resolution.
private const val GRAVITY = 2.6f
private const val FLAP = -0.75f
private const val SPEED = 0.35f
private const val GAP = 0.27f
private const val PIPE_W = 0.15f
private const val SPACING = 0.6f
private const val RADIUS = 0.028f
private const val COIN_R = 0.022f
private const val GROUND = 0.88f

// Look only, never gameplay: the wing beat after each tap, and the hat drifting up off the head while falling.
const val FLAP_S = 0.22f          // one wing beat
const val WING_BEAT_DEG = 55f     // how far the wing swings up at the top of the beat
private const val HAT_FALL_SPEED = 0.9f // falling speed (in H per second) at which the hat floats fully
private const val HAT_EASE = 10f        // per second: how quickly the hat follows
private const val TILT_EASE = 14f       // per second: how quickly the tilt follows the speed (no snapping on a tap)

// Bonus coins: most coins are worth 1; now and then one is worth 2 or 3, drawn bigger so kids spot it.
private const val COIN_3_CHANCE = 0.05f
private const val COIN_2_CHANCE = 0.12f

/** Value of a newly spawned coin, from a uniform [roll] in 0..1. */
fun coinValueFor(roll: Float) = when {
    roll < COIN_3_CHANCE -> 3
    roll < COIN_3_CHANCE + COIN_2_CHANCE -> 2
    else -> 1
}

/** Size of a coin worth [value] relative to a 1-coin; drawn and hit size alike, so a pickup matches what kids see. */
fun coinScale(value: Int) = 1f + 0.2f * (value - 1)

const val BURST_S = 0.4f
const val RESTART_DELAY_S = 0.6f // so a panic tap right after dying doesn't skip the result

enum class Phase { READY, PLAYING, PAUSED, DEAD } // PAUSED: mid-run, waiting for a tap to carry on

/**
 * One run of the game: pure simulation in pixels, no Android types, no allocations after construction.
 * Pipes live in recycled slots; slot i also owns the coin that sits halfway to the next pipe.
 */
class Run(val w: Float, val h: Float, private val rnd: Random = Random.Default) {
    val radius = RADIUS * h
    val pipeW = PIPE_W * h
    val gap = GAP * h
    val groundY = GROUND * h
    val coinR = COIN_R * h
    private val spacing = SPACING * h

    /** Enough slots that a recycled pipe always reappears off the right edge, even on 20:9 landscape phones. */
    val n = ceil(w / spacing).toInt() + 2
    val px = FloatArray(n)
    val gapTop = FloatArray(n)
    val coinY = FloatArray(n)
    val coinTaken = BooleanArray(n)
    val coinValue = IntArray(n)
    private val passed = BooleanArray(n)

    val birdX = w * 0.3f
    var birdY = 0f; private set
    var vel = 0f; private set // px/s, + is down; the view tilts by it
    var phase = Phase.READY; private set
    var score = 0; private set
    var coins = 0; private set
    private var paid = 0 // coins already handed to the wallet
    var sinceDeath = 0f; private set
    var sinceFlap = FLAP_S; private set // seconds since the last tap; FLAP_S or more = wing at rest
    var hatLift = 0f; private set       // 0..1: how far the hat floats off the head
    var tiltDeg = 0f; private set       // nose up is negative; eases towards the speed-based angle

    /** Wing angle for this moment of the beat: up and back down once per tap. */
    val wingLiftDeg get() = if (sinceFlap < FLAP_S) WING_BEAT_DEG * sin(PI.toFloat() * sinceFlap / FLAP_S) else 0f
    val hit = FloatArray(2) // where the run ended, for the burst effect

    val canRestart get() = phase == Phase.DEAD && sinceDeath >= RESTART_DELAY_S

    init { reset() }

    fun coinX(i: Int) = px[i] + (pipeW + spacing) / 2
    fun coinRadius(i: Int) = coinR * coinScale(coinValue[i])

    fun tap() {
        when (phase) {
            Phase.DEAD -> if (canRestart) reset()
            else -> { phase = Phase.PLAYING; vel = FLAP * h; sinceFlap = 0f }
        }
    }

    /** Holds a live run still (app left, shade pulled down); the next tap carries on. */
    fun pause() { if (phase == Phase.PLAYING) phase = Phase.PAUSED }

    /** Coins earned since the last call, so leaving mid-run keeps them and nothing is paid twice. */
    fun takeUnpaid(): Int = (coins - paid).also { paid = coins }

    /**
     * Carries [old] on at this run's size (rotation, split screen), paused. Everything is scaled by height,
     * like the tuning; pipes keep their distance from the character and their order.
     */
    fun continueFrom(old: Run) {
        if (old.phase == Phase.READY) return
        val k = h / old.h
        phase = if (old.phase == Phase.DEAD) Phase.DEAD else Phase.PAUSED
        score = old.score; coins = old.coins; paid = old.paid; sinceDeath = old.sinceDeath
        birdY = old.birdY * k; vel = old.vel * k; hatLift = old.hatLift; tiltDeg = old.tiltDeg
        hit[0] = birdX + (old.hit[0] - old.birdX) * k; hit[1] = old.hit[1] * k
        val order = (0 until old.n).sortedBy { old.px[it] } // allocates, but only on a resize
        val m = minOf(n, old.n)
        for (j in 0 until m) {
            val i = order[j]
            px[j] = birdX + (old.px[i] - old.birdX) * k
            gapTop[j] = old.gapTop[i] * k; coinY[j] = old.coinY[i] * k
            coinTaken[j] = old.coinTaken[i]; coinValue[j] = old.coinValue[i]; passed[j] = old.passed[i]
        }
        for (j in m until n) respawn(j, px[j - 1] + spacing)
    }

    fun step(dt: Float) {
        if (phase == Phase.DEAD) { sinceDeath += dt; return }
        if (phase != Phase.PLAYING) return

        sinceFlap = minOf(sinceFlap + dt, FLAP_S)
        // The hat lags behind when falling from the top of a hop, and settles back when rising.
        val hatTarget = (vel / (HAT_FALL_SPEED * h)).coerceIn(0f, 1f)
        hatLift += (hatTarget - hatLift) * minOf(1f, HAT_EASE * dt)
        // Nose up when rising: a flap (-0.75h/s) aims for ~-25°, a long fall tips towards 60°.
        val tiltTarget = (vel / h * 40f).coerceIn(-25f, 60f)
        tiltDeg += (tiltTarget - tiltDeg) * minOf(1f, TILT_EASE * dt)

        vel += GRAVITY * h * dt
        birdY = maxOf(radius, birdY + vel * dt)
        if (birdY + radius >= groundY) {
            birdY = groundY - radius
            hit[0] = birdX; hit[1] = groundY
            die()
            return
        }
        for (i in 0 until n) {
            px[i] -= SPEED * h * dt
            if (px[i] + spacing < 0) respawn(i, px[i] + n * spacing) // pipe and its coin both off-screen
            if (!coinTaken[i] && overlaps(birdX, birdY, radius, coinX(i), coinY[i], coinRadius(i))) { coinTaken[i] = true; coins += coinValue[i] }
            if (hits(birdX, birdY, radius, px[i], pipeW, gapTop[i], gapTop[i] + gap)) {
                contact(birdX, birdY, px[i], pipeW, gapTop[i], gapTop[i] + gap, hit)
                die()
                return
            }
            if (!passed[i] && px[i] + pipeW < birdX) { passed[i] = true; score++ } // after the hit test: a crash isn't a pass
        }
    }

    private fun die() {
        phase = Phase.DEAD // frozen in place: step() no longer moves anything
        sinceDeath = 0f
    }

    private fun reset() {
        phase = Phase.READY; score = 0; coins = 0; paid = 0; sinceDeath = 0f
        birdY = h * 0.45f; vel = 0f; sinceFlap = FLAP_S; hatLift = 0f; tiltDeg = 0f
        for (i in 0 until n) respawn(i, w + h * 0.3f + i * spacing)
    }

    private fun respawn(i: Int, x: Float) {
        px[i] = x; passed[i] = false; coinTaken[i] = false
        gapTop[i] = h * (0.12f + rnd.nextFloat() * (GROUND - 0.24f - GAP))
        coinY[i] = h * (0.2f + rnd.nextFloat() * (GROUND - 0.4f))
        coinValue[i] = coinValueFor(rnd.nextFloat())
    }
}
