package com.hopper.run

import android.os.Bundle
import com.hopper.ImmersiveActivity
import com.hopper.cosmetics.PrefsProfileStore
import com.hopper.cosmetics.Shop
import com.hopper.cosmetics.Slot

/** Composition root for a run: the only place that knows both the game and the cosmetics. */
class GameActivity : ImmersiveActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val shop = Shop(PrefsProfileStore(this))
        setContentView(GameView(this, shop.skin()) { shop.addCoins(it) })
    }
}

private fun Shop.skin(): Skin {
    val character = equipped(Slot.CHARACTER)
    val background = equipped(Slot.BACKGROUND)
    val coin = equipped(Slot.COIN)
    val obstacle = equipped(Slot.OBSTACLE)
    return Skin(
        body = character.color, eye = character.accent,
        sky = background.color, ground = background.accent,
        coin = coin.color, coinShine = coin.accent,
        pipe = obstacle.color, pipeCap = obstacle.accent,
    )
}
