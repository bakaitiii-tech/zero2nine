package com.leftovers.app

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon

object QuickAddShortcut {
    private const val ID = "quick_add_popup"
    private const val ACTION = "com.leftovers.app.action.QUICK_ADD_POPUP"

    fun setEnabled(context: Context, enabled: Boolean): Boolean {
        val manager = context.getSystemService(ShortcutManager::class.java)
        if (!enabled) {
            manager.removeDynamicShortcuts(listOf(ID))
            return true
        }

        val shortcut = ShortcutInfo.Builder(context, ID)
            .setShortLabel("Quick add")
            .setLongLabel("Add an entry in a pop-up")
            .setIcon(Icon.createWithResource(context, R.drawable.ic_stat_wallet))
            .setIntent(
                Intent(context, QuickAddActivity::class.java)
                    .setAction(ACTION)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            .build()
        return manager.addDynamicShortcuts(listOf(shortcut))
    }
}
