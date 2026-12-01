package io.github.realmrlogan.flapjack.cosmetics

import io.github.realmrlogan.flapjack.BeakShape
import io.github.realmrlogan.flapjack.Slot

internal val BEAKS = listOf(
    c("beak_classic", Slot.BEAK, "Classic", 0, 0, 0),
    c("beak_pointy", Slot.BEAK, "Pointy", 10, 0xFFFFD166, 0xFFF4B740, beak = BeakShape.POINTY),
    c("beak_button", Slot.BEAK, "Button", 15, 0xFFFF7EB6, 0xFFFFFFFF, beak = BeakShape.BUTTON),
    c("beak_open", Slot.BEAK, "Open", 20, 0xFFFF9F43, 0xFF7A1F3D, 0xFFFF6B8B, beak = BeakShape.OPEN),
    c("beak_duck", Slot.BEAK, "Duck", 30, 0xFFFFA62B, 0xFFC9623A, beak = BeakShape.DUCK),
    c("beak_toucan", Slot.BEAK, "Toucan", 40, 0xFFFFB627, 0xFFFF5E3A, 0xFF1B1636, beak = BeakShape.TOUCAN),
    c("beak_parrot", Slot.BEAK, "Parrot", 50, 0xFFF6E7C1, 0xFF8C8AA8, beak = BeakShape.PARROT),
    c("beak_mustache", Slot.BEAK, "Mustache", 60, 0xFFFF8A5B, 0xFF6B3E26, beak = BeakShape.MUSTACHE),
    c("beak_nose", Slot.BEAK, "Funny Nose", 70, 0xFFFF3B3B, 0xFFFFFFFF, beak = BeakShape.NOSE),
    c("beak_lollipop", Slot.BEAK, "Lollipop", 80, 0xFFFF5EAA, 0xFFFFFFFF, 0xFFFF8A5B, beak = BeakShape.LOLLIPOP),
    c("beak_flower", Slot.BEAK, "Flower", 90, 0xFFFFFFFF, 0xFFFFD166, 0xFFFF8A5B, beak = BeakShape.FLOWER),
    c("beak_blower", Slot.BEAK, "Party Horn", 100, 0xFF4DA6FF, 0xFFFFD166, 0xFFFF8A5B, beak = BeakShape.BLOWER),
    c("beak_bubble", Slot.BEAK, "Bubble Gum", 115, 0xFFFF9ECF, 0xFFFFE3F1, 0xFFFF8A5B, beak = BeakShape.BUBBLE),
    c("beak_rainbow", Slot.BEAK, "Rainbow", 130, 0xFFFF4D4D, 0xFFFFE14D, 0xFF4DA6FF, beak = BeakShape.RAINBOW),
    c("beak_gold", Slot.BEAK, "Golden", 150, 0xFFFFD700, 0xFFE0A800, 0xFFFFFBE6, beak = BeakShape.GOLD),
)
