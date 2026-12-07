package com.hari.androidtvremote.ui.app

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import com.hari.androidtvremote.androidLib.remote.Remotemessage

internal enum class RemoteHaptic {
    DpadDirection,
    DpadHoldThreshold,
    Confirm,
    RockerStep,
    SystemButton,
    PowerPress,
    LongPressThreshold,
    ReleaseAfterHold,
    SwipeLock,
    GestureStart,
    GestureEnd,
}

internal fun View.performRemoteHaptic(haptic: RemoteHaptic, enabled: Boolean) {
    if (!enabled) return
    val constant = when (haptic) {
        RemoteHaptic.DpadDirection -> HapticFeedbackConstants.CLOCK_TICK
        RemoteHaptic.DpadHoldThreshold -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
            } else {
                HapticFeedbackConstants.LONG_PRESS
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
        RemoteHaptic.PowerPress -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.VIRTUAL_KEY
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
    }
    performHapticFeedback(constant)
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
