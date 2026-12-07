# Long-Press & Modern Haptics Specification

## 1. Protocol Semantics (Android TV Remote v2)

The protocol layer (`Remotemessage.RemoteDirection`) already supports physical-remote key states:

| Direction | Value | TV-Side Behavior |
|---|---|---|
| `START_LONG` | `1` | Injects `KeyEvent.ACTION_DOWN`. Google TV natively handles key-repeat (D-Pad, Volume, Channel, Rewind/FF) and `longPressTimeout` (OK context menu, Home dashboard, Power menu, Back). |
| `END_LONG` | `2` | Injects `KeyEvent.ACTION_UP` to end the held key. |
| `SHORT` | `3` | Single press-and-release tap. |

### Physical-Remote Model

- Send `START_LONG` immediately on pointer-down (`awaitFirstDown`) and `END_LONG` on pointer-up, cancel, drag-out, disconnect, or lifecycle pause.
- **Zero added tap latency**: a quick tap sends `START_LONG` then `END_LONG` ~60–120 ms later, which Google TV handles identically to a physical remote tap. Holding naturally triggers Google TV's native repeat rate and long-press menus without double-waiting on a phone-side timer.
- **Strict FIFO ordering**: `TvRemoteViewModel.sendKey` dispatches key commands through `Dispatchers.IO.limitedParallelism(1)` so a fast `START_LONG` + `END_LONG` pair can never be reordered across threads.

---

## 2. Stuck-Key Risk Analysis & Mitigation

Only real stuck-key vectors are addressed:

1. **Stale `START_LONG` replay on dead/failed socket (Real Risk)**:
   - When the TLS socket dies mid-hold, Google TV tears down held keys on connection close, so sending `END_LONG` on a dead socket is a no-op.
   - However, `RemoteSession.sendCommand` currently routes failed/disconnected writes to `triggerReconnectAndSend(...)`, which would replay a stale `START_LONG` *after* reconnect when the user has already lifted their finger.
   - **Rule**: Only `RemoteDirection.SHORT` uses `triggerReconnectAndSend`. For `START_LONG` on a dead/failed socket, call `attemptToReconnect()` without queueing the command. For `END_LONG` on a dead socket, drop silently.
2. **Live socket during UI/lifecycle interruption (Real Risk)**:
   - `KeepAliveService` keeps the TLS socket alive in the background. If the user switches apps, locks the screen, receives a call, navigates away, or disconnects manually while holding a button, the TV would keep receiving `ACTION_DOWN` if `END_LONG` is not sent.
   - **Rule**:
     - Track a single `activeLongPressKey: Remotemessage.RemoteKeyCode?` on the main thread in `TvRemoteViewModel`.
     - `START_LONG`: if another key is currently active, dispatch `END_LONG` for it first; record `activeLongPressKey`; apply any optimistic volume state update once; dispatch `START_LONG`.
     - `END_LONG`: no-op if `activeLongPressKey != keyCode`; clear `activeLongPressKey`; dispatch `END_LONG`.
     - Provide `releaseActiveLongPress()` and invoke it from `disconnectCurrentDeviceInternal()` (before `abort()`), `handleDeviceDisconnected()`, `onCleared()`, and `RemoteScreen` (`LifecycleEventEffect(Lifecycle.Event.ON_PAUSE)` and `DisposableEffect` `onDispose`).

---

## 3. Interaction & Gesture Design

### Shared `Modifier.pressAndHoldKey` (`RemoteScreen.kt`)

- Implemented as `internal fun Modifier.pressAndHoldKey(...)` using `pointerInput` + `awaitEachGesture`:
  1. Wait for `awaitFirstDown(requireUnconsumed = false)`.
  2. Set pressed visual state (`onPressedChange(true)`) and invoke `onPressStart()`.
  3. Track the pointer until release, cancellation, or dragging outside the composable bounds.
  4. In `finally`, always reset pressed visual state (`onPressedChange(false)`) and invoke `onPressEnd()`.
- Preserves TalkBack accessibility semantics (`Role.Button` + click action).
- Replaces hardcoded `delay(160)` visual press flashes with real down/up press state.

### `GoogleTvDPad` (`RemoteScreen.kt`)

- Replace the 4 overlapping `matchParentSize()` clickable boxes with a single polar-coordinate `pointerInput` on the D-Pad ring:
  - Hit-test using `atan2` (45°/135°/225°/315° sectors) and radius within `[innerRadius, outerRadius]`.
  - Dispatch `START_LONG` on down and `END_LONG` on release, cancel, or sliding out of the active sector/ring.
  - Keep `activeZone` highlighted for the full hold duration.
- Wire the Center (`OK`) `Surface` with `Modifier.pressAndHoldKey` for `KEYCODE_DPAD_CENTER`.

### `TouchpadPanel` (`RemoteScreen.kt`)

- Unify the two separate `pointerInput` blocks (`detectTapGestures` + `detectDragGestures`, which previously risked double-firing `KEYCODE_DPAD_CENTER`) into a single `awaitEachGesture` loop.
- **Swipe-and-hold**: Replace the client-side `repeatJob` (`350ms`/`160ms` `SHORT` loop) with native `START_LONG` / `END_LONG` on the locked swipe direction. Switching directions while holding sends `END_LONG(old)` then `START_LONG(new)`.
- **Stationary hold**: If the pointer stays within `TouchpadConfig.LOCK_THRESHOLD_PX` past `viewConfiguration.longPressTimeoutMillis`, send `START_LONG(KEYCODE_DPAD_CENTER)` and `END_LONG` on release.
- **Quick stationary tap**: Sends `SHORT(KEYCODE_DPAD_CENTER)`.

---

## 4. Complete Button Matrix

### Buttons Upgraded to Long-Press (`START_LONG` / `END_LONG`)

| Button | `RemoteKeyCode` | Google TV Hold Behavior | Location |
|---|---|---|---|
| D-Pad Up / Down / Left / Right | `KEYCODE_DPAD_UP`, `DOWN`, `LEFT`, `RIGHT` | Continuous cursor/list scrolling | `GoogleTvDPad` (`RemoteScreen.kt`) |
| D-Pad Center (OK) | `KEYCODE_DPAD_CENTER` | Context menu (Move/Uninstall/Details) | `GoogleTvDPad` (`RemoteScreen.kt`) |
| Touchpad Center Hold | `KEYCODE_DPAD_CENTER` | Context menu on stationary hold | `TouchpadPanel` (`RemoteScreen.kt`) |
| Touchpad Swipe-Hold | `KEYCODE_DPAD_UP/DOWN/LEFT/RIGHT` | Native continuous scrolling | `TouchpadPanel` (`RemoteScreen.kt`) |
| Volume Up / Down | `KEYCODE_VOLUME_UP`, `DOWN` | Continuous volume ramp | `RemoteVerticalRocker` (`RemoteScreen.kt`) |
| Channel Up / Down | `KEYCODE_CHANNEL_UP`, `DOWN` | Continuous channel/EPG paging | `RemoteVerticalRocker` (`RemoteScreen.kt`) |
| Home | `KEYCODE_HOME` | Quick Settings / Dashboard / Recents | `RemoteControlDeck` (`RemoteScreen.kt`) |
| Back | `KEYCODE_BACK` | Exit to Home / nested menu back | `RemoteControlDeck` (`RemoteScreen.kt`) |
| Power (4 places) | `KEYCODE_POWER` | Power / Restart / Sleep menu | `HomeScreen.kt` TopAppBar; `PowerRow`, `BUTTON_POWER`, `BUTTON_POWER_MINI` (`RemoteScreen.kt`) |
| Menu | `KEYCODE_MENU` | Secondary/context menu in TV apps | `RemoteControlDeck` (`RemoteScreen.kt`) |
| Rewind / Fast Forward | `KEYCODE_MEDIA_REWIND`, `FAST_FORWARD` | Continuous media scrubbing | `MediaButtonStrip` (`RemoteScreen.kt`) |

### Buttons Kept as Single-Press (`SHORT` or Local)

- **Mute** (`KEYCODE_VOLUME_MUTE` in `RemoteControlDeck` and `CastPlayerScreen`): toggle action; avoids optimistic mute-state desync.
- **Play/Pause** (`KEYCODE_MEDIA_PLAY_PAUSE`), **Stop** (`KEYCODE_MEDIA_STOP`), **Recent Apps** (`KEYCODE_APP_SWITCH`): single-trigger actions.
- **Number Pad** (`0–9`, `*`, `#`): discrete digit entry.
- **App Shortcuts** (`AppShortcutStrip`): `sendAppLink`, not a key event.
- **Voice**, **Keyboard**, **Switch Pad**: local app actions (`toggleVoice`, `KeyboardDialog`, pad mode toggle).

---

## 5. Premium Modern Haptics Specification (Isolated Final Stage)

Targets modern Android phones with precise LRA actuators using `View.performHapticFeedback` (`HapticFeedbackConstants`). No legacy vibration-motor tuning, no `VIBRATE` permission, and respects the app's `hapticsEnabled` setting.

### Context-Matched Haptic Palette

| Control Context | Press-Down | Hold Feedback (`longPressTimeoutMillis`+) | Post-Hold Release (only if held) |
|---|---|---|---|
| D-Pad Up / Down / Left / Right | `CLOCK_TICK` | Continuous `SEGMENT_FREQUENT_TICK` every 140 ms (API 34+, else `LONG_PRESS` once) | `KEYBOARD_RELEASE` (API 27+) |
| D-Pad Center (OK) & Touchpad Center | `CONTEXT_CLICK` | `LONG_PRESS` once | `KEYBOARD_RELEASE` (API 27+) |
| Volume & Channel Rockers | `SEGMENT_TICK` (API 34+, else `CLOCK_TICK`) | Continuous `SEGMENT_FREQUENT_TICK` every 170 ms (API 34+, else `LONG_PRESS` once) | `KEYBOARD_RELEASE` (API 27+) |
| Rewind / Fast Forward | `VIRTUAL_KEY` | Continuous `SEGMENT_FREQUENT_TICK` every 140 ms (API 34+, else `LONG_PRESS` once) | `KEYBOARD_RELEASE` (API 27+) |
| System / Media / Number (`HOME`, `BACK`, `MENU`, `RECENT_APPS`, `PLAY_PAUSE`, `STOP`, digits) | `VIRTUAL_KEY` | `LONG_PRESS` once (long-pressable keys only) | `KEYBOARD_RELEASE` (API 27+) |
| Power (`KEYCODE_POWER`, all 4 places) | `CONTEXT_CLICK` | `LONG_PRESS` once | `KEYBOARD_RELEASE` (API 27+) |
| Mute & Pad Mode Switcher | `TOGGLE_ON` / `TOGGLE_OFF` (API 34+) | — | — |
| Touchpad Swipe Lock / Switch | `GESTURE_THRESHOLD_ACTIVATE` (API 34+, else `CLOCK_TICK`) | Continuous `SEGMENT_FREQUENT_TICK` every 140 ms (API 34+) | `GESTURE_END` (API 30+) |
| Voice Toggle | `GESTURE_START` (API 30+) on start | — | `GESTURE_END` (API 30+) on stop |
| Disconnected Remote Key | `REJECT` (API 30+, else `LONG_PRESS`) | Suppressed (no hold/release haptics) | Suppressed |

### Release Behavior Rule

- Quick taps fire **only** the crisp press-down haptic (no double-buzz on release).
- `KEYBOARD_RELEASE` fires **only** when releasing after the hold threshold (`viewConfiguration.longPressTimeoutMillis`) was crossed while connected.
