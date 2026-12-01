package io.github.realmrlogan.hopper.run

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import io.github.realmrlogan.hopper.ButtonStyle
import io.github.realmrlogan.hopper.HopperActivity
import io.github.realmrlogan.hopper.Icon
import io.github.realmrlogan.hopper.leadingIcon
import io.github.realmrlogan.hopper.dp
import io.github.realmrlogan.hopper.pill
import io.github.realmrlogan.hopper.cosmetics.PrefsProfileStore
import io.github.realmrlogan.hopper.cosmetics.Shop
import io.github.realmrlogan.hopper.Slot
import io.github.realmrlogan.hopper.Outfit

/** Composition root for a run: the only place that knows both the game and the cosmetics. */
class GameActivity : HopperActivity() {
    private lateinit var game: GameView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val shop = Shop(PrefsProfileStore(this))
        // Hidden mid-run so a stray tap can't quit the game.
        val menu = Button(this).apply { text = "Menu"; pill(ButtonStyle.SECONDARY); leadingIcon(Icon.MENU); setOnClickListener { finish() } }
        game = GameView(this, shop.skin(),
            onCoinsEarned = { shop.addCoins(it) },
            onIdleChanged = { idle -> menu.visibility = if (idle) View.VISIBLE else View.INVISIBLE })
        setContentView(FrameLayout(this).apply {
            addView(game)
            // Fixed height so GameView knows where it ends and keeps the score below it on narrow screens.
            addView(menu, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, dp(MENU_H_DP),
                Gravity.TOP or Gravity.END).apply { setMargins(0, dp(MENU_TOP_DP), dp(32), 0) })
        })
    }

    override fun onPause() {
        game.pause() // Back, Home or recents mid-run: bank the coins so far
        super.onPause()
    }
}

private fun Shop.skin() = Skin(
    outfit = Outfit(::equipped), background = equipped(Slot.BACKGROUND),
    coin = equipped(Slot.COIN), obstacle = equipped(Slot.OBSTACLE),
)
