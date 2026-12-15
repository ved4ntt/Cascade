package com.supershade.plus

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * How far the shade panel has been pulled up towards closing, 0 (resting) to 1 (off the top).
 * ShadeRoot publishes it; the window manager eases the blur behind the shade out with it, so the
 * blur is gone when the panel is, instead of lingering for a moment after it has left.
 */
object ShadeDragLink {
    val fraction = MutableStateFlow(0f)

    /**
     * Whether the notification list can scroll at all. When it can't (a few short cards), a swipe
     * up anywhere on the page closes the shade, handled by the shade itself instead of the list.
     */
    val feedScrollable = MutableStateFlow(true)

    /**
     * Finger-driven opening. null while the shade opens by itself; otherwise how far the finger has
     * pulled it down, 0 (hidden above the screen) to 1 (fully open). The touch strip sets it, the
     * shade panel follows it.
     */
    val openProgress = MutableStateFlow<Float?>(null)

    /** Set by the touch strip when the finger lifts: true finishes the opening, false puts it back. */
    val openRelease = MutableStateFlow<Boolean?>(null)
}
