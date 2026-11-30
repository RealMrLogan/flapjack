package com.hopper.cosmetics

import com.hopper.Hat

enum class Slot(val title: String) {
    BODY("Body"), HAT("Hats"), BACKGROUND("Background"), COIN("Coins"), OBSTACLE("Obstacles")
}

/**
 * A colour pair; what each colour means depends on the slot:
 * body fill/eye, hat fill/trim, background sky/ground, coin fill/rim, obstacle body/cap.
 * [hat] is the hat's shape; only HAT items have one.
 */
class Cosmetic(
    val id: String, val slot: Slot, val name: String, val price: Int, val color: Int, val accent: Int,
    val hat: Hat = Hat.NONE,
)

private fun c(id: String, slot: Slot, name: String, price: Int, color: Long, accent: Long, hat: Hat = Hat.NONE) =
    Cosmetic(id, slot, name, price, color.toInt(), accent.toInt(), hat)

/** The first item of each slot is free and is the default. */
object Catalog {
    val all = listOf(
        // Ids stay "char_" so purchases saved before the slot was renamed to Body still count.
        c("char_sunny", Slot.BODY, "Sunny", 0, 0xFFFFD166, 0xFF1B1636),
        c("char_mint", Slot.BODY, "Mint", 10, 0xFF7BE0B0, 0xFF14352A),
        c("char_berry", Slot.BODY, "Berry", 25, 0xFFE0607E, 0xFF3A0F1C),
        c("char_ghost", Slot.BODY, "Ghost", 50, 0xFFE8EAF0, 0xFF6A5ACD),

        c("hat_none", Slot.HAT, "No hat", 0, 0, 0),
        c("hat_party", Slot.HAT, "Party", 15, 0xFFFF8A5B, 0xFFFFD166, Hat.PARTY),
        c("hat_cap", Slot.HAT, "Cap", 20, 0xFF4FA3F7, 0xFF2E6FBF, Hat.CAP),
        c("hat_crown", Slot.HAT, "Crown", 40, 0xFFFFD166, 0xFFF0566A, Hat.CROWN),
        c("hat_top", Slot.HAT, "Top hat", 60, 0xFF15121F, 0xFFFF8A5B, Hat.TOP),

        c("bg_night", Slot.BACKGROUND, "Night", 0, 0xFF2B2360, 0xFF1B1636),
        c("bg_dawn", Slot.BACKGROUND, "Dawn", 15, 0xFF5B4B8A, 0xFF2E2448),
        c("bg_ocean", Slot.BACKGROUND, "Ocean", 30, 0xFF0F4C5C, 0xFF0A2E36),
        c("bg_desert", Slot.BACKGROUND, "Desert", 60, 0xFFC9884A, 0xFF8B4A24),

        c("coin_gold", Slot.COIN, "Gold", 0, 0xFFFFD166, 0xFFF4B740),
        c("coin_silver", Slot.COIN, "Silver", 10, 0xFFDDE3EA, 0xFFA9B4C2),
        c("coin_ruby", Slot.COIN, "Ruby", 30, 0xFFF0566A, 0xFFB8293B),
        c("coin_emerald", Slot.COIN, "Emerald", 45, 0xFF4ADE8A, 0xFF23A05A),

        c("obs_mint", Slot.OBSTACLE, "Mint", 0, 0xFF6FD6A8, 0xFF4FB88C),
        c("obs_clay", Slot.OBSTACLE, "Clay", 15, 0xFFE0855A, 0xFFB8643F),
        c("obs_steel", Slot.OBSTACLE, "Steel", 30, 0xFF8A96A8, 0xFF5E6878),
        c("obs_candy", Slot.OBSTACLE, "Candy", 50, 0xFFF28AB2, 0xFFFFFFFF),
    )
}
