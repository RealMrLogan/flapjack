package com.hopper

import android.app.Activity
import android.content.Context
import android.view.WindowInsets
import android.view.WindowInsetsController

/** Every screen is fullscreen: hides status bar, nav bar and the tablet taskbar; an edge swipe shows them briefly. */
open class ImmersiveActivity : Activity() {
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.insetsController?.run {
            hide(WindowInsets.Type.systemBars())
            systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()
