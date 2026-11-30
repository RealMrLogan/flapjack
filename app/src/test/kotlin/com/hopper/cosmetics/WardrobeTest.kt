package com.hopper.cosmetics

import org.junit.Assert.assertEquals
import org.junit.Test

class WardrobeTest {
    @Test fun actionFollowsEquippedOwnedThenPrice() {
        assertEquals(WardrobeAction.WEARING, wardrobeAction(equipped = true, owned = true, coins = 0, price = 40))
        assertEquals(WardrobeAction.WEAR, wardrobeAction(equipped = false, owned = true, coins = 0, price = 40))
        assertEquals(WardrobeAction.BUY, wardrobeAction(equipped = false, owned = false, coins = 40, price = 40))
        assertEquals(WardrobeAction.LOCKED, wardrobeAction(equipped = false, owned = false, coins = 39, price = 40))
    }

    @Test fun columnsFillTheWidthButNeverDropBelowThree() {
        assertEquals(3, tileColumns(200))
        assertEquals(3, tileColumns(379))   // phone portrait
        assertEquals(4, tileColumns(538))   // phone landscape
        assertEquals(6, tileColumns(752))   // tablet landscape
    }

    @Test fun compactColumnsFitThreeRowsWithoutShrinkingTilesTooFar() {
        assertEquals(6, compactColumns(600, 343))  // phone landscape, 411 dp tall: 100 dp tiles, 3 rows = 300 dp
        assertEquals(6, compactColumns(600, 319))  // same phone minus a status bar
        assertEquals(6, compactColumns(600, 200))  // too short for 3 rows: capped at 96+ dp tiles
        assertEquals(3, compactColumns(300, 600))  // never below 3
    }
}
