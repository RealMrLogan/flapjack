package com.hopper.cosmetics

enum class Slot(val title: String) {
    CHARACTER("Character"), BACKGROUND("Background"), COIN("Coins"), OBSTACLE("Obstacles")
}

/**
 * A colour pair; what each colour means depends on the slot:
 * character body/eye, background sky/ground, coin fill/shine, obstacle body/cap.
 */
class Cosmetic(val id: String, val slot: Slot, val name: String, val price: Int, val color: Int, val accent: Int)

private fun c(id: String, slot: Slot, name: String, price: Int, color: Long, accent: Long) =
    Cosmetic(id, slot, name, price, color.toInt(), accent.toInt())

/** The first item of each slot is free and is the default. */
object Catalog {
    val all = listOf(
        c("char_sunny", Slot.CHARACTER, "Sunny", 0, 0xFFF2D45C, 0xFF1E2A44),
        c("char_mint", Slot.CHARACTER, "Mint", 10, 0xFF7BE0B0, 0xFF14352A),
        c("char_berry", Slot.CHARACTER, "Berry", 25, 0xFFE0607E, 0xFF3A0F1C),
        c("char_ghost", Slot.CHARACTER, "Ghost", 50, 0xFFE8EAF0, 0xFF6A5ACD),

        c("bg_night", Slot.BACKGROUND, "Night", 0, 0xFF1E2A44, 0xFF3C3550),
        c("bg_dawn", Slot.BACKGROUND, "Dawn", 15, 0xFF5B4B8A, 0xFF2E2448),
        c("bg_ocean", Slot.BACKGROUND, "Ocean", 30, 0xFF0F4C5C, 0xFF0A2E36),
        c("bg_desert", Slot.BACKGROUND, "Desert", 60, 0xFFC9884A, 0xFF8B4A24),

        c("coin_gold", Slot.COIN, "Gold", 0, 0xFFFFC83D, 0xFFFFF1B8),
        c("coin_silver", Slot.COIN, "Silver", 10, 0xFFC9D1D9, 0xFFFFFFFF),
        c("coin_ruby", Slot.COIN, "Ruby", 30, 0xFFE23B4E, 0xFFFFB3BC),
        c("coin_emerald", Slot.COIN, "Emerald", 45, 0xFF2ECC71, 0xFFB9F6CA),

        c("obs_clay", Slot.OBSTACLE, "Clay", 0, 0xFFE0855A, 0xFFB8643F),
        c("obs_moss", Slot.OBSTACLE, "Moss", 15, 0xFF5A9E5A, 0xFF3E7A3E),
        c("obs_steel", Slot.OBSTACLE, "Steel", 30, 0xFF8A96A8, 0xFF5E6878),
        c("obs_candy", Slot.OBSTACLE, "Candy", 50, 0xFFF28AB2, 0xFFFFFFFF),
    )
}
