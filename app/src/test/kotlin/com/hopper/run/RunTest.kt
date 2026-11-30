package com.hopper.run

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RunTest {
    private fun run() = Run(1280f, 800f, Random(1))
    private fun Run.stepFor(seconds: Float) = repeat((seconds * 60).toInt()) { step(1 / 60f) }
    private fun Run.stepUntilDead() { while (phase != Phase.DEAD) step(1 / 60f) }

    /** Moves every pipe far away so only what the test sets up can be touched. */
    private fun Run.clearPipes() { for (i in 0 until n) px[i] = 1e6f + i * 1e3f }

    @Test fun waitsForFirstTap() {
        val r = run()
        val y = r.birdY
        r.stepFor(1f)
        assertEquals(Phase.READY, r.phase)
        assertEquals(y, r.birdY)
    }

    @Test fun freezesWhereItHitsTheGround() {
        val r = run()
        r.clearPipes()
        r.tap()
        r.stepFor(3f)
        assertEquals(Phase.DEAD, r.phase)
        assertEquals(r.groundY - r.radius, r.birdY)
        assertEquals(r.groundY, r.hit[1])
        r.stepFor(1f)
        assertEquals(r.groundY - r.radius, r.birdY) // stays put
    }

    @Test fun restartNeedsTheDelay() {
        val r = run()
        r.clearPipes()
        r.tap()
        r.stepUntilDead()
        r.tap()
        assertEquals(Phase.DEAD, r.phase)
        assertFalse(r.canRestart)
        r.step(RESTART_DELAY_S)
        assertTrue(r.canRestart)
        r.tap()
        assertEquals(Phase.READY, r.phase)
    }

    @Test fun collectsACoinOnce() {
        val r = run()
        r.clearPipes()
        r.tap()
        r.step(0f)
        // Put slot 0's coin right on the ball (its pipe sits safely to the left).
        r.px[0] = r.birdX - (r.coinX(0) - r.px[0])
        r.coinY[0] = r.birdY
        r.step(0.001f)
        r.step(0.001f)
        assertEquals(1, r.coins)
        assertTrue(r.coinTaken[0])
    }

    @Test fun restartClearsScoreAndCoins() {
        val r = run()
        r.clearPipes()
        r.tap(); r.step(0f)
        r.px[0] = r.birdX - (r.coinX(0) - r.px[0]); r.coinY[0] = r.birdY
        r.step(0.001f)
        r.stepFor(3f)
        r.step(RESTART_DELAY_S)
        r.tap()
        assertEquals(0, r.coins)
        assertEquals(0, r.score)
    }
}
