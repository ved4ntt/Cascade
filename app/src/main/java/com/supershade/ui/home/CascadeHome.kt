package com.supershade.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.supershade.haptics.LocalSuperHaptics

private class SetupItem(
    val icon: ImageVector,
    val title: String,
    val detail: String,
    val done: Boolean,
    val required: Boolean,
    val onClick: () -> Unit,
)

/**
 * Cascade's opening screen, in the One UI style: a large title, one card to switch the shade on
 * and off, a short checklist of what it needs (each with a one-tap fix), and a way into the full
 * settings.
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
    onPreview: () -> Unit,
    onOpenSettings: () -> Unit,
    onWhatsNew: () -> Unit,
    appVersion: String,
    modifier: Modifier = Modifier,
) {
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
    val coreReady = items.filter { it.required }.all { it.done }
    val statusText = when {
        !shadeActive -> "off"
        !coreReady -> "on, but it needs permissions"
        else -> "on and ready"
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        // Large title, as One UI's collapsing header rests.
        Spacer(Modifier.height(36.dp))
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

        // The one switch.
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(Brush.linearGradient(listOf(scheme.primaryContainer, scheme.tertiaryContainer))),
        ) {
            Column(Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Cascade is $statusText",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimaryContainer,
                        )
                        Text(
                            if (shadeActive) "Pull down from the top of the screen" else "Turn on to replace the system shade",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onPrimaryContainer.copy(alpha = 0.75f),
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    Switch(checked = shadeActive, onCheckedChange = { onToggleShade(it) })
                }
                Spacer(Modifier.height(20.dp))
                // A small picture of the quick-settings tiles.
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(4) { i ->
                        val tint by animateColorAsState(
                            scheme.onPrimaryContainer.copy(alpha = if (shadeActive && i < 2) 0.30f else 0.12f),
                            animationSpec = tween(300),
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

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionPill("Preview shade", Icons.Rounded.PlayArrow, Modifier.weight(1f)) {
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

        SectionLabel("Setup  \u00B7  $readyCount of ${items.size} ready")
        GroupCard {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        Modifier.padding(start = 72.dp, end = 20.dp),
                        color = scheme.outlineVariant.copy(alpha = 0.4f),
                    )
                }
                SetupRow(item) {
                    haptics?.lightTap()
                    item.onClick()
                }
            }
        }

        SectionLabel("More")
        GroupCard {
            LinkRow(Icons.Rounded.Settings, "All settings", "Style, tiles, notifications, gestures") {
                haptics?.lightTap()
                onOpenSettings()
            }
            HorizontalDivider(
                Modifier.padding(start = 72.dp, end = 20.dp),
                color = scheme.outlineVariant.copy(alpha = 0.4f),
            )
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
private fun ActionPill(
    label: String,
    icon: ImageVector,
    modifier: Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.secondaryContainer.copy(alpha = alpha))
            .clickable(enabled = enabled, onClick = onClick)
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
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (active) scheme.primary.copy(alpha = 0.16f) else scheme.onSurface.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (active) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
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
        if (item.done) {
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
