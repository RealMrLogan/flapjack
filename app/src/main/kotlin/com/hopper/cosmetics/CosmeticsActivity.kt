package com.hopper.cosmetics

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.hopper.ButtonStyle
import com.hopper.Fonts
import com.hopper.HopperActivity
import com.hopper.Palette
import com.hopper.dp
import com.hopper.pill
import com.hopper.pillBackground

/**
 * Wardrobe: a try-on preview with one big action button, a tab per slot and a scrolling grid of item tiles.
 * Tapping a tile only selects it (the preview tries it on); the action button wears or buys it.
 */
class CosmeticsActivity : HopperActivity() {
    private lateinit var shop: Shop
    private lateinit var wallet: CoinBalance
    private lateinit var scene: PreviewScene
    private lateinit var chip: TextView
    private lateinit var name: TextView
    private lateinit var action: Button
    private lateinit var grid: LinearLayout
    private lateinit var scroll: ScrollView
    private val tabs = ArrayList<View>()
    private val icons = ArrayList<SlotIcon>()
    private var tiles = emptyList<ItemTile>()
    private var slot = Slot.BODY
    private lateinit var selected: Cosmetic
    private var cols = 3
    private var actionSp = 24f
    private var wideTabs = false

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        shop = Shop(PrefsProfileStore(this))
        b?.getString(KEY_SLOT)?.let { saved -> Slot.entries.firstOrNull { it.name == saved }?.let { slot = it } }
        selected = b?.getString(KEY_ITEM)?.let { id -> Catalog.all.firstOrNull { it.id == id && it.slot == slot } } ?: shop.equipped(slot)

        val w = resources.configuration.screenWidthDp
        val h = resources.configuration.screenHeightDp
        val landscape = w > h
        val big = minOf(w, h) >= 600 // tablet
        val side = if (!big) 16 else if (w >= 900) 48 else 32
        val gap = if (big) 24 else 14
        val panelW = if (w >= 1100) 400 else (w * 0.35f).toInt()
        val gridW = if (landscape) w - 2 * side - panelW - gap else w - 2 * side
        cols = tileColumns(gridW)
        wideTabs = gridW >= 600
        val tabH = if (big) 60 else 56
        actionSp = if (big) 32f else 24f

        wallet = CoinBalance(this)
        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(Button(context).apply { text = "Back"; pill(ButtonStyle.SECONDARY, if (big) 24f else 20f); setOnClickListener { finish() } },
                LinearLayout.LayoutParams(-2, dp(tabH)))
            addView(TextView(context).apply {
                text = "Cosmetics"; typeface = Fonts.displayBold; textSize = 44f; setTextColor(Palette.WHITE)
                maxLines = 1; setPadding(dp(24), 0, dp(24), 0); gravity = Gravity.CENTER_VERTICAL
                setAutoSizeTextTypeUniformWithConfiguration(24, 44, 2, TypedValue.COMPLEX_UNIT_SP)
                if (w < 600) visibility = View.INVISIBLE // no room next to Back and the coins
            }, LinearLayout.LayoutParams(0, dp(tabH), 1f))
            addView(wallet)
        }

        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Palette.SCREEN)
            setPadding(dp(side), dp(if (h >= 600) 28 else 12), dp(side), 0)
            addView(header)
            val body = LinearLayout(context).apply { orientation = if (landscape) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL }
            val panel = previewPanel(landscape, big)
            val right = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(tabRow(tabH), LinearLayout.LayoutParams(-1, -2))
                scroll = ScrollView(context).apply {
                    isVerticalFadingEdgeEnabled = true // hints that there is more below
                    setFadingEdgeLength(dp(48))
                    clipToPadding = false
                    setPadding(0, 0, 0, dp(24))
                    grid = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; clipChildren = false }
                    addView(grid)
                }
                addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(if (big) 16 else 10) })
            }
            if (landscape) {
                body.addView(panel, LinearLayout.LayoutParams(dp(panelW), -1).apply { bottomMargin = dp(if (big) 32 else 12) })
                body.addView(right, LinearLayout.LayoutParams(0, -1, 1f).apply { marginStart = dp(gap) })
            } else {
                body.addView(panel, LinearLayout.LayoutParams(-1, dp(if (big) 280 else 196)))
                body.addView(right, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(gap) })
            }
            addView(body, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(gap) })
        })
        styleTabs()
        fillGrid()
        refresh()
        // After rotation, bring the selected tile back into view.
        scroll.post { tiles.firstOrNull { it.item.id == selected.id }?.let { scroll.scrollTo(0, (it.parent as View).top) } }
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putString(KEY_SLOT, slot.name)
        out.putString(KEY_ITEM, selected.id)
    }

    private fun previewPanel(landscape: Boolean, big: Boolean): View {
        scene = PreviewScene(this)
        chip = TextView(this).apply {
            text = "Trying on"; typeface = Fonts.bodyHeavy; textSize = if (big) 16f else 13f; setTextColor(Palette.INK)
            background = rounded(Palette.CORAL, 0, dp(999))
            setPadding(dp(12), dp(6), dp(12), dp(6))
        }
        val m = dp(if (big) 20 else 10)
        val sceneBox = FrameLayout(this).apply {
            addView(scene, FrameLayout.LayoutParams(-1, -1))
            addView(chip, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START).apply { setMargins(m, m, 0, 0) })
        }
        val nameSp = if (big) 40 else if (landscape) 24 else 26
        name = TextView(this).apply {
            typeface = Fonts.displayBold; setTextColor(Palette.WHITE); textSize = nameSp.toFloat(); includeFontPadding = false
            maxLines = 2; ellipsize = TextUtils.TruncateAt.END
            if (!landscape) setAutoSizeTextTypeUniformWithConfiguration(16, nameSp, 1, TypedValue.COMPLEX_UNIT_SP)
        }
        action = Button(this).apply {
            maxLines = 1
            setAutoSizeTextTypeUniformWithConfiguration(14, actionSp.toInt(), 1, TypedValue.COMPLEX_UNIT_SP)
            setOnClickListener { act() }
        }
        val pad = dp(if (big) 24 else 14)
        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            addView(name, if (landscape) LinearLayout.LayoutParams(-1, -2) else LinearLayout.LayoutParams(-1, 0, 1f))
            addView(action, LinearLayout.LayoutParams(-1, dp(if (big) 80 else if (landscape) 60 else 64)).apply { topMargin = dp(if (big) 18 else 10) })
        }
        return LinearLayout(this).apply {
            background = rounded(Palette.PANEL, Palette.LINE, dp(if (big) 32 else 26))
            clipToOutline = true
            if (landscape) {
                orientation = LinearLayout.VERTICAL
                addView(sceneBox, LinearLayout.LayoutParams(-1, 0, 1f))
                addView(info, LinearLayout.LayoutParams(-1, -2))
            } else {
                addView(sceneBox, LinearLayout.LayoutParams(dp(if (big) 260 else 168), -1))
                addView(info, LinearLayout.LayoutParams(0, -1, 1f))
            }
        }
    }

    /** Label pills when there's room, else equal-width picture buttons. */
    private fun tabRow(tabH: Int): View {
        val row = LinearLayout(this)
        for (s in Slot.entries) {
            val icon = SlotIcon(s, dp(30), dot = wideTabs)
            icons += icon
            val tab = if (wideTabs) Button(this).apply {
                text = s.title
                setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null)
                compoundDrawablePadding = dp(8)
            } else ImageButton(this).apply {
                setImageDrawable(icon); scaleType = ImageView.ScaleType.CENTER; contentDescription = s.title; stateListAnimator = null
            }
            tab.setOnClickListener { pickSlot(s) }
            tabs += tab
            row.addView(tab,
                if (wideTabs) LinearLayout.LayoutParams(-2, dp(tabH)).apply { if (s.ordinal > 0) marginStart = dp(10) }
                else LinearLayout.LayoutParams(0, dp(tabH), 1f).apply { if (s.ordinal > 0) marginStart = dp(8) })
        }
        return if (wideTabs) HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(row) } else row
    }

    private fun styleTabs() {
        for (s in Slot.entries) {
            val on = s == slot
            val style = if (on) ButtonStyle.TAB_ON else ButtonStyle.TAB_OFF
            val tab = tabs[s.ordinal]
            if (tab is Button) {
                tab.pill(style, 20f)
                tab.setPadding(dp(12), 0, dp(18), 0)
            } else tab.background = pillBackground(style)
            tab.isSelected = on // TalkBack says "selected"
            icons[s.ordinal].on = on
        }
    }

    /** Rebuilds the tiles for the current slot, in rows of [cols]. */
    private fun fillGrid() {
        grid.removeAllViews()
        tiles = Catalog.all.filter { it.slot == slot }.map { c -> ItemTile(this, c).apply { setOnClickListener { pick(c) } } }
        for (rowTiles in tiles.chunked(cols)) {
            val row = LinearLayout(this).apply { clipChildren = false }
            for (t in rowTiles) row.addView(t, LinearLayout.LayoutParams(0, -2, 1f))
            repeat(cols - rowTiles.size) { row.addView(View(this), LinearLayout.LayoutParams(0, 0, 1f)) } // keep the column width
            grid.addView(row, LinearLayout.LayoutParams(-1, -2))
        }
        scroll.scrollTo(0, 0)
    }

    private fun stateOf(c: Cosmetic) = wardrobeAction(shop.isEquipped(c), shop.owns(c), shop.coins, c.price)

    /** Brings coins, preview, button and tiles in line with the shop and the selection. */
    private fun refresh() {
        wallet.show(shop.coins)
        scene.show { s -> if (s == selected.slot) selected else shop.equipped(s) }
        val state = stateOf(selected)
        chip.visibility = if (state == WardrobeAction.WEARING) View.INVISIBLE else View.VISIBLE
        name.text = selected.name
        val (label, style) = when (state) {
            WardrobeAction.WEARING -> "Wearing" to ButtonStyle.EQUIPPED
            WardrobeAction.WEAR -> "Wear" to ButtonStyle.PRIMARY
            WardrobeAction.BUY -> "Buy · ${selected.price}" to ButtonStyle.PRIMARY
            WardrobeAction.LOCKED -> "${selected.price} coins" to ButtonStyle.LOCKED
        }
        action.text = label
        action.pill(style, actionSp)
        action.setPadding(dp(12), 0, dp(12), action.paddingBottom)
        action.isEnabled = state == WardrobeAction.WEAR || state == WardrobeAction.BUY
        for (t in tiles) t.bind(t.item.id == selected.id, stateOf(t.item))
    }

    private fun pick(c: Cosmetic) {
        selected = c
        refresh()
    }

    private fun pickSlot(s: Slot) {
        if (s == slot) return
        slot = s
        selected = shop.equipped(s)
        styleTabs()
        fillGrid()
        refresh()
    }

    private fun act() {
        when (stateOf(selected)) {
            WardrobeAction.WEAR -> shop.equip(selected)
            WardrobeAction.BUY -> shop.buy(selected)
            else -> return
        }
        refresh()
    }

    private fun rounded(fill: Int, stroke: Int, radius: Int) = GradientDrawable().apply {
        cornerRadius = radius.toFloat(); setColor(fill); if (stroke != 0) setStroke(dp(2), stroke)
    }

    private companion object {
        const val KEY_SLOT = "slot"
        const val KEY_ITEM = "item"
    }
}
