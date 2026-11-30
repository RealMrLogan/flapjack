package com.hopper.run

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import com.hopper.ButtonStyle
import com.hopper.HopperActivity
import com.hopper.Icon
import com.hopper.leadingIcon
import com.hopper.dp
import com.hopper.pill
import com.hopper.cosmetics.PrefsProfileStore
import com.hopper.cosmetics.Shop
import com.hopper.cosmetics.Slot

/** Composition root for a run: the only place that knows both the game and the cosmetics. */
class GameActivity : HopperActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val shop = Shop(PrefsProfileStore(this))
        // Hidden mid-run so a stray tap can't quit the game.
        val menu = Button(this).apply { text = "Menu"; pill(ButtonStyle.SECONDARY); leadingIcon(Icon.MENU); setOnClickListener { finish() } }
        val game = GameView(this, shop.skin(),
            onRunOver = { shop.addCoins(it) },
            onIdleChanged = { idle -> menu.visibility = if (idle) View.VISIBLE else View.INVISIBLE })
        setContentView(FrameLayout(this).apply {
            addView(game)
            // Fixed height so GameView knows where it ends and keeps the score below it on narrow screens.
            addView(menu, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, dp(MENU_H_DP),
                Gravity.TOP or Gravity.END).apply { setMargins(0, dp(MENU_TOP_DP), dp(32), 0) })
        })
    }
}

private fun Shop.skin(): Skin {
    val character = equipped(Slot.BODY)
    val hat = equipped(Slot.HAT)
    val background = equipped(Slot.BACKGROUND)
    val coin = equipped(Slot.COIN)
    val obstacle = equipped(Slot.OBSTACLE)
    return Skin(
        body = character.color, eye = character.accent,
        hat = hat.hat, hatColor = hat.color, hatAccent = hat.accent,
        sky = background.color, ground = background.accent,
        coin = coin.color, coinRim = coin.accent,
        pipe = obstacle.color, pipeCap = obstacle.accent,
    )
}
