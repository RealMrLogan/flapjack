package io.github.realmrlogan.flapjack.cosmetics

import io.github.realmrlogan.flapjack.Hat
import io.github.realmrlogan.flapjack.Slot

internal val HATS = listOf(
    c("hat_none", Slot.HAT, "No hat", 0, 0, 0),
    c("hat_bow", Slot.HAT, "Bow", 10, 0xFFFF6FB5, 0xFFFFD166, hat = Hat.BOW),
    c("hat_party", Slot.HAT, "Party", 15, 0xFFFF8A5B, 0xFFFFD166, hat = Hat.PARTY),
    c("hat_cap", Slot.HAT, "Cap", 20, 0xFF4FA3F7, 0xFF2E6FBF, hat = Hat.CAP),
    c("hat_halo", Slot.HAT, "Halo", 25, 0xFFFFE066, 0x66FFF3B0, 0xFFFFFFFF, hat = Hat.HALO),
    c("hat_beanie", Slot.HAT, "Beanie", 30, 0xFF2FBF9F, 0xFFFFD166, 0xFFFFFFFF, hat = Hat.BEANIE),
    c("hat_cat", Slot.HAT, "Cat ears", 35, 0xFFB48CFF, 0xFFFFA8D2, hat = Hat.CAT_EARS),
    c("hat_crown", Slot.HAT, "Crown", 40, 0xFFFFD166, 0xFFF0566A, hat = Hat.CROWN),
    c("hat_boppers", Slot.HAT, "Boppers", 45, 0xFF8EE04A, 0xFFFF6FB5, 0xFFFFFFFF, hat = Hat.BOPPERS),
    c("hat_bunny", Slot.HAT, "Bunny ears", 50, 0xFFF2EEFF, 0xFFFF9EC7, hat = Hat.BUNNY_EARS),
    c("hat_top", Slot.HAT, "Top hat", 60, 0xFF15121F, 0xFFFF8A5B, hat = Hat.TOP),
    c("hat_chef", Slot.HAT, "Chef", 70, 0xFFFFFFFF, 0xFFF0566A, hat = Hat.CHEF),
    c("hat_cowboy", Slot.HAT, "Cowboy", 85, 0xFFC27C3E, 0xFFFFD166, hat = Hat.COWBOY),
    c("hat_viking", Slot.HAT, "Viking", 110, 0xFFB4BED2, 0xFFFFD166, 0xFFF6E7C1, hat = Hat.VIKING),
    c("hat_wizard", Slot.HAT, "Wizard", 150, 0xFF8A6CFF, 0xFFFFD166, hat = Hat.WIZARD),
)
