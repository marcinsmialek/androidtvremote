package com.hari.androidtvremote.ui.app

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import com.hari.androidtvremote.androidLib.remote.Remotemessage

internal enum class RemoteHaptic {
    DpadDirection,
    RepeatTick,
    Confirm,
    RockerStep,
    SystemButton,
    PowerPress,
    ToggleOn,
    ToggleOff,
    LongPressThreshold,
    ReleaseAfterHold,
    SwipeLock,
    GestureStart,
    GestureEnd,
    Reject,
}

internal fun View.performRemoteHaptic(haptic: RemoteHaptic, enabled: Boolean) {
    if (!enabled) return
    val constant = when (haptic) {
        RemoteHaptic.DpadDirection -> HapticFeedbackConstants.CLOCK_TICK
        RemoteHaptic.RepeatTick -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
            } else {
                HapticFeedbackConstants.CLOCK_TICK
            }
        }
        RemoteHaptic.Confirm -> HapticFeedbackConstants.CONTEXT_CLICK
        RemoteHaptic.RockerStep -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                HapticFeedbackConstants.SEGMENT_TICK
            } else {
                HapticFeedbackConstants.CLOCK_TICK
            }
        }
        RemoteHaptic.SystemButton -> HapticFeedbackConstants.VIRTUAL_KEY
        RemoteHaptic.PowerPress -> HapticFeedbackConstants.CONTEXT_CLICK
        RemoteHaptic.ToggleOn -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                HapticFeedbackConstants.TOGGLE_ON
            } else {
                HapticFeedbackConstants.VIRTUAL_KEY
            }
        }
        RemoteHaptic.ToggleOff -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                HapticFeedbackConstants.TOGGLE_OFF
            } else {
                HapticFeedbackConstants.CLOCK_TICK
            }
        }
        RemoteHaptic.LongPressThreshold -> HapticFeedbackConstants.LONG_PRESS
        RemoteHaptic.ReleaseAfterHold -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                HapticFeedbackConstants.KEYBOARD_RELEASE
            } else {
                return
            }
        }
        RemoteHaptic.SwipeLock -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE
            } else {
                HapticFeedbackConstants.CLOCK_TICK
            }
        }
        RemoteHaptic.GestureStart -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.GESTURE_START
            } else {
                HapticFeedbackConstants.VIRTUAL_KEY
            }
        }
        RemoteHaptic.GestureEnd -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.GESTURE_END
            } else {
                return
            }
        }
        RemoteHaptic.Reject -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.REJECT
            } else {
                HapticFeedbackConstants.LONG_PRESS
            }
        }
    }
    performHapticFeedback(constant)
}

internal fun View.performHoldRepeatTick(enabled: Boolean) {
    if (!enabled) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        performRemoteHaptic(RemoteHaptic.RepeatTick, enabled = true)
    } else {
        performRemoteHaptic(RemoteHaptic.LongPressThreshold, enabled = true)
    }
}

internal fun Remotemessage.RemoteKeyCode.pressHaptic(): RemoteHaptic = when (this) {
    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP,
    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN,
    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT,
    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT -> RemoteHaptic.DpadDirection
    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER -> RemoteHaptic.Confirm
    Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_UP,
    Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_DOWN,
    Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_UP,
    Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_DOWN -> RemoteHaptic.RockerStep
    Remotemessage.RemoteKeyCode.KEYCODE_POWER -> RemoteHaptic.PowerPress
    else -> RemoteHaptic.SystemButton
}
