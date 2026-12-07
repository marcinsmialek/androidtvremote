# Long-Press & Modern Haptics Implementation Plan

Specification: [long-press-and-haptics.md](../specs/long-press-and-haptics.md)
Guidelines: [AGENTS.md](../../AGENTS.md)

## Stages & Progress

- [x] **Stage 0: Pre-Coding Documentation**
  - Files: `AGENTS.md`, `docs/specs/long-press-and-haptics.md`, `docs/plans/long-press-implementation-plan.md`
  - Goal: Establish style rules, protocol/stuck-key spec, button matrix, and staged plan.

- [x] **Stage 1: Protocol & ViewModel FIFO + Stuck-Key Protection**
  - Files:
    - `app/src/main/java/com/hari/androidtvremote/androidLib/remote/RemoteSession.java`
    - `app/src/main/java/com/hari/androidtvremote/ui/app/TvRemoteViewModel.kt`
    - `app/src/main/java/com/hari/androidtvremote/navigation/AppNavGraph.kt`
  - Tasks:
    - In `RemoteSession.sendCommand(keyCode, direction)`, use `triggerReconnectAndSend` only for `SHORT`; on dead/failed socket, call `attemptToReconnect()` without queueing for `START_LONG`, and drop `END_LONG`.
    - In `TvRemoteViewModel`, add `keyCommandDispatcher = Dispatchers.IO.limitedParallelism(1)`.
    - Extend `sendKey(keyCode, direction = RemoteDirection.SHORT)` with `activeLongPressKey` tracking/deduplication and consolidated volume UI updates.
    - Add `releaseActiveLongPress()` and call it from `disconnectCurrentDeviceInternal()`, `handleDeviceDisconnected()`, and `onCleared()`.
    - Wire `onRemoteKey` (`(RemoteKeyCode, RemoteDirection) -> Unit`) and `onReleaseActiveKey` in `AppNavGraph.kt`.
  - Verify: `./gradlew testDebugUnitTest assembleDebug`
  - Commit: `feat(remote): support START_LONG/END_LONG with FIFO ordering and stuck-key guard`

- [x] **Stage 2: Reusable `pressAndHoldKey` Modifier & Lifecycle Guard**
  - Files:
    - `app/src/main/java/com/hari/androidtvremote/ui/app/RemoteScreen.kt`
  - Tasks:
    - Add `internal fun Modifier.pressAndHoldKey(...)` using `pointerInput` + `awaitEachGesture` (`awaitFirstDown`, bounds tracking, `finally` cleanup, `Role.Button` accessibility).
    - Add `LifecycleEventEffect(Lifecycle.Event.ON_PAUSE)` and `DisposableEffect` calling `onReleaseActiveKey()`.
  - Verify: `./gradlew testDebugUnitTest assembleDebug`
  - Commit: `feat(remote): add pressAndHoldKey gesture modifier and lifecycle release guard`

- [ ] **Stage 3: D-Pad Polar Hit-Test & Unified Touchpad Native Long-Press**
  - Files:
    - `app/src/main/java/com/hari/androidtvremote/ui/app/RemoteScreen.kt`
  - Tasks:
    - Replace `GoogleTvDPad` overlapping `matchParentSize()` clickable sectors with a single polar-coordinate `pointerInput` sending `START_LONG` / `END_LONG` and keeping `activeZone` highlighted while held.
    - Wire D-Pad Center (`OK`) `Surface` with `pressAndHoldKey` for `KEYCODE_DPAD_CENTER`.
    - Unify `TouchpadPanel` into one `awaitEachGesture` loop: native `START_LONG` / `END_LONG` on locked swipe direction (replacing client-side `repeatJob`), stationary hold (`longPressTimeoutMillis`) for `KEYCODE_DPAD_CENTER`, and quick tap for `SHORT`.
  - Verify: `./gradlew testDebugUnitTest assembleDebug`
  - Commit: `feat(remote): add native long-press to D-Pad and Touchpad`

- [ ] **Stage 4: Wire Rockers, Control Deck, Media Strip, `PowerRow`, and TopAppBar Power**
  - Files:
    - `app/src/main/java/com/hari/androidtvremote/ui/app/RemoteScreen.kt`
    - `app/src/main/java/com/hari/androidtvremote/ui/app/HomeScreen.kt`
  - Tasks:
    - Update `RemoteVerticalRocker` (Volume Up/Down, Channel Up/Down) to use `pressAndHoldKey` and real press state (removing `delay(160)`).
    - Update `RemoteActionBubble` and `RemoteControlDeck` for `HOME`, `BACK`, `POWER`, `POWER_MINI`, and `MENU`.
    - Update `MediaButtonStrip` for `KEYCODE_MEDIA_REWIND` and `KEYCODE_MEDIA_FAST_FORWARD`.
    - Update `PowerRow` in `RemoteScreen.kt` and TopAppBar Power in `HomeScreen.kt` (guarding on `connectedDevice != null`, opening Discovery on tap if disconnected).
  - Verify: `./gradlew testDebugUnitTest assembleDebug`
  - Commit: `feat(remote): enable long-press on volume, channel, power, media, and nav buttons`

- [ ] **Stage 5: Unit Tests & Full Verification**
  - Files:
    - `app/src/test/java/com/hari/androidtvremote/RemoteKeyLongPressTest.kt`
  - Tasks:
    - Test `RemoteMessageManager.createKeyCommand` encoding for `START_LONG (1)`, `END_LONG (2)`, and `SHORT (3)`.
    - Test `activeLongPressKey` deduplication and `releaseActiveLongPress()` behavior.
    - Run `./gradlew testDebugUnitTest assembleDebug` and verify on a real Google TV (D-Pad hold scroll, OK hold context menu, Home hold dashboard, Power hold restart menu, Volume/Channel hold ramp, Rewind/FF hold scrub, mid-hold app-switch/drag-off cancellation).
  - Verify: `./gradlew testDebugUnitTest assembleDebug`
  - Commit: `test(remote): add unit tests for long-press protocol encoding and key state`

- [ ] **Stage 6 (Isolated for Upstream PR Flexibility): Premium Context-Matched Modern Haptics**
  - Files:
    - `app/src/main/java/com/hari/androidtvremote/ui/app/RemoteHaptics.kt`
    - `app/src/main/java/com/hari/androidtvremote/ui/app/RemoteScreen.kt`
    - `app/src/main/java/com/hari/androidtvremote/ui/app/HomeScreen.kt`
  - Tasks:
    - Implement `RemoteHaptics.kt` using `HapticFeedbackConstants` (`CLOCK_TICK`, `SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK`, `CONTEXT_CLICK`, `VIRTUAL_KEY`, `CONFIRM`, `LONG_PRESS`, `KEYBOARD_RELEASE`, `GESTURE_THRESHOLD_ACTIVATE`, `GESTURE_START`, `GESTURE_END`).
    - Wire press-down, hold-threshold (`longPressTimeoutMillis`), and post-hold release haptics across `RemoteScreen.kt` and `HomeScreen.kt` while keeping quick taps free of release double-buzz.
  - Verify: `./gradlew testDebugUnitTest assembleDebug`
  - Commit: `feat(haptics): add context-matched modern haptics for remote controls`
