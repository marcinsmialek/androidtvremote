# AGENTS.md

Guidelines for coding agents and contributors working in this repository.

## Tech Stack & Project Layout

- **Language & UI**: Kotlin + Jetpack Compose (`app/src/main/java/com/hari/androidtvremote/ui/app`)
- **Navigation**: Navigation Compose (`app/src/main/java/com/hari/androidtvremote/navigation/AppNavGraph.kt`)
- **Protocol Layer**: Java Android TV Remote v2 (`app/src/main/java/com/hari/androidtvremote/androidLib`)
  - `AndroidRemoteTv.java` → `RemoteSession.java` → `RemoteMessageManager.java` → `Remotemessage.java` (protobuf)
- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`, JVM toolchain 17

### Build & Test Commands

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Run both before every commit.

## Code Style & Engineering Principles

- **Minimal diffs**: Touch only the files and symbols required by the current stage. Do not refactor unrelated code.
- **No single-use abstractions**: Avoid one-off wrapper classes, redundant interfaces, or speculative generalization. Share logic only when multiple call sites genuinely use it (e.g., `Modifier.pressAndHoldKey`).
- **Idiomatic Jetpack Compose**: Keep composables readable and flat with shallow nesting. Drive visual press states from real pointer/gesture state rather than arbitrary `delay()` timers.
- **Threading & Protocol Ordering**:
  - Ordered key events (e.g., `START_LONG` followed by `END_LONG`) MUST execute on a FIFO single-parallelism dispatcher (`Dispatchers.IO.limitedParallelism(1)`) so rapid tap/release pairs are never reordered on the wire.
  - Any held key (`START_LONG`) MUST be released (`END_LONG`) in `finally`, lifecycle `ON_PAUSE`, composable `onDispose`, manual disconnect, and `ViewModel.onCleared()`.
  - Never queue `START_LONG` for delayed replay after an async socket reconnect.
- **Repository Hygiene**:
  - Never commit secrets or local config (`google-services.json`, `local.properties`, `*.jks`, `*.keystore`).
  - Never add monetization (ads, billing, paywalls).

## Atomic Commits & Progress Tracking

- **One atomic commit per stage** using Conventional Commits:
  - `feat(remote): ...`
  - `test(remote): ...`
  - `feat(haptics): ...`
- **Upstream PR cleanliness**: Keep haptics enhancements isolated in their own final stage/commit so core remote functionality can be submitted to upstream independently.
- **Track progress**: Update the stage checkboxes in `docs/plans/long-press-implementation-plan.md` as each stage is completed and verified.
