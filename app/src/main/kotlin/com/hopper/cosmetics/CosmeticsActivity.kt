package com.hopper.cosmetics

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.hopper.ButtonStyle
import com.hopper.Fonts
import com.hopper.HopperActivity
import com.hopper.Palette
import com.hopper.dp
import com.hopper.drawCoin
import com.hopper.drawHopper
import com.hopper.drawPillarDown
import com.hopper.drawPillarUp
import com.hopper.mix
import com.hopper.pill

/** Store and wardrobe: one tab per slot, a card per item. Buy what you don't own, equip what you do. */
class CosmeticsActivity : HopperActivity() {
    private lateinit var shop: Shop
    private lateinit var wallet: CoinBalance
    private lateinit var tabs: LinearLayout
    private lateinit var grid: LinearLayout
    private var slot = Slot.BODY

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        shop = Shop(PrefsProfileStore(this))
        b?.getString(KEY_SLOT)?.let { saved -> Slot.entries.firstOrNull { it.name == saved }?.let { slot = it } }
        wallet = CoinBalance(this)
        tabs = LinearLayout(this)
        grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val wide = resources.configuration.screenWidthDp >= 900
        val side = dp(if (wide) 48 else 20)

        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(Button(context).apply { text = "Back"; pill(ButtonStyle.SECONDARY, 22f); setOnClickListener { finish() } },
                LinearLayout.LayoutParams(-2, dp(56)))
            addView(TextView(context).apply {
                text = "Cosmetics"; typeface = Fonts.displayBold; textSize = 48f; setTextColor(Palette.WHITE)
                maxLines = 1; setPadding(dp(24), 0, dp(24), 0)
                setAutoSizeTextTypeUniformWithConfiguration(24, 48, 2, TypedValue.COMPLEX_UNIT_SP)
            }, LinearLayout.LayoutParams(0, dp(60), 1f))
            addView(wallet)
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Palette.SCREEN)
            setPadding(side, dp(28), side, 0)
            addView(header)
            addView(HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false; addView(tabs) },
                LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(28) })
            addView(ScrollView(context).apply { addView(grid); clipToPadding = false; setPadding(0, 0, 0, dp(40)) },
                LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(28) })
        })
        render()
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putString(KEY_SLOT, slot.name)
    }

    private fun render() {
        wallet.show(shop.coins)
        tabs.removeAllViews()
        for (s in Slot.entries) tabs.addView(Button(this).apply {
            text = s.title
            pill(if (s == slot) ButtonStyle.TAB_ON else ButtonStyle.TAB_OFF, 22f)
            setPadding(dp(28), 0, dp(28), 0)
            isSelected = s == slot // TalkBack says "selected"
            setOnClickListener { slot = s; render() }
        }, LinearLayout.LayoutParams(-2, dp(52)).apply { marginEnd = dp(12) })

        grid.removeAllViews()
        val items = Catalog.all.filter { it.slot == slot }
        // Wide screens: every item in one row, so kids never have to discover scrolling.
        val cols = if (resources.configuration.screenWidthDp >= 900) items.size.coerceIn(1, 5) else 2
        var row: LinearLayout? = null
        items.forEachIndexed { i, c ->
            if (i % cols == 0) row = LinearLayout(this).also {
                grid.addView(it, LinearLayout.LayoutParams(-1, -2).apply { if (i > 0) topMargin = dp(24) })
            }
            row!!.addView(card(c), LinearLayout.LayoutParams(0, -2, 1f).apply { if (i % cols > 0) marginStart = dp(24) })
        }
        // Pad a short last row so its cards keep the column width.
        val last = row
        if (last != null) while (last.childCount < cols) last.addView(View(this), LinearLayout.LayoutParams(0, 0, 1f).apply { marginStart = dp(24) })
    }

    private fun card(c: Cosmetic): View {
        val equipped = shop.isEquipped(c)
        fun rounded(fill: Int, stroke: Int) = GradientDrawable().apply {
            cornerRadius = dp(28).toFloat(); setColor(fill); if (stroke != 0) setStroke(dp(2), stroke)
        }
        val preview = FrameLayout(this).apply {
            addView(SpriteView(context) { cv, p -> drawPreview(cv, p, c, this) })
            if (equipped) addView(TextView(context).apply {
                text = "✓ Wearing"; typeface = Fonts.bodyHeavy; textSize = 15f; setTextColor(Palette.INK)
                background = rounded(Palette.MINT, 0); setPadding(dp(12), dp(6), dp(12), dp(6))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO // the Equipped button says it
            }, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END).apply { topMargin = dp(14); marginEnd = dp(14) })
        }
        val action = Button(this).apply {
            when {
                equipped -> { text = "Equipped"; pill(ButtonStyle.EQUIPPED); isEnabled = false }
                shop.owns(c) -> { text = "Equip"; pill(ButtonStyle.SECONDARY); setOnClickListener { shop.equip(c); render() } }
                shop.coins >= c.price -> { text = "Buy · ${c.price}"; pill(ButtonStyle.PRIMARY); setOnClickListener { shop.buy(c); render() } }
                else -> { text = "${c.price} coins"; pill(ButtonStyle.LOCKED); isEnabled = false }
            }
            maxLines = 1
            setPadding(dp(8), 0, dp(8), paddingBottom) // narrow cards: keep the lip, give the text room
            setAutoSizeTextTypeUniformWithConfiguration(12, 22, 1, TypedValue.COMPLEX_UNIT_SP)
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Palette.PANEL, 0)
            foreground = rounded(0, if (equipped) Palette.MINT else Palette.LINE)
            clipToOutline = true
            addView(preview, LinearLayout.LayoutParams(-1, dp(300)))
            addView(TextView(context).apply {
                text = c.name; typeface = Fonts.display; textSize = 28f; setTextColor(Palette.WHITE); includeFontPadding = false
            }, LinearLayout.LayoutParams(-2, -2).apply { setMargins(dp(20), dp(18), dp(20), 0) })
            addView(action, LinearLayout.LayoutParams(-1, dp(56)).apply { setMargins(dp(20), dp(14), dp(20), dp(20)) })
        }
    }

    private fun drawPreview(cv: Canvas, p: Paint, c: Cosmetic, v: SpriteView) {
        val w = v.width.toFloat()
        val h = v.height.toFloat()
        val cx = w / 2
        val cy = h / 2
        val u = dp(1).toFloat()
        val sky = if (c.slot == Slot.BACKGROUND) c.color else Palette.SKY
        cv.drawColor(sky)
        p.color = mix(sky, Palette.WHITE, 0.06f)
        v.rect.set(-60 * u, h - 80 * u, 320 * u, h + 180 * u)
        cv.drawRoundRect(v.rect, 130 * u, 130 * u, p)
        when (c.slot) {
            Slot.BODY -> drawHopper(cv, cx, cy, 56 * u, 0f, c.color, c.accent, false, p)
            Slot.HAT -> {
                // The hat on the player's current body, lowered so the hat fits in the preview.
                val body = shop.equipped(Slot.BODY)
                drawHopper(cv, cx, cy + 30 * u, 50 * u, 0f, body.color, body.accent, false, p, c.hat, c.color, c.accent)
            }
            Slot.BACKGROUND -> {
                p.color = c.accent
                cv.drawRect(0f, h - 56 * u, w, h, p)
                p.color = Palette.LINE
                cv.drawRect(0f, h - 56 * u, w, h - 52 * u, p)
            }
            Slot.COIN -> drawCoin(cv, cx, cy, 60 * u, c.color, c.accent, p)
            Slot.OBSTACLE -> {
                val pw = 80 * u
                drawPillarDown(cv, cx - pw / 2, pw, 0f, cy - 60 * u, 18 * u, c.color, c.accent, p)
                drawPillarUp(cv, cx - pw / 2, pw, cy + 60 * u, h, 18 * u, c.color, c.accent, p)
            }
        }
    }

    private companion object { const val KEY_SLOT = "slot" }
}
