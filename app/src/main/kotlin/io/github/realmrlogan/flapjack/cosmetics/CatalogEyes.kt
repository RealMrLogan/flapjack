package io.github.realmrlogan.flapjack.cosmetics

import io.github.realmrlogan.flapjack.EyeStyle
import io.github.realmrlogan.flapjack.Slot

internal val EYES = listOf(
    c("eye_classic", Slot.EYE, "Classic", 0, 0, 0),
    c("eye_happy", Slot.EYE, "Happy", 10, 0xFF1B1636, 0xFFFF8FB1, eye = EyeStyle.HAPPY),
    c("eye_sleepy", Slot.EYE, "Sleepy", 15, 0xFF1B1636, 0xFF1B1636, eye = EyeStyle.SLEEPY),
    c("eye_lashes", Slot.EYE, "Lashes", 20, 0xFF6A3FD0, 0xFF1B1636, eye = EyeStyle.LASHES),
    c("eye_googly", Slot.EYE, "Googly", 25, 0xFF1B1636, 0xFF1B1636, eye = EyeStyle.GOOGLY),
    c("eye_star", Slot.EYE, "Star", 30, 0xFFF59E0B, 0, eye = EyeStyle.STAR),
    c("eye_heart", Slot.EYE, "Heart", 35, 0xFFF0466A, 0, eye = EyeStyle.HEART),
    c("eye_wow", Slot.EYE, "Wow", 40, 0xFF1B1636, 0, eye = EyeStyle.WOW),
    c("eye_cat", Slot.EYE, "Cat", 45, 0xFF9BE15D, 0xFF1B1636, eye = EyeStyle.CAT),
    c("eye_sparkle", Slot.EYE, "Sparkle", 55, 0xFF7B5CFF, 0xFF2A1A6E, 0xFFFFFFFF, eye = EyeStyle.SPARKLE),
    c("eye_pirate", Slot.EYE, "Pirate", 65, 0xFF1B1636, 0xFFFFD166, eye = EyeStyle.PATCH),
    c("eye_monocle", Slot.EYE, "Monocle", 75, 0xFFFFD166, 0xFF1B1636, eye = EyeStyle.MONOCLE),
    c("eye_goggles", Slot.EYE, "Goggles", 90, 0xFF8FE3FF, 0xFFFF8A5B, 0xFF1B1636, eye = EyeStyle.GOGGLES),
    c("eye_shades", Slot.EYE, "Shades", 110, 0xFF15121F, 0xFFFF6FB5, 0xFFFFFFFF, eye = EyeStyle.SHADES),
    c("eye_robot", Slot.EYE, "Robot", 130, 0xFF2B2F3A, 0xFFB4BED2, 0xFF5CF2FF, eye = EyeStyle.ROBOT),
)
