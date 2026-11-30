package com.hopper.cosmetics

import com.hopper.BodyPattern
import com.hopper.CoinShape
import com.hopper.Cosmetic
import com.hopper.Hat
import com.hopper.PillarPattern
import com.hopper.Scenery
import com.hopper.Slot
import com.hopper.EyeStyle
import com.hopper.WingShape
import com.hopper.BeakShape

/**
 * Every cosmetic, one list per slot (CatalogBodies.kt, CatalogHats.kt, ...). In each list the first item is
 * free and is the default. Ids are saved in players' profiles: never change or reuse one.
 */
object Catalog {
    val all: List<Cosmetic> = BODIES + EYES + BEAKS + WINGS + HATS + BACKGROUNDS + COINS + OBSTACLES
}

/** Catalog entry helper: colours as 0xAARRGGBB longs. */
internal fun c(
    id: String, slot: Slot, name: String, price: Int, color: Long, accent: Long, extra: Long = 0,
    hat: Hat = Hat.NONE, pattern: BodyPattern = BodyPattern.PLAIN, scenery: Scenery = Scenery.MOON,
    coinShape: CoinShape = CoinShape.ROUND, pillar: PillarPattern = PillarPattern.PLAIN,
    eye: EyeStyle = EyeStyle.CLASSIC, wing: WingShape = WingShape.CLASSIC, beak: BeakShape = BeakShape.CLASSIC,
) = Cosmetic(id, slot, name, price, color.toInt(), accent.toInt(), extra.toInt(), hat, pattern, scenery, coinShape, pillar, eye, wing, beak)
