package io.github.realmrlogan.flapjack.cosmetics

import io.github.realmrlogan.flapjack.BodyPattern
import io.github.realmrlogan.flapjack.Slot

// Ids stay "char_" so purchases saved before the slot was renamed to Body still count.
// Body: color = fill, accent = eye/pupil, extra = pattern colour.
internal val BODIES = listOf(
    c("char_sunny", Slot.BODY, "Sunny", 0, 0xFFFFD166, 0xFF1B1636),
    c("char_mint", Slot.BODY, "Mint", 10, 0xFF7BE0B0, 0xFF14352A),
    c("char_rosy", Slot.BODY, "Rosy", 15, 0xFFFFE3B3, 0xFF3A2410, 0xFFFF6F91, pattern = BodyPattern.CHEEKS),
    c("char_berry", Slot.BODY, "Berry", 25, 0xFFE0607E, 0xFF3A0F1C),
    c("char_dotty", Slot.BODY, "Dotty", 30, 0xFFFF5A5A, 0xFF1B1636, 0xFF2A1A3A, pattern = BodyPattern.SPOTS),
    c("char_tiger", Slot.BODY, "Tiger", 40, 0xFFFFB347, 0xFF1B1636, 0xFF3A2410, pattern = BodyPattern.STRIPES),
    c("char_ghost", Slot.BODY, "Ghost", 50, 0xFFE8EAF0, 0xFF6A5ACD),
    c("char_penguin", Slot.BODY, "Penguin", 55, 0xFF5B8DEF, 0xFF1B1636, 0xFFFFFFFF, pattern = BodyPattern.BELLY),
    c("char_star", Slot.BODY, "Star", 65, 0xFF8E7CFF, 0xFF1B1636, 0xFFFFE14D, pattern = BodyPattern.STAR),
    c("char_lovey", Slot.BODY, "Lovey", 75, 0xFFFFA8CF, 0xFF3A0F1C, 0xFFE0245E, pattern = BodyPattern.HEART),
    c("char_zappy", Slot.BODY, "Zappy", 85, 0xFF4FD1E8, 0xFF1B1636, 0xFFFFE14D, pattern = BodyPattern.ZIGZAG),
    c("char_duo", Slot.BODY, "Duo", 95, 0xFF6EC6FF, 0xFF1B1636, 0xFFFFF3D6, pattern = BodyPattern.HALF),
    c("char_robo", Slot.BODY, "Robo", 110, 0xFFB8C4D6, 0xFF1E88E5, 0xFF5A6478, pattern = BodyPattern.ROBOT),
    c("char_rainbow", Slot.BODY, "Rainbow", 125, 0xFFF2F6FF, 0xFF1B1636, 0xFF5AA9FF, pattern = BodyPattern.RAINBOW),
    c("char_galaxy", Slot.BODY, "Galaxy", 150, 0xFF8455F0, 0xFF1B1636, 0xFFFFF7D6, pattern = BodyPattern.GALAXY),
)
