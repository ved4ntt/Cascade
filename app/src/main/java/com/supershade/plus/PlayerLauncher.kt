package com.supershade.plus

import android.os.Build

/**
 * Opens the player: its own now-playing screen where its media session offers one, else the app.
 * Returns whether something opened.
 */
internal fun openPlayerApp(context: android.content.Context, media: com.supershade.domain.media.MediaRepository, player: String?): Boolean {
    val session = media.sessionActivity()
    if (session != null && (player == null || player == media.playerPackage())) {
        val sent = runCatching {
            if (Build.VERSION.SDK_INT >= 34) {
                val options = android.app.ActivityOptions.makeBasic()
                    .setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                session.send(context, 0, null, null, null, null, options.toBundle())
            } else {
                session.send()
            }
        }.isSuccess
        if (sent) return true
    }
    val pkg = player ?: media.playerPackage() ?: return false
    val launch = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
    return runCatching {
        context.startActivity(launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED))
    }.isSuccess
}
