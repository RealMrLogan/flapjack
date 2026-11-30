package com.hopper

/** The five things a player can customise. */
enum class Slot(val title: String) {
    BODY("Body"), HAT("Hats"), BACKGROUND("Background"), COIN("Coins"), OBSTACLE("Obstacles")
}

/**
 * One cosmetic. Colours by slot: body fill/eye, hat fill/trim, background sky/ground, coin fill/rim,
 * obstacle body/cap; [extra] is an optional third colour for patterns and decorations.
 * Each slot reads only its own shape field ([hat], [pattern], [scenery], [coinShape], [pillar]).
 */
class Cosmetic(
    val id: String, val slot: Slot, val name: String, val price: Int,
    val color: Int, val accent: Int, val extra: Int = 0,
    val hat: Hat = Hat.NONE,
    val pattern: BodyPattern = BodyPattern.PLAIN,
    val scenery: Scenery = Scenery.MOON,
    val coinShape: CoinShape = CoinShape.ROUND,
    val pillar: PillarPattern = PillarPattern.PLAIN,
)

/** Gold coin for icons and price badges, which always show gold whatever coin skin is worn. */
val GOLD_COIN = Cosmetic("icon_gold", Slot.COIN, "Gold", 0, Palette.SUN, Palette.SUN_DEEP)
