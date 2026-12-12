package com.noor.wallelock

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo

class AppLockService : AccessibilityService() {

    private var lastLockPkg = ""
    private var lastLockAt = 0L
    private var receiver: BroadcastReceiver? = null

    // The package the user last unlocked, plus when. While the same app stays
    // in the foreground we must NOT re-lock it, even if its inner activities
    // fire more WINDOW_STATE_CHANGED events.
    private var unlockedAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                Prefs.unlockedPkg = null // re-lock when the screen turns off
                unlockedAt = 0L
            }
        }
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(receiver, filter)
        }
    }

    /**
     * Resolve the package of the app that is actually in the foreground.
     * Inner activities of the same app must resolve to the same package so
     * we never re-lock an app the user already unlocked.
     */
    private fun foregroundPkg(e: AccessibilityEvent): String? {
        try {
            val windows = windows
            if (windows != null) {
                for (w in windows) {
                    if (w.type == AccessibilityWindowInfo.TYPE_APPLICATION && w.isFocused) {
                        val root = w.root ?: continue
                        val p = root.packageName?.toString()
                        if (!p.isNullOrBlank()) return p
                    }
                }
            }
        } catch (_: Exception) {
        }
        return e.packageName?.toString()
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (e == null || e.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = foregroundPkg(e) ?: return

        if (pkg == packageName || pkg == "com.android.systemui") return
        if (pkg.contains("inputmethod") || pkg.contains("keyboard")) return
        if (pkg.contains("launcher")) return

        // The app currently unlocked and still in the foreground: keep it open.
        if (Prefs.unlockedPkg == pkg) return

        // A different app came to the foreground -> the previous unlock is over.
        if (Prefs.unlockedPkg != null && Prefs.unlockedPkg != pkg) {
            Prefs.unlockedPkg = null
            unlockedAt = 0L
        }

        if (pkg in Prefs.locked(this)) {
            showLock(pkg)
        }
    }

    private fun showLock(pkg: String) {
        val now = SystemClock.elapsedRealtime()
        // Debounce: do not spam the lock screen for the same app.
        if (pkg == lastLockPkg && now - lastLockAt < 1200) return
        lastLockPkg = pkg
        lastLockAt = now
        try {
            val i = Intent(this, LockActivity::class.java)
                .putExtra("pkg", pkg)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                )
            startActivity(i)
        } catch (_: Exception) {
        }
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
