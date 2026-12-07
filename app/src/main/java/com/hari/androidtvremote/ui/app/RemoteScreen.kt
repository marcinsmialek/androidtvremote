package com.hari.androidtvremote.ui.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import kotlin.math.sin
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.KeyboardBackspace
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.PowerSettingsNew

import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.hari.androidtvremote.androidLib.remote.Remotemessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin


private data class RemoteMediaAction(
    val icon: ImageVector,
    val contentDescription: String,
    val keyCode: Remotemessage.RemoteKeyCode,
    val supportsLongPress: Boolean = false,
)


@Composable
fun RemoteScreen(
    modifier: Modifier = Modifier,
    activePadMode: RemotePadMode,
    defaultPadMode: RemotePadMode,
    sessionState: TvRemoteUiState,
    remoteShelfMode: RemoteShelfMode,
    quickApps: List<RemoteShortcutApp>,
    hapticsEnabled: Boolean,
    onRequireConnection: () -> Unit,
    onCyclePadMode: () -> Unit,
    onQuickApp: (String) -> Unit,
    onRemoteKey: (Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection) -> Unit,
    onReleaseActiveKey: () -> Unit = {},
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit,
    onKeyboardText: (String) -> Unit,
    onKeyboardBackspace: (Int) -> Unit,
    onKeyboardEnter: () -> Unit,
    onToggleVoice: () -> Unit,
) {
    val context = LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current
    val isConnected = sessionState.connectedDevice != null
    val hapticsActive = hapticsEnabled && isConnected
    val primaryPadMode = defaultPadMode.primaryMode()
    val isNumberPadVisible = activePadMode == RemotePadMode.NumberPad

    fun triggerPressHaptic(key: Remotemessage.RemoteKeyCode) {
        val haptic = when {
            !isConnected -> RemoteHaptic.Reject
            key == Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_MUTE -> {
                if (sessionState.isMuted) RemoteHaptic.ToggleOff else RemoteHaptic.ToggleOn
            }
            else -> key.pressHaptic()
        }
        view.performRemoteHaptic(haptic, hapticsEnabled)
    }

    val wrappedOnRemoteKey: (Remotemessage.RemoteKeyCode) -> Unit = { key ->
        triggerPressHaptic(key)
        onRemoteKey(key, Remotemessage.RemoteDirection.SHORT)
    }

    val wrappedOnRemoteKeyDir: (Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection) -> Unit = { key, direction ->
        if (direction != Remotemessage.RemoteDirection.END_LONG) {
            triggerPressHaptic(key)
        }
        onRemoteKey(key, direction)
    }

    val wrappedOnVolumeUp: () -> Unit = {
        view.performRemoteHaptic(if (isConnected) RemoteHaptic.RockerStep else RemoteHaptic.Reject, hapticsEnabled)
        onVolumeUp()
    }

    val wrappedOnVolumeDown: () -> Unit = {
        view.performRemoteHaptic(if (isConnected) RemoteHaptic.RockerStep else RemoteHaptic.Reject, hapticsEnabled)
        onVolumeDown()
    }

    val wrappedOnQuickApp: (String) -> Unit = { appId ->
        view.performRemoteHaptic(if (isConnected) RemoteHaptic.SystemButton else RemoteHaptic.Reject, hapticsEnabled)
        onQuickApp(appId)
    }

    val wrappedOnCyclePadMode: () -> Unit = {
        val nextIsAlt = activePadMode == RemotePadMode.DPad
        view.performRemoteHaptic(
            if (nextIsAlt) RemoteHaptic.ToggleOn else RemoteHaptic.ToggleOff,
            hapticsEnabled
        )
        onCyclePadMode()
    }

    val wrappedOnToggleVoice: () -> Unit = {
        view.performRemoteHaptic(
            when {
                !isConnected -> RemoteHaptic.Reject
                sessionState.isVoiceActive -> RemoteHaptic.GestureEnd
                else -> RemoteHaptic.GestureStart
            },
            hapticsEnabled
        )
        onToggleVoice()
    }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) wrappedOnToggleVoice()
    }

    val mediaActions = remember {
        listOf(
            RemoteMediaAction(
                icon = Icons.Filled.FastRewind,
                contentDescription = "Rewind",
                keyCode = Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_REWIND,
                supportsLongPress = true
            ),
            RemoteMediaAction(
                icon = Icons.Filled.PlayArrow,
                contentDescription = "Play or pause",
                keyCode = Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_PLAY_PAUSE,
                supportsLongPress = false
            ),
            RemoteMediaAction(
                icon = Icons.Filled.FastForward,
                contentDescription = "Fast forward",
                keyCode = Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_FAST_FORWARD,
                supportsLongPress = true
            ),
            RemoteMediaAction(
                icon = Icons.Filled.Stop,
                contentDescription = "Stop",
                keyCode = Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_STOP,
                supportsLongPress = false
            )
        )
    }
    var showKeyboardDialog by rememberSaveable { mutableStateOf(false) }

    fun handleKeyboardOpen() {
        if (isConnected) {
            showKeyboardDialog = true
        } else {
            onRequireConnection()
        }
    }

    val currentOnReleaseActiveKey by rememberUpdatedState(onReleaseActiveKey)
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        currentOnReleaseActiveKey()
    }
    DisposableEffect(Unit) {
        onDispose {
            currentOnReleaseActiveKey()
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val hasTopStrip = remoteShelfMode != RemoteShelfMode.None
        val horizontalPadding = when {
            maxWidth < 360.dp -> 10.dp
            maxWidth < 420.dp -> 14.dp
            else -> 20.dp
        }
        val verticalGap = when {
            maxHeight < 620.dp -> 8.dp
            maxHeight < 760.dp -> 12.dp
            else -> 16.dp
        }
        val shelfButtonSize = when {
            maxWidth < 360.dp -> 52.dp
            maxWidth < 420.dp -> 58.dp
            else -> 64.dp
        }
        val actionIconSize = when {
            maxWidth < 360.dp -> 22.dp
            maxWidth < 420.dp -> 24.dp
            else -> 28.dp
        }
        val controlSpacing = when {
            maxWidth < 360.dp -> 8.dp
            maxWidth < 420.dp -> 10.dp
            else -> 12.dp
        }
        val rockerWidth = when {
            maxWidth < 360.dp -> 56.dp
            maxWidth < 420.dp -> 62.dp
            else -> 68.dp
        }
        val rockerHeight = when {
            maxHeight < 620.dp -> 156.dp
            maxHeight < 760.dp -> 170.dp
            else -> 184.dp
        }
        val padStageHeight = minOf(
            maxWidth - (horizontalPadding * 2),
            if (hasTopStrip) maxHeight * 0.44f else maxHeight * 0.52f,
            352.dp
        ).coerceAtLeast(350.dp)

        // Load custom remote layout configuration
        val layoutConfig by remember(context) { RemoteLayoutDataStore.layoutConfigFlow(context) }
            .collectAsStateWithLifecycle(initialValue = RemoteLayoutConfig.default)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(verticalGap)
        ) {
            for (section in layoutConfig.sectionOrder) {
                when (section) {
                    RemoteLayoutConfig.SECTION_POWER -> {
                        PowerRow(
                            onPressStart = {
                                wrappedOnRemoteKeyDir(
                                    Remotemessage.RemoteKeyCode.KEYCODE_POWER,
                                    Remotemessage.RemoteDirection.START_LONG
                                )
                            },
                            onHoldThreshold = {
                                view.performRemoteHaptic(RemoteHaptic.LongPressThreshold, hapticsActive)
                            },
                            onReleaseAfterHold = {
                                view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsActive)
                            },
                            onPressEnd = {
                                wrappedOnRemoteKeyDir(
                                    Remotemessage.RemoteKeyCode.KEYCODE_POWER,
                                    Remotemessage.RemoteDirection.END_LONG
                                )
                            },
                            onAccessibilityClick = {
                                wrappedOnRemoteKeyDir(
                                    Remotemessage.RemoteKeyCode.KEYCODE_POWER,
                                    Remotemessage.RemoteDirection.SHORT
                                )
                            },
                            actionIconSize = actionIconSize
                        )
                    }
                    RemoteLayoutConfig.SECTION_TOP_STRIP -> {
                        when (remoteShelfMode) {
                            RemoteShelfMode.Applications -> AppShortcutStrip(
                                quickApps = quickApps,
                                onQuickApp = wrappedOnQuickApp,
                                shortcutSize = shelfButtonSize
                            )

                            RemoteShelfMode.MediaButtons -> MediaButtonStrip(
                                actions = mediaActions,
                                buttonSize = shelfButtonSize,
                                hapticsEnabled = hapticsActive,
                                onKey = wrappedOnRemoteKeyDir
                            )

                            RemoteShelfMode.None -> Unit
                        }
                    }
                    RemoteLayoutConfig.SECTION_DPAD_STAGE -> {
                        Spacer(modifier = Modifier.height(6.dp))
                        RemotePadStage(
                            activePadMode = activePadMode,
                            stageHeight = padStageHeight,
                            isConnected = isConnected,
                            hapticsEnabled = hapticsActive,
                            onAction = onRemoteKey
                        )
//                        RemotePageIndicator(
//                            isSecondarySelected = isNumberPadVisible
//                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    RemoteLayoutConfig.SECTION_CONTROL_DECK -> {

                        Box(modifier = Modifier.weight(1f)) {
                            RemoteControlDeck(
                                isVoiceActive = sessionState.isVoiceActive,
                                isMuted = sessionState.isMuted,
                                volumeLevel = sessionState.volumeLevel,
                                volumeFraction = sessionState.volumeFraction,
                                isNumberPadVisible = isNumberPadVisible,
                                primaryPadMode = primaryPadMode,
                                rockerWidth = rockerWidth,
                                controlSpacing = controlSpacing,
                                actionIconSize = actionIconSize,
                                onKeyboard = ::handleKeyboardOpen,
                                onHome = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_HOME) },
                                onSwitchPad = wrappedOnCyclePadMode,
                                onMute = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_MUTE) },
                                onVoice = {
                                    if (hasMicPermission) {
                                        wrappedOnToggleVoice()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                onBack = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_BACK) },
                                onVolumeDown = wrappedOnVolumeDown,
                                onVolumeUp = wrappedOnVolumeUp,
                                onChannelUp = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_UP) },
                                onChannelDown = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_DOWN) },
                                onRecentApps = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_APP_SWITCH) },
                                onPlayPause = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_PLAY_PAUSE) },
                                onPowerMini = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_POWER) },
                                onMenu = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_MENU) },
                                onPower = { wrappedOnRemoteKey(Remotemessage.RemoteKeyCode.KEYCODE_POWER) },
                                onRemoteKey = wrappedOnRemoteKeyDir,
                                hapticsEnabled = hapticsActive,
                                layoutConfig = layoutConfig
                            )
                        }
                    }
                }
            }
        }
    }

    if (showKeyboardDialog) {
        KeyboardDialog(
            onDismiss = { showKeyboardDialog = false },
            onInsertText = onKeyboardText,
            onBackspace = { onKeyboardBackspace(1) },
            onEnter = {
                view.performRemoteHaptic(RemoteHaptic.Confirm, hapticsActive)
                onKeyboardEnter()
            }
        )
    }
}

@Composable
private fun AppShortcutStrip(
    quickApps: List<RemoteShortcutApp>,
    onQuickApp: (String) -> Unit,
    shortcutSize: Dp,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        quickApps.forEach { app ->
            FilledTonalButton(
                onClick = { onQuickApp(app.intentUri ?: app.launchName) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(shortcutSize * 0.6f)
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MediaButtonStrip(
    actions: List<RemoteMediaAction>,
    buttonSize: Dp,
    hapticsEnabled: Boolean,
    onKey: (Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection) -> Unit,
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        actions.forEach { action ->
            if (action.supportsLongPress) {
                var pressed by remember { mutableStateOf(false) }
                val pressScale by animateFloatAsState(
                    targetValue = if (pressed) 0.94f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 600f),
                    label = "mediaPressScale"
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(buttonSize)
                        .scale(pressScale)
                        .clip(RoundedCornerShape(20.dp))
                        .pressAndHoldKey(
                            contentDescription = action.contentDescription,
                            holdRepeatIntervalMs = 140L,
                            onPressedChange = { pressed = it },
                            onPressStart = {
                                onKey(action.keyCode, Remotemessage.RemoteDirection.START_LONG)
                            },
                            onHoldThreshold = {
                                view.performHoldRepeatTick(hapticsEnabled)
                            },
                            onReleaseAfterHold = {
                                view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsEnabled)
                            },
                            onPressEnd = {
                                onKey(action.keyCode, Remotemessage.RemoteDirection.END_LONG)
                            },
                            onAccessibilityClick = {
                                onKey(action.keyCode, Remotemessage.RemoteDirection.SHORT)
                            }
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = action.icon,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            contentDescription = null
                        )
                    }
                }
            } else {
                FilledTonalButton(
                    onClick = { onKey(action.keyCode, Remotemessage.RemoteDirection.SHORT) },
                    modifier = Modifier
                        .weight(1f)
                        .height(buttonSize),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = action.icon,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        contentDescription = action.contentDescription
                    )
                }
            }
        }
    }
}

@Composable
private fun RemotePadStage(
    activePadMode: RemotePadMode,
    stageHeight: Dp,
    isConnected: Boolean,
    hapticsEnabled: Boolean,
    onAction: (Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection) -> Unit,
) {
    val view = androidx.compose.ui.platform.LocalView.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(stageHeight),
        contentAlignment = Alignment.Center
    ) {
        val basePadSize = minOf(maxWidth, stageHeight)
        val widePadWidth = minOf(maxWidth, (basePadSize * 1.08f).coerceAtLeast(basePadSize))

        AnimatedContent(targetState = activePadMode, label = "remotePad") { mode ->
            when (mode) {
                RemotePadMode.DPad -> GoogleTvDPad(
                    size = basePadSize,
                    hapticsEnabled = hapticsEnabled,
                    onAction = onAction
                )

                RemotePadMode.Touchpad -> TouchpadPanel(
                    width = widePadWidth,
                    height = basePadSize,
                    isConnected = isConnected,
                    hapticsEnabled = hapticsEnabled,
                    onAction = onAction
                )

                RemotePadMode.NumberPad -> NumberPadPanel(
                    width = widePadWidth,
                    onAction = { key ->
                        view.performRemoteHaptic(RemoteHaptic.SystemButton, hapticsEnabled)
                        onAction(key, Remotemessage.RemoteDirection.SHORT)
                    }
                )
            }
        }
    }
}

@Composable
private fun RemotePageIndicator(
    isSecondarySelected: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(2) { index ->
            val isSelected = if (index == 0) !isSecondarySelected else isSecondarySelected
            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(if (isSelected) 12.dp else 10.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                        }
                    )
            )
        }
    }
}

@Composable
private fun RemoteControlDeck(
    isVoiceActive: Boolean,
    isMuted: Boolean = false,
    volumeLevel: Int? = null,
    volumeFraction: Float = 0.5f,
    isNumberPadVisible: Boolean,
    primaryPadMode: RemotePadMode,
    rockerWidth: Dp,
    controlSpacing: Dp,
    actionIconSize: Dp,
    onKeyboard: () -> Unit,
    onHome: () -> Unit,
    onSwitchPad: () -> Unit,
    onMute: () -> Unit,
    onVoice: () -> Unit,
    onBack: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onChannelUp: () -> Unit,
    onChannelDown: () -> Unit,
    onRecentApps: () -> Unit,
    onPlayPause: () -> Unit,
    onPowerMini: () -> Unit,
    onMenu: () -> Unit,
    onPower: () -> Unit,
    onRemoteKey: (Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection) -> Unit,
    hapticsEnabled: Boolean,
    layoutConfig: RemoteLayoutConfig
) {
    val view = androidx.compose.ui.platform.LocalView.current
    val currentFraction = volumeFraction.takeIf { it > 0f }
        ?: (((volumeLevel ?: 50) / 100f).coerceIn(0f, 1f))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        horizontalArrangement = Arrangement.spacedBy(controlSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Render Left Rocker ────────────────────────────────────────────────
        when (layoutConfig.leftRocker) {
            RemoteLayoutConfig.ROCKER_VOLUME -> {
                RemoteVerticalRocker(
                    modifier = Modifier.width(rockerWidth).fillMaxHeight(),
                    label = "VOL",
                    fluidLevel = currentFraction,
                    isMuted = isMuted,
                    topIcon = Icons.Filled.Add,
                    bottomIcon = Icons.Filled.Remove,
                    iconSize = actionIconSize,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    topKey = Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_UP,
                    bottomKey = Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_DOWN,
                    hapticsEnabled = hapticsEnabled,
                    onKey = onRemoteKey
                )
            }
            RemoteLayoutConfig.ROCKER_CHANNEL -> {
                RemoteVerticalRocker(
                    modifier = Modifier.width(rockerWidth).fillMaxHeight(),
                    label = "CH",
                    topIcon = Icons.Filled.KeyboardArrowUp,
                    bottomIcon = Icons.Filled.KeyboardArrowDown,
                    iconSize = actionIconSize,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    topKey = Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_UP,
                    bottomKey = Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_DOWN,
                    hapticsEnabled = hapticsEnabled,
                    onKey = onRemoteKey
                )
            }
        }

        // ── Render Middle button grid ─────────────────────────────────────────
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(controlSpacing)
        ) {
            val buttonRows = layoutConfig.gridButtons.chunked(3)
            buttonRows.forEach { rowButtons ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(controlSpacing)
                ) {
                    rowButtons.forEach { btn ->
                        when (btn) {
                            RemoteLayoutConfig.BUTTON_KEYBOARD -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Filled.Keyboard,
                                    contentDescription = "Keyboard",
                                    onClick = onKeyboard,
                                    iconSize = actionIconSize
                                )
                            }
                            RemoteLayoutConfig.BUTTON_HOME -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Filled.Home,
                                    contentDescription = "Home",
                                    onClick = onHome,
                                    onPressStart = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_HOME,
                                            Remotemessage.RemoteDirection.START_LONG
                                        )
                                    },
                                    onHoldThreshold = {
                                        view.performRemoteHaptic(RemoteHaptic.LongPressThreshold, hapticsEnabled)
                                    },
                                    onReleaseAfterHold = {
                                        view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsEnabled)
                                    },
                                    onPressEnd = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_HOME,
                                            Remotemessage.RemoteDirection.END_LONG
                                        )
                                    },
                                    iconSize = actionIconSize,
                                    bubbleShape = RoundedCornerShape(18.dp),
                                )
                            }
                            RemoteLayoutConfig.BUTTON_SWITCH_PAD -> {
                                val currentPadMode = if (isNumberPadVisible) RemotePadMode.NumberPad else primaryPadMode
                                RemoteSwitcherBubble(
                                    modifier = Modifier.weight(1f),
                                    activePadMode = currentPadMode,
                                    onClick = onSwitchPad,
                                    iconSize = actionIconSize
                                )
                            }
                            RemoteLayoutConfig.BUTTON_MUTE -> {
                                val muteIcon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = muteIcon,
                                    contentDescription = if (isMuted) "Unmute" else "Mute",
                                    onClick = onMute,
                                    emphasized = isMuted,
                                    iconSize = actionIconSize
                                )
                            }
                            RemoteLayoutConfig.BUTTON_VOICE -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Filled.Mic,
                                    contentDescription = if (isVoiceActive) "Stop voice search" else "Voice search",
                                    onClick = onVoice,
                                    emphasized = isVoiceActive,
                                    iconSize = actionIconSize,
                                )
                            }
                            RemoteLayoutConfig.BUTTON_BACK -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.AutoMirrored.Filled.KeyboardBackspace,
                                    contentDescription = "Back",
                                    onClick = onBack,
                                    onPressStart = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_BACK,
                                            Remotemessage.RemoteDirection.START_LONG
                                        )
                                    },
                                    onHoldThreshold = {
                                        view.performRemoteHaptic(RemoteHaptic.LongPressThreshold, hapticsEnabled)
                                    },
                                    onReleaseAfterHold = {
                                        view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsEnabled)
                                    },
                                    onPressEnd = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_BACK,
                                            Remotemessage.RemoteDirection.END_LONG
                                        )
                                    },
                                    iconSize = actionIconSize,
                                    bubbleShape = CircleShape,
                                )
                            }
                            RemoteLayoutConfig.BUTTON_RECENT_APPS -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Filled.Dashboard,
                                    contentDescription = "Recent Apps",
                                    onClick = onRecentApps,
                                    iconSize = actionIconSize
                                )
                            }
                            RemoteLayoutConfig.BUTTON_PLAY_PAUSE -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Filled.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    onClick = onPlayPause,
                                    iconSize = actionIconSize
                                )
                            }
                            RemoteLayoutConfig.BUTTON_POWER -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Filled.PowerSettingsNew,
                                    contentDescription = "Power",
                                    onClick = onPower,
                                    onPressStart = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_POWER,
                                            Remotemessage.RemoteDirection.START_LONG
                                        )
                                    },
                                    onHoldThreshold = {
                                        view.performRemoteHaptic(RemoteHaptic.LongPressThreshold, hapticsEnabled)
                                    },
                                    onReleaseAfterHold = {
                                        view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsEnabled)
                                    },
                                    onPressEnd = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_POWER,
                                            Remotemessage.RemoteDirection.END_LONG
                                        )
                                    },
                                    iconSize = actionIconSize
                                )
                            }
                            RemoteLayoutConfig.BUTTON_MENU -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Filled.Menu,
                                    contentDescription = "Menu",
                                    onClick = onMenu,
                                    onPressStart = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_MENU,
                                            Remotemessage.RemoteDirection.START_LONG
                                        )
                                    },
                                    onHoldThreshold = {
                                        view.performRemoteHaptic(RemoteHaptic.LongPressThreshold, hapticsEnabled)
                                    },
                                    onReleaseAfterHold = {
                                        view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsEnabled)
                                    },
                                    onPressEnd = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_MENU,
                                            Remotemessage.RemoteDirection.END_LONG
                                        )
                                    },
                                    iconSize = actionIconSize
                                )
                            }
                            RemoteLayoutConfig.BUTTON_POWER_MINI -> {
                                RemoteActionBubble(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Filled.PowerSettingsNew,
                                    contentDescription = "Power",
                                    onClick = onPowerMini,
                                    onPressStart = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_POWER,
                                            Remotemessage.RemoteDirection.START_LONG
                                        )
                                    },
                                    onHoldThreshold = {
                                        view.performRemoteHaptic(RemoteHaptic.LongPressThreshold, hapticsEnabled)
                                    },
                                    onReleaseAfterHold = {
                                        view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsEnabled)
                                    },
                                    onPressEnd = {
                                        onRemoteKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_POWER,
                                            Remotemessage.RemoteDirection.END_LONG
                                        )
                                    },
                                    iconSize = actionIconSize
                                )
                            }
                        }
                    }
                    if (rowButtons.size < 3) {
                        repeat(3 - rowButtons.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // ── Render Right Rocker ───────────────────────────────────────────────
        when (layoutConfig.rightRocker) {
            RemoteLayoutConfig.ROCKER_VOLUME -> {
                RemoteVerticalRocker(
                    modifier = Modifier.width(rockerWidth).fillMaxHeight(),
                    label = "VOL",
                    fluidLevel = currentFraction,
                    isMuted = isMuted,
                    topIcon = Icons.Filled.Add,
                    bottomIcon = Icons.Filled.Remove,
                    iconSize = actionIconSize,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    topKey = Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_UP,
                    bottomKey = Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_DOWN,
                    hapticsEnabled = hapticsEnabled,
                    onKey = onRemoteKey
                )
            }
            RemoteLayoutConfig.ROCKER_CHANNEL -> {
                RemoteVerticalRocker(
                    modifier = Modifier.width(rockerWidth).fillMaxHeight(),
                    label = "CH",
                    topIcon = Icons.Filled.KeyboardArrowUp,
                    bottomIcon = Icons.Filled.KeyboardArrowDown,
                    iconSize = actionIconSize,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    topKey = Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_UP,
                    bottomKey = Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_DOWN,
                    hapticsEnabled = hapticsEnabled,
                    onKey = onRemoteKey
                )
            }
        }
    }
}

@Composable
private fun FluidWaterCanvas(
    modifier: Modifier = Modifier,
    fillFraction: Float,
    primaryColor: Color = MaterialTheme.colorScheme.primaryContainer,
    secondaryColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    isMuted: Boolean = false
) {
    val animatedFill by animateFloatAsState(
        targetValue = if (isMuted) 0f else fillFraction.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 350f),
        label = "waterFillLevel"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "waterWave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        if (width <= 0f || height <= 0f) return@Canvas

        val baseWaterY = height * (1f - animatedFill)
        val waveAmplitude = (6.dp.toPx() * (if (animatedFill > 0.05f && animatedFill < 0.95f) 1f else 0.3f))

        // Secondary Wave (Back Layer)
        val wave2Path = Path().apply {
            moveTo(0f, height)
            lineTo(0f, baseWaterY)
            var x = 0f
            while (x <= width) {
                val relativeX = x / width
                val y = baseWaterY + (sin((relativeX * 2f * Math.PI.toFloat()) - phase + 1.2f) * (waveAmplitude * 0.7f))
                lineTo(x, y)
                x += 4f
            }
            lineTo(width, height)
            close()
        }

        // Primary Wave (Front Layer)
        val wave1Path = Path().apply {
            moveTo(0f, height)
            lineTo(0f, baseWaterY)
            var x = 0f
            while (x <= width) {
                val relativeX = x / width
                val y = baseWaterY + (sin((relativeX * 2f * Math.PI.toFloat()) + phase) * waveAmplitude)
                lineTo(x, y)
                x += 4f
            }
            lineTo(width, height)
            close()
        }

        drawPath(
            path = wave2Path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    secondaryColor.copy(alpha = 0.40f),
                    primaryColor.copy(alpha = 0.55f)
                ),
                startY = (baseWaterY - waveAmplitude).coerceAtLeast(0f),
                endY = height
            )
        )

        drawPath(
            path = wave1Path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.65f),
                    primaryColor.copy(alpha = 0.90f)
                ),
                startY = (baseWaterY - waveAmplitude).coerceAtLeast(0f),
                endY = height
            )
        )
    }
}

@Composable
private fun RemoteVerticalRocker(
    modifier: Modifier = Modifier,
    label: String,
    centerText: String? = null,
    fluidLevel: Float? = null,
    isMuted: Boolean = false,
    topIcon: ImageVector,
    bottomIcon: ImageVector,
    iconSize: Dp,
    contentColor: Color,
    topKey: Remotemessage.RemoteKeyCode,
    bottomKey: Remotemessage.RemoteKeyCode,
    hapticsEnabled: Boolean,
    onKey: (Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection) -> Unit,
) {
    val view = androidx.compose.ui.platform.LocalView.current
    var topPressed by remember { mutableStateOf(false) }
    var bottomPressed by remember { mutableStateOf(false) }
    val topScale by animateFloatAsState(
        targetValue = if (topPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 600f),
        label = "rockerTopScale"
    )
    val bottomScale by animateFloatAsState(
        targetValue = if (bottomPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 600f),
        label = "rockerBottomScale"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(30.dp)
            )
    ) {
        if (fluidLevel != null) {
            FluidWaterCanvas(
                fillFraction = fluidLevel,
                isMuted = isMuted
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .scale(topScale)
                    .pressAndHoldKey(
                        contentDescription = "$label up",
                        holdRepeatIntervalMs = 170L,
                        onPressedChange = { topPressed = it },
                        onPressStart = {
                            onKey(topKey, Remotemessage.RemoteDirection.START_LONG)
                        },
                        onHoldThreshold = {
                            view.performHoldRepeatTick(hapticsEnabled)
                        },
                        onReleaseAfterHold = {
                            view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsEnabled)
                        },
                        onPressEnd = {
                            onKey(topKey, Remotemessage.RemoteDirection.END_LONG)
                        },
                        onAccessibilityClick = {
                            onKey(topKey, Remotemessage.RemoteDirection.SHORT)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = topIcon,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = if (fluidLevel != null) MaterialTheme.colorScheme.onSurface else contentColor
                )
            }
            if (centerText != null) {
                Text(
                    text = centerText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = contentColor
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .scale(bottomScale)
                    .pressAndHoldKey(
                        contentDescription = "$label down",
                        holdRepeatIntervalMs = 170L,
                        onPressedChange = { bottomPressed = it },
                        onPressStart = {
                            onKey(bottomKey, Remotemessage.RemoteDirection.START_LONG)
                        },
                        onHoldThreshold = {
                            view.performHoldRepeatTick(hapticsEnabled)
                        },
                        onReleaseAfterHold = {
                            view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, hapticsEnabled)
                        },
                        onPressEnd = {
                            onKey(bottomKey, Remotemessage.RemoteDirection.END_LONG)
                        },
                        onAccessibilityClick = {
                            onKey(bottomKey, Remotemessage.RemoteDirection.SHORT)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = bottomIcon,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = if (fluidLevel != null) MaterialTheme.colorScheme.onSurface else contentColor
                )
            }
        }
    }
}


@Composable
private fun RemoteActionBubble(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    onPressStart: (() -> Unit)? = null,
    onHoldThreshold: (() -> Unit)? = null,
    onReleaseAfterHold: (() -> Unit)? = null,
    onPressEnd: (() -> Unit)? = null,
    emphasized: Boolean = false,
    iconSize: Dp,
    // Optional overrides — callers use these for shape-contrast and color-hierarchy
    bubbleShape: androidx.compose.ui.graphics.Shape = CircleShape,
    bubbleColor: Color? = null,
    iconTint: Color? = null,
) {
    val scope = rememberCoroutineScope()
    var pressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 600f),
        label = "bubblePressScale"
    )

    val resolvedContainerColor = bubbleColor ?: if (emphasized) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val resolvedIconTint = iconTint ?: if (emphasized) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    if (onPressStart != null && onPressEnd != null) {
        Surface(
            modifier = modifier
                .aspectRatio(1f)
                .scale(pressScale)
                .clip(bubbleShape)
                .pressAndHoldKey(
                    contentDescription = contentDescription,
                    onPressedChange = { pressed = it },
                    onPressStart = onPressStart,
                    onHoldThreshold = onHoldThreshold,
                    onReleaseAfterHold = onReleaseAfterHold,
                    onPressEnd = onPressEnd,
                    onAccessibilityClick = onClick
                ),
            shape = bubbleShape,
            color = resolvedContainerColor
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = resolvedIconTint
                )
            }
        }
    } else {
        FilledTonalIconButton(
            modifier = modifier
                .aspectRatio(1f)
                .scale(pressScale),
            onClick = {
                pressed = true
                onClick()
                scope.launch {
                    delay(160)
                    pressed = false
                }
            },
            shape = bubbleShape,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = resolvedContainerColor
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize),
                tint = resolvedIconTint
            )
        }
    }
}


@Composable
private fun RemoteSwitcherBubble(
    modifier: Modifier = Modifier,
    activePadMode: RemotePadMode,
    onClick: () -> Unit,
    iconSize: Dp,
) {
    // Show the target mode icon (the mode the user will switch TO):
    // - When DPad is showing -> show Touchpad icon
    // - When Touchpad is showing -> show DPad icon
    val targetMode = when (activePadMode) {
        RemotePadMode.DPad -> RemotePadMode.Touchpad
        RemotePadMode.Touchpad -> RemotePadMode.DPad
        else -> RemotePadMode.Touchpad
    }
    val isAlternative = activePadMode == RemotePadMode.Touchpad

    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.aspectRatio(1f),
        shape = CircleShape,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (isAlternative) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            contentColor = if (isAlternative) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = targetMode.icon,
                contentDescription = "Switch to ${targetMode.label}",
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun KeyboardDialog(
    onDismiss: () -> Unit,
    onInsertText: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("TV Keyboard") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    val previous = text
                    text = it
                    when {
                        it.length > previous.length && it.startsWith(previous) -> {
                            onInsertText(it.removePrefix(previous))
                        }
                        it.length < previous.length && previous.startsWith(it) -> {
                            repeat(previous.length - it.length) { onBackspace() }
                        }
                        else -> {
                            val commonPrefix = previous.commonPrefixWith(it).length
                            val removedCount = previous.length - commonPrefix
                            repeat(removedCount.coerceAtLeast(0)) { onBackspace() }
                            val inserted = it.substring(commonPrefix)
                            if (inserted.isNotEmpty()) {
                                onInsertText(inserted)
                            }
                        }
                    }
                },
                placeholder = { Text("Type for your TV") },
                minLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onEnter()
                    }
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = onEnter,
                enabled = true
            ) {
                Text("Enter")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun GoogleTvDPad(
    size: Dp,
    hapticsEnabled: Boolean,
    onAction: (Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection) -> Unit,
) {
    val view = androidx.compose.ui.platform.LocalView.current
    val coroutineScope = rememberCoroutineScope()
    val currentOnAction by rememberUpdatedState(onAction)
    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    var activeZone by remember { mutableStateOf<DPadZone?>(null) }
    val padScale by animateFloatAsState(
        targetValue = if (activeZone != null) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "dpadScale"
    )
    val separatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    val edgeOffset = if (size < 260.dp) 20.dp else 28.dp
    val sideOffset = if (size < 260.dp) 18.dp else 26.dp
    val edgeBubbleSize = if (size < 260.dp) 30.dp else 34.dp

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(padScale),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.matchParentSize(),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                shadowElevation = 16.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surfaceContainer
                                )
                            )
                        )
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val zone = resolveRingZone(
                                    down.position,
                                    this.size.width.toFloat(),
                                    this.size.height.toFloat()
                                ) ?: return@awaitEachGesture
                                down.consume()
                                activeZone = zone
                                view.performRemoteHaptic(RemoteHaptic.DpadDirection, currentHapticsEnabled)
                                currentOnAction(zone.keyCode, Remotemessage.RemoteDirection.START_LONG)
                                var holdCrossed = false
                                val holdJob = coroutineScope.launch {
                                    delay(viewConfiguration.longPressTimeoutMillis)
                                    holdCrossed = true
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                        while (true) {
                                            view.performHoldRepeatTick(currentHapticsEnabled)
                                            delay(140L)
                                        }
                                    } else {
                                        view.performHoldRepeatTick(currentHapticsEnabled)
                                    }
                                }
                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed || change.isConsumed) {
                                            change.consume()
                                            break
                                        }
                                        val currentZone = resolveRingZone(
                                            change.position,
                                            this.size.width.toFloat(),
                                            this.size.height.toFloat()
                                        )
                                        if (currentZone != zone) {
                                            break
                                        }
                                        change.consume()
                                    }
                                } finally {
                                    holdJob.cancel()
                                    if (holdCrossed) {
                                        view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, currentHapticsEnabled)
                                    }
                                    if (activeZone == zone) {
                                        activeZone = null
                                    }
                                    currentOnAction(zone.keyCode, Remotemessage.RemoteDirection.END_LONG)
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val outerRadius = size.value / 2f
                        val innerRadius = outerRadius * 0.40f
                        listOf(45f, 135f, 225f, 315f).forEach { angle ->
                            val radians = Math.toRadians(angle.toDouble()).toFloat()
                            val start = Offset(
                                x = center.x + cos(radians) * innerRadius,
                                y = center.y + sin(radians) * innerRadius
                            )
                            val end = Offset(
                                x = center.x + cos(radians) * outerRadius,
                                y = center.y + sin(radians) * outerRadius
                            )
                            drawLine(
                                color = separatorColor,
                                start = start,
                                end = end,
                                strokeWidth = 3f
                            )
                        }
                    }

                    DirectionalZone(
                        modifier = Modifier.matchParentSize(),
                        zone = DPadZone.Up,
                        activeZone = activeZone,
                        icon = {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Up")
                        },
                        iconAlignment = Alignment.TopCenter,
                        iconOffsetY = edgeOffset,
                        bubbleSize = edgeBubbleSize
                    )
                    DirectionalZone(
                        modifier = Modifier.matchParentSize(),
                        zone = DPadZone.Right,
                        activeZone = activeZone,
                        icon = {
                            Icon(
                                Icons.Filled.KeyboardArrowRight,
                                contentDescription = "Right"
                            )
                        },
                        iconAlignment = Alignment.CenterEnd,
                        iconOffsetX = sideOffset * -1f,
                        bubbleSize = edgeBubbleSize
                    )
                    DirectionalZone(
                        modifier = Modifier.matchParentSize(),
                        zone = DPadZone.Down,
                        activeZone = activeZone,
                        icon = {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Down")
                        },
                        iconAlignment = Alignment.BottomCenter,
                        iconOffsetY = edgeOffset * -1f,
                        bubbleSize = edgeBubbleSize
                    )
                    DirectionalZone(
                        modifier = Modifier.matchParentSize(),
                        zone = DPadZone.Left,
                        activeZone = activeZone,
                        icon = {
                            Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Left")
                        },
                        iconAlignment = Alignment.CenterStart,
                        iconOffsetX = sideOffset,
                        bubbleSize = edgeBubbleSize
                    )
                }
            }

            val centerPressed = activeZone == DPadZone.Center
            val centerScale by animateFloatAsState(
                targetValue = if (centerPressed) 0.96f else 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 560f),
                label = "centerScale"
            )
            Surface(
                modifier = Modifier
                    .size(size * 0.41f)
                    .scale(centerScale)
                    .clip(CircleShape)
                    .pressAndHoldKey(
                        contentDescription = "OK",
                        onPressedChange = { pressed ->
                            activeZone = if (pressed) {
                                DPadZone.Center
                            } else if (activeZone == DPadZone.Center) {
                                null
                            } else {
                                activeZone
                            }
                        },
                        onPressStart = {
                            view.performRemoteHaptic(RemoteHaptic.Confirm, currentHapticsEnabled)
                            currentOnAction(
                                Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
                                Remotemessage.RemoteDirection.START_LONG
                            )
                        },
                        onHoldThreshold = {
                            view.performRemoteHaptic(RemoteHaptic.LongPressThreshold, currentHapticsEnabled)
                        },
                        onReleaseAfterHold = {
                            view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, currentHapticsEnabled)
                        },
                        onPressEnd = {
                            currentOnAction(
                                Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
                                Remotemessage.RemoteDirection.END_LONG
                            )
                        },
                        onAccessibilityClick = {
                            view.performRemoteHaptic(RemoteHaptic.Confirm, currentHapticsEnabled)
                            currentOnAction(
                                Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
                                Remotemessage.RemoteDirection.SHORT
                            )
                        }
                    ),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 18.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(

                            color = MaterialTheme.colorScheme.outlineVariant
//                                    Brush.radialGradient(
//                                listOf(
//                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
//                                    MaterialTheme.colorScheme.surface
//                                )
//                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OK",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectionalZone(
    modifier: Modifier = Modifier,
    zone: DPadZone,
    activeZone: DPadZone?,
    icon: @Composable () -> Unit,
    iconAlignment: Alignment,
    iconOffsetX: Dp = 0.dp,
    iconOffsetY: Dp = 0.dp,
    bubbleSize: Dp = 34.dp,
) {
    val isActive = activeZone == zone
    val overlayAlpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "${zone.name}Overlay"
    )
    val zoneScale by animateFloatAsState(
        targetValue = if (isActive) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "${zone.name}Scale"
    )

    Box(
        modifier = modifier
            .scale(zoneScale)
            .clip(zone.shape)
            .background(
                Brush.radialGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f * overlayAlpha),
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.10f * overlayAlpha),
                        Color.Transparent
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.04f * overlayAlpha),
                    zone.shape
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = iconOffsetX, y = iconOffsetY),
            contentAlignment = iconAlignment
        ) {
            Box(
                modifier = Modifier
                    .size(bubbleSize)
                    .background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.42f + (0.14f * overlayAlpha)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
        }
    }
}

internal enum class DPadZone(
    val startAngle: Float,
    val keyCode: Remotemessage.RemoteKeyCode,
) {
    Up(225f, Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP),
    Right(315f, Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT),
    Down(45f, Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN),
    Left(135f, Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT),
    Center(0f, Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER);

    val shape
        get() = directionalSectorShape(startAngle)
}

internal fun resolveRingZone(offset: Offset, width: Float, height: Float): DPadZone? {
    val dx = offset.x - width / 2f
    val dy = offset.y - height / 2f
    val outerRadius = minOf(width, height) / 2f
    val innerRadius = outerRadius * 0.40f
    val distSq = dx * dx + dy * dy
    if (distSq < innerRadius * innerRadius || distSq > outerRadius * outerRadius) {
        return null
    }
    val degrees = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0
    return when {
        degrees in 225.0..<315.0 -> DPadZone.Up
        degrees in 45.0..<135.0 -> DPadZone.Down
        degrees in 135.0..<225.0 -> DPadZone.Left
        else -> DPadZone.Right
    }
}

private fun directionalSectorShape(
    startAngle: Float,
    sweepAngle: Float = 90f,
    innerRadiusFraction: Float = 0.40f,
) = GenericShape { size, _ ->
    val path = Path()
    val outerRadius = size.minDimension / 2f
    val innerRadius = outerRadius * innerRadiusFraction
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRect = Rect(Offset.Zero, size)
    val innerRect = Rect(
        left = center.x - innerRadius,
        top = center.y - innerRadius,
        right = center.x + innerRadius,
        bottom = center.y + innerRadius
    )

    fun pointOnCircle(radius: Float, angleDegrees: Float): Offset {
        val radians = Math.toRadians(angleDegrees.toDouble()).toFloat()
        return Offset(
            x = center.x + cos(radians) * radius,
            y = center.y + sin(radians) * radius
        )
    }

    val startPoint = pointOnCircle(outerRadius, startAngle)
    path.moveTo(startPoint.x, startPoint.y)
    path.arcTo(outerRect, startAngle, sweepAngle, false)
    path.arcTo(innerRect, startAngle + sweepAngle, -sweepAngle, false)
    path.close()
    addPath(path)
}

// ── Continuous hold-swipe tuning constants (exposed for easy adjustments) ────
private object TouchpadConfig {
    const val LOCK_THRESHOLD_PX = 25f        // px before direction is committed
}

@Composable
private fun TouchpadPanel(
    width: Dp,
    height: Dp,
    isConnected: Boolean,
    hapticsEnabled: Boolean,
    onAction: (Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection) -> Unit,
) {
    val view = androidx.compose.ui.platform.LocalView.current
    val coroutineScope = rememberCoroutineScope()
    val currentOnAction by rememberUpdatedState(onAction)
    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var isTouchActive by remember { mutableStateOf(false) }
    val dotScale by animateFloatAsState(
        targetValue = if (isTouchActive) 1.15f else 1f,
        label = "touchpadDot"
    )

    LaunchedEffect(isConnected) {
        if (!isConnected) {
            isTouchActive = false
            dragOffset = Offset.Zero
        }
    }

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(34.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.24f),
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f),
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.18f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(34.dp)
            )
            .pointerInput(isConnected) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!isConnected) return@awaitEachGesture
                    down.consume()
                    isTouchActive = true
                    dragOffset = Offset.Zero

                    var activeKey: Remotemessage.RemoteKeyCode? = null
                    var isCenterLongPress = false
                    var tempDrag = Offset.Zero
                    var totalDrag = Offset.Zero
                    var swipeTickJob: kotlinx.coroutines.Job? = null

                    fun startSwipeRepeatHaptic() {
                        swipeTickJob?.cancel()
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE || !currentHapticsEnabled) {
                            return
                        }
                        swipeTickJob = coroutineScope.launch {
                            delay(viewConfiguration.longPressTimeoutMillis)
                            while (true) {
                                view.performHoldRepeatTick(currentHapticsEnabled)
                                delay(140L)
                            }
                        }
                    }

                    val holdTimerJob = coroutineScope.launch {
                        delay(viewConfiguration.longPressTimeoutMillis)
                        if (activeKey == null &&
                            abs(totalDrag.x) < TouchpadConfig.LOCK_THRESHOLD_PX &&
                            abs(totalDrag.y) < TouchpadConfig.LOCK_THRESHOLD_PX
                        ) {
                            isCenterLongPress = true
                            activeKey = Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER
                            view.performRemoteHaptic(RemoteHaptic.LongPressThreshold, currentHapticsEnabled)
                            currentOnAction(
                                Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
                                Remotemessage.RemoteDirection.START_LONG
                            )
                        }
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed || change.isConsumed) {
                                val releasedNormally = !change.pressed && !change.isConsumed
                                change.consume()
                                holdTimerJob.cancel()
                                if (releasedNormally &&
                                    activeKey == null &&
                                    abs(totalDrag.x) < TouchpadConfig.LOCK_THRESHOLD_PX &&
                                    abs(totalDrag.y) < TouchpadConfig.LOCK_THRESHOLD_PX
                                ) {
                                    view.performRemoteHaptic(RemoteHaptic.Confirm, currentHapticsEnabled)
                                    currentOnAction(
                                        Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
                                        Remotemessage.RemoteDirection.SHORT
                                    )
                                }
                                break
                            }

                            val dragAmount = change.position - change.previousPosition
                            change.consume()
                            if (isCenterLongPress) continue

                            dragOffset += dragAmount
                            totalDrag += dragAmount
                            tempDrag += dragAmount

                            val ax = abs(tempDrag.x)
                            val ay = abs(tempDrag.y)

                            val currentDir = activeKey
                            if (currentDir == null) {
                                if (ax >= TouchpadConfig.LOCK_THRESHOLD_PX || ay >= TouchpadConfig.LOCK_THRESHOLD_PX) {
                                    holdTimerJob.cancel()
                                    val dir = when {
                                        ax >= ay && tempDrag.x > 0 -> Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT
                                        ax >= ay && tempDrag.x < 0 -> Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT
                                        tempDrag.y > 0 -> Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN
                                        else -> Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP
                                    }
                                    activeKey = dir
                                    tempDrag = Offset.Zero
                                    view.performRemoteHaptic(RemoteHaptic.SwipeLock, currentHapticsEnabled)
                                    currentOnAction(dir, Remotemessage.RemoteDirection.START_LONG)
                                    startSwipeRepeatHaptic()
                                }
                            } else {
                                val isOppositeOrDifferent = when (currentDir) {
                                    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT -> tempDrag.x < 0 && ax >= ay
                                    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT -> tempDrag.x > 0 && ax >= ay
                                    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN -> tempDrag.y < 0 && ay > ax
                                    else -> tempDrag.y > 0 && ay > ax
                                } || (ax >= TouchpadConfig.LOCK_THRESHOLD_PX && ax >= ay && (currentDir == Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP || currentDir == Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN))
                                    || (ay >= TouchpadConfig.LOCK_THRESHOLD_PX && ay > ax && (currentDir == Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT || currentDir == Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT))

                                if (isOppositeOrDifferent) {
                                    if (ax >= TouchpadConfig.LOCK_THRESHOLD_PX || ay >= TouchpadConfig.LOCK_THRESHOLD_PX) {
                                        val newDir = when {
                                            ax >= ay && tempDrag.x > 0 -> Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT
                                            ax >= ay && tempDrag.x < 0 -> Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT
                                            tempDrag.y > 0 -> Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN
                                            else -> Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP
                                        }
                                        if (newDir != currentDir) {
                                            currentOnAction(currentDir, Remotemessage.RemoteDirection.END_LONG)
                                            activeKey = newDir
                                            tempDrag = Offset.Zero
                                            view.performRemoteHaptic(RemoteHaptic.SwipeLock, currentHapticsEnabled)
                                            currentOnAction(newDir, Remotemessage.RemoteDirection.START_LONG)
                                            startSwipeRepeatHaptic()
                                        }
                                    }
                                } else {
                                    val isSameDirection = when (currentDir) {
                                        Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT -> tempDrag.x > 0
                                        Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT -> tempDrag.x < 0
                                        Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN -> tempDrag.y > 0
                                        else -> tempDrag.y < 0
                                    }
                                    if (isSameDirection) {
                                        tempDrag = when (currentDir) {
                                            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT,
                                            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT -> Offset(tempDrag.x, 0f)
                                            else -> Offset(0f, tempDrag.y)
                                        }
                                    }
                                }
                            }
                        }
                    } finally {
                        holdTimerJob.cancel()
                        swipeTickJob?.cancel()
                        if (isCenterLongPress) {
                            view.performRemoteHaptic(RemoteHaptic.ReleaseAfterHold, currentHapticsEnabled)
                        } else if (activeKey != null) {
                            view.performRemoteHaptic(RemoteHaptic.GestureEnd, currentHapticsEnabled)
                        }
                        activeKey?.let { key ->
                            currentOnAction(key, Remotemessage.RemoteDirection.END_LONG)
                        }
                        activeKey = null
                        dragOffset = Offset.Zero
                        isTouchActive = false
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(10.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(28.dp)
                )
        )
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (dragOffset.x / 5f).roundToInt(),
                        y = (dragOffset.y / 5f).roundToInt()
                    )
                }
                .scale(dotScale)
                .size(if (isTouchActive) 25.dp else 20.dp)
                .zIndex(0f)
                .background(
                    color = if (isTouchActive) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.82f)
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.30f)
                    },
                    shape = CircleShape
                )
        )
    }
}

@Composable
private fun NumberPadPanel(
    width: Dp,
    onAction: (Remotemessage.RemoteKeyCode) -> Unit,
) {
    val keys = remember {
        listOf(
            "1" to Remotemessage.RemoteKeyCode.KEYCODE_1,
            "2" to Remotemessage.RemoteKeyCode.KEYCODE_2,
            "3" to Remotemessage.RemoteKeyCode.KEYCODE_3,
            "4" to Remotemessage.RemoteKeyCode.KEYCODE_4,
            "5" to Remotemessage.RemoteKeyCode.KEYCODE_5,
            "6" to Remotemessage.RemoteKeyCode.KEYCODE_6,
            "7" to Remotemessage.RemoteKeyCode.KEYCODE_7,
            "8" to Remotemessage.RemoteKeyCode.KEYCODE_8,
            "9" to Remotemessage.RemoteKeyCode.KEYCODE_9,
            "*" to Remotemessage.RemoteKeyCode.KEYCODE_STAR,
            "0" to Remotemessage.RemoteKeyCode.KEYCODE_0,
            "#" to Remotemessage.RemoteKeyCode.KEYCODE_POUND
        )
    }

    val buttonPadding = if (width < 260.dp) 12.dp else 16.dp
    val gridSpacing = if (width < 260.dp) 8.dp else 12.dp

    Column(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(28.dp))
            .background(
                
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f),
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f),
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.16f)
                    )
                )
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(gridSpacing)
    ) {
        keys.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gridSpacing)
            ) {
                row.forEach { (label, keyCode) ->
                    FilledTonalButton(
                        onClick = { onAction(keyCode) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        contentPadding = PaddingValues(vertical = buttonPadding)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PowerRow(
    onPressStart: () -> Unit,
    onHoldThreshold: (() -> Unit)? = null,
    onReleaseAfterHold: (() -> Unit)? = null,
    onPressEnd: () -> Unit,
    onAccessibilityClick: () -> Unit,
    actionIconSize: Dp
) {
    var pressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 600f),
        label = "powerRowScale"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier
                .size(54.dp)
                .scale(pressScale)
                .clip(CircleShape)
                .pressAndHoldKey(
                    contentDescription = "Power",
                    onPressedChange = { pressed = it },
                    onPressStart = onPressStart,
                    onHoldThreshold = onHoldThreshold,
                    onReleaseAfterHold = onReleaseAfterHold,
                    onPressEnd = onPressEnd,
                    onAccessibilityClick = onAccessibilityClick
                ),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PowerSettingsNew,
                    contentDescription = null,
                    modifier = Modifier.size(actionIconSize * 1.1f)
                )
            }
        }
    }
}

@Composable
internal fun Modifier.pressAndHoldKey(
    enabled: Boolean = true,
    contentDescription: String? = null,
    holdRepeatIntervalMs: Long? = null,
    onPressedChange: (Boolean) -> Unit = {},
    onPressStart: () -> Unit,
    onHoldThreshold: (() -> Unit)? = null,
    onReleaseAfterHold: (() -> Unit)? = null,
    onPressEnd: () -> Unit,
    onAccessibilityClick: () -> Unit = {
        onPressStart()
        onPressEnd()
    },
): Modifier {
    val scope = rememberCoroutineScope()
    val currentOnPressedChange by rememberUpdatedState(onPressedChange)
    val currentOnPressStart by rememberUpdatedState(onPressStart)
    val currentOnHoldThreshold by rememberUpdatedState(onHoldThreshold)
    val currentOnReleaseAfterHold by rememberUpdatedState(onReleaseAfterHold)
    val currentOnPressEnd by rememberUpdatedState(onPressEnd)
    val currentOnAccessibilityClick by rememberUpdatedState(onAccessibilityClick)

    return this
        .semantics {
            role = Role.Button
            if (contentDescription != null) {
                this.contentDescription = contentDescription
            }
            if (enabled) {
                onClick {
                    currentOnAccessibilityClick()
                    true
                }
            }
        }
        .pointerInput(enabled, holdRepeatIntervalMs) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                down.consume()
                currentOnPressedChange(true)
                currentOnPressStart()
                var holdCrossed = false
                val holdJob = if (currentOnHoldThreshold != null || currentOnReleaseAfterHold != null) {
                    scope.launch {
                        delay(viewConfiguration.longPressTimeoutMillis)
                        holdCrossed = true
                        if (holdRepeatIntervalMs != null &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                        ) {
                            while (true) {
                                currentOnHoldThreshold?.invoke()
                                delay(holdRepeatIntervalMs)
                            }
                        } else {
                            currentOnHoldThreshold?.invoke()
                        }
                    }
                } else {
                    null
                }
                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed || change.isConsumed) {
                            change.consume()
                            break
                        }
                        val pos = change.position
                        val outOfBounds = pos.x < 0f || pos.y < 0f ||
                            pos.x > size.width.toFloat() || pos.y > size.height.toFloat()
                        if (outOfBounds) {
                            break
                        }
                        change.consume()
                    }
                } finally {
                    holdJob?.cancel()
                    if (holdCrossed) {
                        currentOnReleaseAfterHold?.invoke()
                    }
                    currentOnPressedChange(false)
                    currentOnPressEnd()
                }
            }
        }
}
