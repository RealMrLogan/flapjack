package com.hopper.run

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import com.hopper.ImmersiveActivity
import com.hopper.dp
import com.hopper.cosmetics.PrefsProfileStore
import com.hopper.cosmetics.Shop
import com.hopper.cosmetics.Slot

/** Composition root for a run: the only place that knows both the game and the cosmetics. */
class GameActivity : ImmersiveActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val shop = Shop(PrefsProfileStore(this))
        // Hidden mid-run so a stray tap can't quit the game.
        val menu = Button(this).apply { text = "Menu"; textSize = 20f; setOnClickListener { finish() } }
        val game = GameView(this, shop.skin(),
            onRunOver = { shop.addCoins(it) },
            onIdleChanged = { idle -> menu.visibility = if (idle) View.VISIBLE else View.INVISIBLE })
        setContentView(FrameLayout(this).apply {
            addView(game)
            addView(menu, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.END).apply { setMargins(dp(16), dp(16), dp(16), dp(16)) })
        })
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
