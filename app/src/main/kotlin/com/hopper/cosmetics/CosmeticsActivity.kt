package com.hopper.cosmetics

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.hopper.ImmersiveActivity
import com.hopper.dp

/** Store and wardrobe in one list: buy what you don't own, equip what you do. */
class CosmeticsActivity : ImmersiveActivity() {
    private lateinit var shop: Shop
    private lateinit var wallet: TextView
    private lateinit var list: LinearLayout

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        shop = Shop(PrefsProfileStore(this))
        wallet = TextView(this).apply { textSize = 22f; setTypeface(typeface, Typeface.BOLD) }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(Button(context).apply { text = "Back"; textSize = 20f; setOnClickListener { finish() } })
            addView(TextView(context).apply {
                text = "Cosmetics"; textSize = 32f; setTypeface(typeface, Typeface.BOLD); setPadding(dp(24), 0, 0, 0)
            },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(wallet)
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(32), dp(24), dp(32), 0)
            addView(header)
            addView(ScrollView(context).apply { addView(list) }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        })
        render()
    }

    private fun render() {
        wallet.text = "Coins: ${shop.coins}"
        list.removeAllViews()
        for (slot in Slot.entries) {
            list.addView(TextView(this).apply {
                text = slot.title; textSize = 22f
                setTypeface(typeface, Typeface.BOLD)
                setPadding(0, dp(20), 0, dp(8))
            })
            for (c in Catalog.all) if (c.slot == slot) list.addView(row(c))
        }
    }

    private fun row(c: Cosmetic) = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(4), 0, dp(4))
        addView(swatch(c.color), LinearLayout.LayoutParams(dp(40), dp(40)))
        addView(swatch(c.accent), LinearLayout.LayoutParams(dp(16), dp(40)))
        addView(TextView(context).apply { text = c.name; textSize = 18f; setPadding(dp(16), 0, 0, 0) },
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        addView(Button(context).apply {
            minWidth = dp(160)
            when {
                shop.isEquipped(c) -> { text = "Equipped"; isEnabled = false }
                shop.owns(c) -> { text = "Equip"; setOnClickListener { shop.equip(c); render() } }
                else -> {
                    text = "Buy · ${c.price} coins"
                    isEnabled = shop.coins >= c.price
                    setOnClickListener { shop.buy(c); render() }
                }
            }
        })
    }

    private fun swatch(color: Int) = View(this).apply {
        setBackgroundColor(color)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO // the row's name says what it is
    }
}
