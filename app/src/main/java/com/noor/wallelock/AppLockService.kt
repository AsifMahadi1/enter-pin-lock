package com.noor.wallelock

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class AppLockService : AccessibilityService() {

    private var lastLockPkg = ""
    private var lastLockAt = 0L
    private var receiver: BroadcastReceiver? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                Prefs.unlockedPkg = null // re-lock when the screen turns off
            }
        }
        registerReceiver(receiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (e == null || e.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = e.packageName?.toString() ?: return

        if (pkg == packageName || pkg == "com.android.systemui") return
        if (pkg.contains("inputmethod") || pkg.contains("keyboard")) return

        // Left the app that was unlocked -> it is locked again.
        if (pkg != Prefs.unlockedPkg) Prefs.unlockedPkg = null

        if (pkg in Prefs.locked(this) && Prefs.unlockedPkg != pkg) showLock(pkg)
    }

    private fun showLock(pkg: String) {
        val now = SystemClock.elapsedRealtime()
        if (pkg == lastLockPkg && now - lastLockAt < 800) return
        lastLockPkg = pkg
        lastLockAt = now
        val i = Intent(this, LockActivity::class.java)
            .putExtra("pkg", pkg)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
        startActivity(i)
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        try {
            receiver?.let { unregisterReceiver(it) }
        } catch (_: Exception) {
        }
        super.onDestroy()
    }
}
