package com.hopper.run

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// density 2: screen px = 2 × dp
class UiScaleTest {
    private fun card(wDp: Float, hDp: Float) = uiScale(wDp * 2, hDp * 2, 540f, 400f, 0.9f * 2)

    @Test fun tabletLandscapeMatchesDesign() = assertEquals(2f, card(1280f, 800f), 1e-4f)
    @Test fun phoneLandscapeUsesFloor() = assertEquals(1.8f, card(914f, 411f), 1e-4f)
    @Test fun phonePortraitFitsWidth() = assertTrue(500 * card(411f, 914f) < 411f * 2)
    @Test fun tabletPortraitFitsWidth() = assertTrue(500 * card(800f, 1280f) < 800f * 2)
    @Test fun cardFitsShortScreens() = assertTrue(359 * card(914f, 300f) < 300f * 2)
}
