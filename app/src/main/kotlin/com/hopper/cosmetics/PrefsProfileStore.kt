package com.hopper.cosmetics

import android.content.Context

/** Adapter: the profile in SharedPreferences. */
class PrefsProfileStore(context: Context) : ProfileStore {
    private val prefs = context.getSharedPreferences("profile", Context.MODE_PRIVATE)

    override fun load() = Profile(
        coins = prefs.getInt("coins", 0).coerceAtLeast(0),
        owned = prefs.getStringSet("owned", null)?.toSet() ?: emptySet(), // copy: the returned set must not be kept
        equipped = Slot.entries.mapNotNull { s -> prefs.getString("equipped_${s.name}", null)?.let { s to it } }.toMap(),
    )

    override fun save(p: Profile) {
        prefs.edit().apply {
            putInt("coins", p.coins)
            putStringSet("owned", p.owned)
            for ((slot, id) in p.equipped) putString("equipped_${slot.name}", id)
        }.apply()
    }
}
