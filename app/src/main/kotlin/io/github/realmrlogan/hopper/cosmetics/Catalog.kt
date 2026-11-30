package io.github.realmrlogan.hopper.cosmetics

import io.github.realmrlogan.hopper.BodyPattern
import io.github.realmrlogan.hopper.CoinShape
import io.github.realmrlogan.hopper.Cosmetic
import io.github.realmrlogan.hopper.Hat
import io.github.realmrlogan.hopper.PillarPattern
import io.github.realmrlogan.hopper.Scenery
import io.github.realmrlogan.hopper.Slot
import io.github.realmrlogan.hopper.EyeStyle
import io.github.realmrlogan.hopper.WingShape
import io.github.realmrlogan.hopper.BeakShape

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
