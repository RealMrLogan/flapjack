package io.github.realmrlogan.flapjack.run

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
        r.coinValue[0] = 1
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

class RunLookTest {
    private fun run() = Run(1280f, 800f, kotlin.random.Random(1)).also { r -> for (i in 0 until r.n) r.px[i] = 1e6f + i * 1e3f }

    @Test fun eachTapBeatsTheWingOnce() {
        val r = run()
        assertEquals(0f, r.wingLiftDeg)
        r.tap()
        r.step(FLAP_S / 2)
        assertEquals(WING_BEAT_DEG, r.wingLiftDeg, 0.5f) // top of the beat
        r.step(FLAP_S)
        assertEquals(0f, r.wingLiftDeg)
        r.tap()
        r.step(FLAP_S / 4)
        assertTrue(r.wingLiftDeg > 0f) // a new tap, a new beat
    }

    @Test fun hatFloatsWhileFallingAndSettlesAfterAFlap() {
        val r = run()
        r.tap()
        r.step(0.05f)
        assertEquals(0f, r.hatLift, 0.01f) // rising: hat on the head
        repeat(30) { r.step(1 / 60f) }       // past the top of the hop, falling
        val floating = r.hatLift
        assertTrue(floating > 0.3f)
        r.tap()
        repeat(12) { r.step(1 / 60f) }
        assertTrue(r.hatLift < floating / 2) // flapped: settling back down
    }
}

class RunTiltTest {
    @Test fun tiltEasesInsteadOfSnappingOnATap() {
        val r = Run(1280f, 800f, kotlin.random.Random(1)).also { r -> for (i in 0 until r.n) r.px[i] = 1e6f + i * 1e3f }
        r.tap()
        repeat(45) { r.step(1 / 60f) } // well into the fall: nose down
        val falling = r.tiltDeg
        assertTrue(falling > 20f)
        r.tap()
        r.step(1 / 60f)
        assertTrue(r.tiltDeg > 0f)           // one frame after the tap: still turning, not snapped to -25
        assertTrue(r.tiltDeg < falling)
        repeat(20) { r.step(1 / 60f) }
        assertTrue(r.tiltDeg < 0f)           // a third of a second later: nose up
    }
}

class BonusCoinTest {
    @Test fun mostCoinsAreOnesWithSomeTwosAndThrees() {
        assertEquals(3, coinValueFor(0f))
        assertEquals(2, coinValueFor(0.1f))
        assertEquals(1, coinValueFor(0.5f))
        val values = (0 until 1000).map { coinValueFor(it / 1000f) }
        assertEquals(50, values.count { it == 3 })
        assertEquals(120, values.count { it == 2 })
    }

    @Test fun aBonusCoinAddsItsValueAndIsBigger() {
        val r = Run(1280f, 800f, Random(1))
        for (i in 0 until r.n) r.px[i] = 1e6f + i * 1e3f
        r.tap(); r.step(0f)
        r.px[0] = r.birdX - (r.coinX(0) - r.px[0])
        r.coinY[0] = r.birdY
        r.coinValue[0] = 3
        assertTrue(r.coinRadius(0) > r.coinR)
        r.step(0.001f)
        assertEquals(3, r.coins)
    }
}

class RunPauseTest {
    private fun run(w: Float = 1280f, h: Float = 800f) =
        Run(w, h, kotlin.random.Random(1)).also { r -> for (i in 0 until r.n) r.px[i] = 1e6f + i * 1e3f }

    @Test fun pauseHoldsStillAndATapCarriesOn() {
        val r = run()
        r.tap(); r.step(0.1f)
        r.pause()
        val y = r.birdY
        r.step(1f)
        assertEquals(Phase.PAUSED, r.phase)
        assertEquals(y, r.birdY)
        r.tap()
        assertEquals(Phase.PLAYING, r.phase)
    }

    @Test fun coinsArePaidOnce() {
        val r = run()
        r.tap(); r.step(0f)
        r.px[0] = r.birdX - (r.coinX(0) - r.px[0]); r.coinY[0] = r.birdY; r.coinValue[0] = 2
        r.step(0.001f)
        assertEquals(2, r.takeUnpaid())
        assertEquals(0, r.takeUnpaid())
    }

    @Test fun aCrashIsNotAPass() {
        val r = run()
        r.tap(); r.step(0f)
        r.px[0] = r.birdX - r.pipeW - 1f // centre just past the pipe, circle still over its edge
        r.gapTop[0] = r.birdY + r.radius * 3 // inside the top pipe
        r.step(0.001f)
        assertEquals(Phase.DEAD, r.phase)
        assertEquals(0, r.score)
    }

    @Test fun rotationKeepsTheRunPaused() {
        val old = run(1280f, 800f)
        old.tap(); old.step(0.1f)
        old.px[0] = old.birdX + 200f; old.gapTop[0] = 300f
        val r = Run(800f, 1280f, kotlin.random.Random(2))
        r.continueFrom(old)
        val k = 1280f / 800f
        assertEquals(Phase.PAUSED, r.phase)
        assertEquals(old.birdY * k, r.birdY, 1e-3f)
        assertEquals(r.birdX + 200f * k, r.px[0], 1e-3f) // nearest pipe keeps its distance, scaled
        assertEquals(300f * k, r.gapTop[0], 1e-3f)
        for (j in 1 until r.n) assertTrue(r.px[j] > r.px[j - 1]) // still in order, so recycling stays even
    }
}
