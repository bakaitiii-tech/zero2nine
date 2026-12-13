package com.leftovers.app

import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager

class QuickAddActivity : MainActivity() {
    override val quickAddWindow = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.post {
            val density = resources.displayMetrics.density
            val widthDp = (resources.configuration.screenWidthDp - 16).coerceIn(280, 480)
            val screenHeightDp = resources.configuration.screenHeightDp
            val heightDp = (screenHeightDp / 4).coerceIn(minOf(240, screenHeightDp), screenHeightDp)
            window.setLayout((widthDp * density).toInt(), (heightDp * density).toInt())
            window.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL)
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            window.attributes = window.attributes.apply {
                y = (16 * density).toInt()
                dimAmount = 0.26f
            }
        }
    }
}
