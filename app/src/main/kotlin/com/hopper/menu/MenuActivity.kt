package com.hopper.menu

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.hopper.ButtonStyle
import com.hopper.Fonts
import com.hopper.HopperActivity
import com.hopper.Palette
import com.hopper.cosmetics.CoinBalance
import com.hopper.cosmetics.CosmeticsActivity
import com.hopper.cosmetics.PrefsProfileStore
import com.hopper.cosmetics.Shop
import com.hopper.cosmetics.Slot
import com.hopper.cosmetics.SpriteView
import com.hopper.dp
import com.hopper.Hat
import com.hopper.drawHopper
import com.hopper.pill
import com.hopper.run.GameActivity

class MenuActivity : HopperActivity() {
    private lateinit var backdrop: MenuBackdrop
    private lateinit var hopper: SpriteView
    private lateinit var coins: CoinBalance
    private var body = Palette.SUN
    private var eye = Palette.INK
    private var hat = Hat.NONE
    private var hatColor = 0
    private var hatAccent = 0

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        backdrop = MenuBackdrop(this)
        coins = CoinBalance(this)
        hopper = SpriteView(this) { c, p -> drawHopper(c, width / 2f, height - dp(60).toFloat(), dp(52).toFloat(), -12f, body, eye, false, p, hat, hatColor, hatAccent) }

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            // Tall enough for the highest hat, so the layout doesn't jump when a hat is equipped.
            addView(hopper, LinearLayout.LayoutParams(dp(136), dp(176)).apply { bottomMargin = dp(4) })
            addView(TextView(context).apply {
                text = "Hopper"; typeface = Fonts.displayBold; textSize = 128f; setTextColor(Palette.WHITE)
                letterSpacing = -0.016f; includeFontPadding = false
            }, LinearLayout.LayoutParams(-2, -2))
            addView(TextView(context).apply {
                text = "Tap. Fly. Collect."; typeface = Fonts.body; textSize = 22f; setTextColor(Palette.MUTED)
            }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(12); bottomMargin = dp(40) })
            addView(button("Play", ButtonStyle.PRIMARY, 34f, 84, 0) { startActivity(Intent(context, GameActivity::class.java)) })
            addView(button("Cosmetics", ButtonStyle.SECONDARY, 26f, 68, 16) { startActivity(Intent(context, CosmeticsActivity::class.java)) })
            addView(button("Exit", ButtonStyle.GHOST, 22f, 60, 16) { finishAndRemoveTask() }) // back to the parent launcher
        }
        setContentView(FrameLayout(this).apply {
            addView(backdrop)
            addView(column, FrameLayout.LayoutParams(-1, -1).apply { bottomMargin = dp(96) })
            addView(coins, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END).apply { topMargin = dp(28); marginEnd = dp(32) })
        })
    }

    override fun onResume() {
        super.onResume()
        // Re-read: a run or a purchase may have changed the profile.
        val shop = Shop(PrefsProfileStore(this))
        coins.show(shop.coins)
        val bg = shop.equipped(Slot.BACKGROUND)
        val obs = shop.equipped(Slot.OBSTACLE)
        backdrop.setColors(bg.color, bg.accent, obs.color, obs.accent)
        shop.equipped(Slot.BODY).let { body = it.color; eye = it.accent }
        shop.equipped(Slot.HAT).let { hat = it.hat; hatColor = it.color; hatAccent = it.accent }
        hopper.invalidate()
    }

    private fun button(label: String, style: ButtonStyle, sp: Float, h: Int, top: Int, onClick: () -> Unit) = Button(this).apply {
        text = label
        pill(style, sp)
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(dp(360), dp(h)).apply { topMargin = dp(top) }
    }
}
