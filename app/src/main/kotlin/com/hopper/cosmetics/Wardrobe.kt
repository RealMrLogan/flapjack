package com.hopper.cosmetics

/** What the wardrobe offers for an item: drives the big action button and the tile badges. */
enum class WardrobeAction { WEARING, WEAR, BUY, LOCKED }

fun wardrobeAction(equipped: Boolean, owned: Boolean, coins: Int, price: Int) = when {
    equipped -> WardrobeAction.WEARING
    owned -> WardrobeAction.WEAR
    coins >= price -> WardrobeAction.BUY
    else -> WardrobeAction.LOCKED
}

/** Grid columns for a grid [widthDp] wide: as many [cellDp] cells (tile + its gap) as fit, at least 3. */
fun tileColumns(widthDp: Int, cellDp: Int = 120) = maxOf(3, widthDp / cellDp)
