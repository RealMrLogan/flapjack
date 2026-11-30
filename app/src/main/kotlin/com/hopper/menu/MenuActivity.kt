package com.hopper.menu

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.hopper.ImmersiveActivity
import com.hopper.cosmetics.CosmeticsActivity
import com.hopper.cosmetics.PrefsProfileStore
import com.hopper.cosmetics.Shop
import com.hopper.cosmetics.Slot
import com.hopper.dp
import com.hopper.run.GameActivity

class MenuActivity : ImmersiveActivity() {
    private lateinit var root: LinearLayout
    private lateinit var coins: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        coins = TextView(this).apply { textSize = 22f; gravity = Gravity.CENTER; setPadding(0, 0, 0, dp(32)) }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(TextView(context).apply { text = "Hopper"; textSize = 56f; gravity = Gravity.CENTER; setTextColor(Color.WHITE); setTypeface(typeface, Typeface.BOLD) })
            addView(coins)
            addView(button("Play") { startActivity(Intent(context, GameActivity::class.java)) })
            addView(button("Cosmetics") { startActivity(Intent(context, CosmeticsActivity::class.java)) })
            addView(button("Exit") { finishAndRemoveTask() }) // back to the parent launcher
        }
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        // Re-read: a run or a purchase may have changed the profile.
        val shop = Shop(PrefsProfileStore(this))
        coins.text = "Coins: ${shop.coins}"
        root.setBackgroundColor(shop.equipped(Slot.BACKGROUND).color)
    }

    private fun button(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        textSize = 22f
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(dp(280), LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) }
    }
}
