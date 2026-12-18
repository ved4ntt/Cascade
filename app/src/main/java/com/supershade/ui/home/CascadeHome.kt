package com.supershade.ui.home

import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.supershade.haptics.LocalSuperHaptics
import com.supershade.ui.settings.SettingsPage
import kotlinx.coroutines.delay

private class SetupItem(
    val icon: ImageVector,
    val title: String,
    val detail: String,
    val done: Boolean,
    val required: Boolean,
    val onClick: () -> Unit,
)

private class HubEntry(
    val page: SettingsPage,
    val icon: ImageVector,
    val detail: String,
)

private val HubEntries = listOf(
    HubEntry(SettingsPage.SYSTEM, Icons.Rounded.Shield, "Permissions, Shizuku, accessibility"),
    HubEntry(SettingsPage.GESTURES, Icons.Rounded.TouchApp, "Pull zones, strict block, payment safety"),
    HubEntry(SettingsPage.APPEARANCE, Icons.Rounded.Palette, "Colors, blur, dark mode, borders"),
    HubEntry(SettingsPage.TILES, Icons.Rounded.GridView, "Tile shape, size, columns and layout"),
    HubEntry(SettingsPage.NOTIFICATIONS, Icons.Rounded.Notifications, "Density, grouping, hidden channels"),
    HubEntry(SettingsPage.ABOUT, Icons.Rounded.Info, "Version, updates and what's new"),
)

/**
 * Cascade's home screen, in the One UI style: a large title, one card to switch the shade on and off, a
 * short checklist of what it needs (each with a one-tap fix), and every setting, grouped into pages.
 */
@Composable
fun CascadeHome(
    shadeActive: Boolean,
    onToggleShade: (Boolean) -> Unit,
    notificationAccessGranted: Boolean,
    overlayGranted: Boolean,
    accessibilityGranted: Boolean,
    shizukuConnected: Boolean,
    shizukuPermGranted: Boolean,
    writeSettingsGranted: Boolean,
    onGrantNotificationAccess: () -> Unit,
    onGrantOverlay: () -> Unit,
    onGrantAccessibility: () -> Unit,
    onShizuku: () -> Unit,
    onGrantWriteSettings: () -> Unit,
    onGrantAll: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onPreview: () -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
    onWhatsNew: () -> Unit,
    appVersion: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalSuperHaptics.current
    val scheme = MaterialTheme.colorScheme
    val shizukuReady = shizukuConnected && shizukuPermGranted

    val items = listOf(
        SetupItem(
            Icons.Rounded.Notifications, "Notification access",
            if (notificationAccessGranted) "Cascade can show your notifications" else "Needed to show your notifications",
            notificationAccessGranted, true, onGrantNotificationAccess,
        ),
        SetupItem(
            Icons.Rounded.Layers, "Display over other apps",
            if (overlayGranted) "The shade can appear over any app" else "Needed to draw the shade on screen",
            overlayGranted, true, onGrantOverlay,
        ),
        SetupItem(
            Icons.Rounded.Accessibility, "Accessibility service",
            if (accessibilityGranted) "On: you can pull from anywhere along the status bar. It switches itself off in payment apps (needs Shizuku)."
            else "Recommended: lets you pull from anywhere along the status bar",
            accessibilityGranted, false, onGrantAccessibility,
        ),
        SetupItem(
            Icons.Rounded.Bolt, "Shizuku",
            when {
                shizukuReady -> "Connected: status bar control and quick toggles work"
                shizukuConnected -> "Running: allow Cascade inside Shizuku"
                else -> "Not running: start Shizuku for status bar control"
            },
            shizukuReady, false, onShizuku,
        ),
        SetupItem(
            Icons.Rounded.Tune, "Modify system settings",
            if (writeSettingsGranted) "Brightness and system toggles are allowed" else "Needed for brightness and some toggles",
            writeSettingsGranted, false, onGrantWriteSettings,
        ),
    )
    val readyCount = items.count { it.done }
    val coreReady = notificationAccessGranted && overlayGranted
    // The switch shows what is really happening: on only when it is on AND it can work.
    val reallyOn = shadeActive && coreReady
    val statusText = when {
        reallyOn -> "on and ready"
        shadeActive -> "waiting for permissions"
        else -> "off"
    }
    val showRestrictedTip = Build.VERSION.SDK_INT >= 33 && (!notificationAccessGranted || !accessibilityGranted)

    // Entrance: each block fades up a beat after the one before it.
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(36.dp))
        Reveal(0) {
            Column {
                Text(
                    "Cascade",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    modifier = Modifier.padding(start = 8.dp),
                )
                Text(
                    "Notification shade and control center",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 20.dp),
                )
            }
        }

        // The one switch.
        Reveal(1) {
            val start by animateColorAsState(
                if (reallyOn) scheme.primaryContainer else scheme.surfaceContainerHigh,
                tween(450), label = "heroStart",
            )
            val end by animateColorAsState(
                if (reallyOn) scheme.tertiaryContainer else scheme.surfaceContainer,
                tween(450), label = "heroEnd",
            )
            val ink by animateColorAsState(
                if (reallyOn) scheme.onPrimaryContainer else scheme.onSurface,
                tween(450), label = "heroInk",
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(start, end))),
            ) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = statusText,
                                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                                label = "heroStatus",
                            ) { text ->
                                Text(
                                    "Cascade is $text",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ink,
                                )
                            }
                            Text(
                                when {
                                    reallyOn -> "Pull down from the top of the screen"
                                    shadeActive -> "Allow the two required permissions below"
                                    else -> "Turn on to replace the system shade"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ink.copy(alpha = 0.75f),
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        Switch(
                            checked = reallyOn,
                            onCheckedChange = { wantOn ->
                                if (wantOn && !coreReady) {
                                    // It can't work yet: say why instead of flipping a switch that does nothing.
                                    haptics?.lightTap()
                                    Toast.makeText(
                                        context,
                                        "Allow notification access and display over other apps first",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                } else {
                                    onToggleShade(wantOn)
                                }
                            },
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    // A small picture of the quick-settings tiles.
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(4) { i ->
                            val tint by animateColorAsState(
                                ink.copy(alpha = if (reallyOn && i < 2) 0.30f else 0.12f),
                                animationSpec = tween(350, delayMillis = i * 40),
                                label = "tile$i",
                            )
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(tint),
                            )
                        }
                    }
                }
            }
        }

        Reveal(2) {
            Column {
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionPill("Preview shade", Icons.Rounded.PlayArrow, Modifier.weight(1f), enabled = coreReady) {
                        haptics?.lightTap()
                        onPreview()
                    }
                    ActionPill("Grant all", Icons.Rounded.AutoAwesome, Modifier.weight(1f), enabled = shizukuReady) {
                        haptics?.lightTap()
                        onGrantAll()
                    }
                }
                if (!shizukuReady) {
                    Text(
                        "\"Grant all\" gives Cascade every permission in one tap once Shizuku is running.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 12.dp, top = 8.dp, end = 12.dp),
                    )
                }
            }
        }

        Reveal(3) {
            Column {
                SectionLabel("Setup  \u00B7  $readyCount of ${items.size} ready")
                ProgressTrack(readyCount.toFloat() / items.size)
                Spacer(Modifier.height(12.dp))
                GroupCard {
                    items.forEachIndexed { index, item ->
                        if (index > 0) RowDivider()
                        SetupRow(item) {
                            haptics?.lightTap()
                            item.onClick()
                        }
                    }
                }
                // Android 13+ blocks these two switches for an app that was installed from a file.
                AnimatedVisibility(
                    visible = showRestrictedTip,
                    enter = fadeIn(tween(250)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                    exit = fadeOut(tween(200)) + shrinkVertically(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = scheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                    ) {
                        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                            Text(
                                "Switch greyed out, or it says \"restricted setting\"?",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onSurface,
                            )
                            Text(
                                "Android blocks notification access and accessibility for apps installed from a file. " +
                                    "Open App info, tap the three dots and choose \"Allow restricted settings\". " +
                                    "With Shizuku running, \"Grant all\" does this for you.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                            )
                            ActionPill("Open App info", Icons.Rounded.Info, Modifier.fillMaxWidth()) {
                                haptics?.lightTap()
                                onOpenAppInfo()
                            }
                        }
                    }
                }
            }
        }

        Reveal(4) {
            Column {
                SectionLabel("Settings")
                GroupCard {
                    HubEntries.forEachIndexed { index, entry ->
                        if (index > 0) RowDivider()
                        LinkRow(entry.icon, entry.page.title, entry.detail) {
                            haptics?.lightTap()
                            onOpenPage(entry.page)
                        }
                    }
                }
            }
        }

        Reveal(5) {
            Column {
                SectionLabel("More")
                GroupCard {
                    LinkRow(Icons.Rounded.AutoAwesome, "What's new", "Version $appVersion") {
                        haptics?.lightTap()
                        onWhatsNew()
                    }
                }
                Text(
                    "Cascade $appVersion  \u00B7  Based on SuperShade (Apache 2.0)",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                )
            }
        }
    }
}

/** Fades a block up into place, [index] beats after the screen opens. */
@Composable
private fun Reveal(index: Int, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 55L)
        shown = true
    }
    val alpha by animateFloatAsState(if (shown) 1f else 0f, tween(420), label = "revealAlpha")
    val lift by animateDpAsState(
        if (shown) 0.dp else 22.dp,
        spring(dampingRatio = 0.85f, stiffness = 300f),
        label = "revealLift",
    )
    Box(
        Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = lift.toPx()
        },
    ) {
        content()
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, top = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun ProgressTrack(fraction: Float) {
    val scheme = MaterialTheme.colorScheme
    val shown by animateFloatAsState(fraction, spring(dampingRatio = 0.9f, stiffness = 200f), label = "setupProgress")
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(50))
            .background(scheme.onSurface.copy(alpha = 0.10f)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(shown.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(scheme.primary),
        )
    }
}

@Composable
private fun GroupCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        Modifier.padding(start = 72.dp, end = 20.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
    )
}

@Composable
private fun ActionPill(
    label: String,
    icon: ImageVector,
    modifier: Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    // A springy squeeze while the finger is down, as One UI buttons do.
    val scale by animateFloatAsState(
        if (pressed && enabled) 0.96f else 1f,
        spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "pillPress",
    )
    val alpha by animateFloatAsState(if (enabled) 1f else 0.45f, tween(250), label = "pillAlpha")
    Row(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.secondaryContainer.copy(alpha = alpha))
            .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = scheme.onSecondaryContainer.copy(alpha = alpha), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = scheme.onSecondaryContainer.copy(alpha = alpha), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun IconBadge(icon: ImageVector, active: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        if (active) scheme.primary.copy(alpha = 0.16f) else scheme.onSurface.copy(alpha = 0.08f),
        tween(300), label = "badgeBg",
    )
    val tint by animateColorAsState(
        if (active) scheme.primary else scheme.onSurfaceVariant,
        tween(300), label = "badgeTint",
    )
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun SetupRow(item: SetupItem, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(item.icon, item.done)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface)
            Text(
                item.detail,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        // The tick and the button swap with a short fade as a permission lands.
        AnimatedContent(
            targetState = item.done,
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
            label = "setupTrailing",
        ) { done ->
            if (done) {
                Icon(Icons.Rounded.CheckCircle, "Ready", tint = scheme.primary, modifier = Modifier.size(24.dp))
            } else {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (item.required) scheme.primary else scheme.secondaryContainer)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        if (item.required) "Allow" else "Set up",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (item.required) scheme.onPrimary else scheme.onSecondaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun LinkRow(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, true)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = scheme.onSurfaceVariant)
    }
}
