package com.hopper

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// pipe x 100..150, gap 200..300, radius 10
class HitsTest {
    @Test fun insideGapIsSafe() = assertFalse(hits(125f, 250f, 10f, 100f, 50f, 200f, 300f))
    @Test fun hitsTopPipe() = assertTrue(hits(125f, 205f, 10f, 100f, 50f, 200f, 300f))
    @Test fun hitsBottomPipe() = assertTrue(hits(125f, 295f, 10f, 100f, 50f, 200f, 300f))
    @Test fun clearBeforePipe() = assertFalse(hits(80f, 100f, 10f, 100f, 50f, 200f, 300f))
    @Test fun grazesCorner() = assertTrue(hits(95f, 195f, 10f, 100f, 50f, 200f, 300f))
    @Test fun missesCornerDiagonally() = assertFalse(hits(92f, 208f, 10f, 100f, 50f, 200f, 300f))
}
