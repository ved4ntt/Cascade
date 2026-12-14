package com.supershade.plus

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.core.content.ContextCompat
import com.supershade.shizuku.StatusBarGovernor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Payment apps (UPI, wallets, banks) refuse to run while any accessibility service is switched on.
 * They read the phone's setting; they don't care what the service does. So while one of them is in
 * front, this really switches this app's accessibility service OFF (through Shizuku, the same way
 * the permission grants work), and switches it back ON when you leave. Nothing is hidden or faked:
 * for as long as the payment app is open, the service is genuinely off.
 *
 * It needs Shizuku to be running. Without it nothing changes.
 *
 * The first moment a payment app opens can't be prevented (the service is what notices the app), so
 * if an app complains once, close it and open it again.
 */
object PaymentAccessibilityGuard {
    private const val TAG = "PaymentA11yGuard"
    private const val SERVICE_CLASS = "com.supershade.service.SuperShadeAccessibilityService"
    private const val PREFS = "payment_a11y_guard"
    private const val KEY_PAUSED = "paused"
    private const val POLL_MS = 2_000L

    /** Packages that come in front of a payment app without meaning you left it. */
    private val TRANSIENT = setOf("android", "com.android.systemui")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watcher: Job? = null
    private var screenOff: BroadcastReceiver? = null

    @Volatile private var paused = false

    private fun component(context: Context) = ComponentName(context.packageName, SERVICE_CLASS)

    private fun remember(context: Context, value: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_PAUSED, value).apply()
    }

    private fun wasPaused(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_PAUSED, false)

    private suspend fun enabledServices(governor: StatusBarGovernor): MutableList<String> {
        val current = governor.runShellOutput("settings", "get", "secure", "enabled_accessibility_services").trim()
        return current.split(':').filter { it.isNotBlank() && it != "null" }.toMutableList()
    }

    /** Switches the accessibility service off until the payment app is left. */
    fun pause(context: Context, governor: StatusBarGovernor) {
        if (paused) return
        paused = true
        val app = context.applicationContext
        scope.launch {
            val me = component(app)
            val all = enabledServices(governor)
            val rest = all.filter { ComponentName.unflattenFromString(it) != me }
            if (rest.size == all.size) {
                // Not in the list (already off): nothing to switch off, nothing to bring back.
                paused = false
                return@launch
            }
            // Remembered first, so a killed process still switches it back on later.
            remember(app, true)
            val ok = if (rest.isEmpty()) {
                governor.runShell("settings", "delete", "secure", "enabled_accessibility_services") &&
                    governor.runShell("settings", "put", "secure", "accessibility_enabled", "0")
            } else {
                governor.runShell("settings", "put", "secure", "enabled_accessibility_services", rest.joinToString(":"))
            }
            if (!ok) {
                Log.w(TAG, "Could not switch the accessibility service off (is Shizuku running?)")
                remember(app, false)
                paused = false
                return@launch
            }
            Log.i(TAG, "Accessibility service off while a payment app is open")
            watch(app, governor)
        }
    }

    /** After a restart or a killed process: switches the service back on if it was left off. */
    fun restoreIfNeeded(context: Context, governor: StatusBarGovernor) {
        val app = context.applicationContext
        if (watcher?.isActive == true) return
        if (!wasPaused(app)) return
        scope.launch { resume(app, governor) }
    }

    private fun watch(app: Context, governor: StatusBarGovernor) {
        watcher?.cancel()
        registerScreenOff(app, governor)
        watcher = scope.launch {
            var away = 0
            var unknown = 0
            while (isActive) {
                delay(POLL_MS)
                val pkg = foregroundPackage(governor)
                when {
                    pkg == null -> {
                        unknown++
                        if (unknown >= 4) break
                    }
                    pkg in TRANSIENT || pkg.contains("inputmethod", true) || pkg.contains("keyboard", true) -> Unit
                    PaymentSafeMode.matches(app, pkg) -> {
                        away = 0
                        unknown = 0
                    }
                    else -> {
                        unknown = 0
                        away++
                        if (away >= 2) break
                    }
                }
            }
            resume(app, governor)
        }
    }

    private suspend fun resume(app: Context, governor: StatusBarGovernor) {
        unregisterScreenOff(app)
        // The touch strip stays down while this is set; clearing it lets it come back when the service does.
        PaymentSafeMode.active = false
        val me = component(app)
        val all = enabledServices(governor)
        if (all.none { ComponentName.unflattenFromString(it) == me }) all += me.flattenToString()
        val ok = governor.runShell("settings", "put", "secure", "enabled_accessibility_services", all.joinToString(":")) &&
            governor.runShell("settings", "put", "secure", "accessibility_enabled", "1")
        if (ok) {
            Log.i(TAG, "Accessibility service back on")
            remember(app, false)
        } else {
            // Left remembered, so the next start of the shade service tries again.
            Log.w(TAG, "Could not switch the accessibility service back on")
        }
        paused = false
        watcher = null
    }

    /** The app that has focus now, or null when it can't be read. */
    private suspend fun foregroundPackage(governor: StatusBarGovernor): String? {
        val out = governor.runShellOutput("sh", "-c", "dumpsys window | grep -E 'mCurrentFocus|mFocusedApp'")
        val line = out.lineSequence().firstOrNull { it.contains("mCurrentFocus") && it.contains('/') }
            ?: out.lineSequence().firstOrNull { it.contains("mFocusedApp") && it.contains('/') }
            ?: return null
        return Regex("([A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z0-9_]+)+)/").find(line)?.groupValues?.get(1)
    }

    private fun registerScreenOff(app: Context, governor: StatusBarGovernor) {
        if (screenOff != null) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                // The phone was locked: whatever was open is not being used.
                watcher?.cancel()
                scope.launch { resume(app, governor) }
            }
        }
        screenOff = receiver
        ContextCompat.registerReceiver(app, receiver, IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun unregisterScreenOff(app: Context) {
        screenOff?.let { runCatching { app.unregisterReceiver(it) } }
        screenOff = null
    }
}
