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
            val widthDp = (resources.configuration.screenWidthDp - 32).coerceIn(280, 480)
            val screenHeightDp = resources.configuration.screenHeightDp
            val heightDp = (screenHeightDp * 0.84f).toInt().coerceIn(280, screenHeightDp)
            window.setLayout((widthDp * density).toInt(), (heightDp * density).toInt())
            window.setGravity(Gravity.CENTER)
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            window.attributes = window.attributes.apply { dimAmount = 0.42f }
        }
    }
}
