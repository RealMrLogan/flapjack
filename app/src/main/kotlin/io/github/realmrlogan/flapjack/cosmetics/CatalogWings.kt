package io.github.realmrlogan.flapjack.cosmetics

import io.github.realmrlogan.flapjack.Slot
import io.github.realmrlogan.flapjack.WingShape

internal val WINGS = listOf(
    c("wing_classic", Slot.WING, "Classic", 0, 0, 0),
    c("wing_feathers", Slot.WING, "Feathers", 10, 0xFFFF8A5B, 0xFFFFD166, 0xFF6FD6A8, wing = WingShape.FEATHERS),
    c("wing_leaf", Slot.WING, "Leaf", 15, 0xFF5CC45C, 0xFF2E8B45, wing = WingShape.LEAF),
    c("wing_paper", Slot.WING, "Paper plane", 20, 0xFFFFFFFF, 0xFFB8C4E0, wing = WingShape.PAPER),
    c("wing_butterfly", Slot.WING, "Butterfly", 30, 0xFFFF6FB5, 0xFFFFE066, 0xFF5A3D8A, wing = WingShape.BUTTERFLY),
    c("wing_angel", Slot.WING, "Angel", 40, 0xFFFFFFFF, 0xFFB8D8F0, wing = WingShape.ANGEL),
    c("wing_bat", Slot.WING, "Bat", 50, 0xFF7A5CC8, 0xFFFFA8D2, wing = WingShape.BAT),
    c("wing_rainbow", Slot.WING, "Rainbow", 60, 0xFFFF5A5A, 0xFF9B7BFF, wing = WingShape.RAINBOW),
    c("wing_propeller", Slot.WING, "Propeller", 70, 0xFF4FA3F7, 0xFFFFD166, 0xFF8A93A8, wing = WingShape.PROPELLER),
    c("wing_cape", Slot.WING, "Cape", 80, 0xFFF0566A, 0xFFB83248, 0xFFFFD166, wing = WingShape.CAPE),
    c("wing_flame", Slot.WING, "Flame", 90, 0xFFFF7A3D, 0xFFFFD166, 0xFFFFF6D8, wing = WingShape.FLAME),
    c("wing_ice", Slot.WING, "Ice", 100, 0xFFA8E6FF, 0xFFFFFFFF, wing = WingShape.ICE),
    c("wing_dragon", Slot.WING, "Dragon", 115, 0xFF2F9E5A, 0xFF8EE04A, 0xFFFFD166, wing = WingShape.DRAGON),
    c("wing_robot", Slot.WING, "Robot", 130, 0xFFB4BED2, 0xFF8A93A8, 0xFFFFD166, wing = WingShape.ROBOT),
    c("wing_rocket", Slot.WING, "Rocket", 150, 0xFFE8ECF5, 0xFF5A6378, 0xFFF0566A, wing = WingShape.ROCKET),
)
