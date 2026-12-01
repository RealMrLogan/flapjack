package io.github.realmrlogan.flapjack.cosmetics

import io.github.realmrlogan.flapjack.CoinShape
import io.github.realmrlogan.flapjack.Slot

internal val COINS = listOf(
    c("coin_gold", Slot.COIN, "Gold", 0, 0xFFFFD166, 0xFFF4B740),
    c("coin_silver", Slot.COIN, "Silver", 10, 0xFFDDE3EA, 0xFFA9B4C2),
    c("coin_cookie", Slot.COIN, "Cookie", 15, 0xFFE8B47A, 0xFFB9783F, 0xFF4A2A17, coinShape = CoinShape.COOKIE),
    c("coin_heart", Slot.COIN, "Heart", 20, 0xFFFF7AA8, 0xFFD13C70, coinShape = CoinShape.HEART),
    c("coin_ruby", Slot.COIN, "Ruby", 30, 0xFFF0566A, 0xFFB8293B),
    c("coin_star", Slot.COIN, "Star", 35, 0xFFFFE14D, 0xFFF0A92A, coinShape = CoinShape.STAR),
    c("coin_button", Slot.COIN, "Button", 40, 0xFF6EC6FF, 0xFF2F86C9, 0xFF1B3B66, coinShape = CoinShape.BUTTON),
    c("coin_emerald", Slot.COIN, "Emerald", 45, 0xFF4ADE8A, 0xFF23A05A),
    c("coin_moon", Slot.COIN, "Moon", 50, 0xFFFFF1B8, 0xFFE8B84A, coinShape = CoinShape.MOON),
    c("coin_donut", Slot.COIN, "Donut", 60, 0xFFFF8FC7, 0xFFD99A5B, 0xFFFFFFFF, coinShape = CoinShape.DONUT),
    c("coin_flower", Slot.COIN, "Flower", 70, 0xFFFFB8DE, 0xFFE0559B, 0xFFFFD166, coinShape = CoinShape.FLOWER),
    c("coin_honey", Slot.COIN, "Honey", 85, 0xFFFFC233, 0xFFD98E04, coinShape = CoinShape.HEXAGON),
    c("coin_gift", Slot.COIN, "Gift", 100, 0xFF9D8CFF, 0xFF5B47D6, 0xFFFFD166, coinShape = CoinShape.GIFT),
    c("coin_gem", Slot.COIN, "Gem", 120, 0xFF5AD8FF, 0xFF2A8FD6, coinShape = CoinShape.GEM),
    c("coin_sun", Slot.COIN, "Sunshine", 150, 0xFFFFD84D, 0xFFFF8A3D, coinShape = CoinShape.SUN),
)
