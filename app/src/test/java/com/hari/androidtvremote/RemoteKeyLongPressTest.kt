package com.hari.androidtvremote

import androidx.compose.ui.geometry.Offset
import com.google.protobuf.CodedInputStream
import com.hari.androidtvremote.androidLib.remote.RemoteMessageManager
import com.hari.androidtvremote.androidLib.remote.Remotemessage
import com.hari.androidtvremote.ui.app.DPadZone
import com.hari.androidtvremote.ui.app.resolveRingZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteKeyLongPressTest {

    @Test
    fun createKeyCommand_encodesStartLongEndLongAndShort() {
        val manager = RemoteMessageManager()
        val keys = listOf(
            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP,
            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
            Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_UP,
            Remotemessage.RemoteKeyCode.KEYCODE_HOME,
            Remotemessage.RemoteKeyCode.KEYCODE_POWER,
            Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_FAST_FORWARD
        )
        val directions = listOf(
            Remotemessage.RemoteDirection.START_LONG,
            Remotemessage.RemoteDirection.END_LONG,
            Remotemessage.RemoteDirection.SHORT
        )

        assertEquals(1, Remotemessage.RemoteDirection.START_LONG_VALUE)
        assertEquals(2, Remotemessage.RemoteDirection.END_LONG_VALUE)
        assertEquals(3, Remotemessage.RemoteDirection.SHORT_VALUE)

        for (key in keys) {
            for (direction in directions) {
                val packet = manager.createKeyCommand(key, direction)
                val input = CodedInputStream.newInstance(packet)
                val length = input.readRawVarint32()
                val payload = input.readRawBytes(length)
                val message = Remotemessage.RemoteMessage.parseFrom(payload)

                assertTrue(message.hasRemoteKeyInject())
                assertEquals(key, message.remoteKeyInject.keyCode)
                assertEquals(direction, message.remoteKeyInject.direction)
            }
        }
    }

    @Test
    fun resolveRingZone_mapsCardinalSectorsAccurately() {
        assertEquals(DPadZone.Up, resolveRingZone(Offset(100f, 30f), 200f, 200f))
        assertEquals(DPadZone.Right, resolveRingZone(Offset(170f, 100f), 200f, 200f))
        assertEquals(DPadZone.Down, resolveRingZone(Offset(100f, 170f), 200f, 200f))
        assertEquals(DPadZone.Left, resolveRingZone(Offset(30f, 100f), 200f, 200f))
    }

    @Test
    fun resolveRingZone_returnsNullInsideCenterAndOutsideRing() {
        assertNull(resolveRingZone(Offset(100f, 100f), 200f, 200f))
        assertNull(resolveRingZone(Offset(120f, 100f), 200f, 200f))
        assertNull(resolveRingZone(Offset(200f, 200f), 200f, 200f))
    }

    @Test
    fun dPadZone_mapsToExpectedRemoteKeyCodes() {
        assertEquals(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP, DPadZone.Up.keyCode)
        assertEquals(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT, DPadZone.Right.keyCode)
        assertEquals(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN, DPadZone.Down.keyCode)
        assertEquals(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT, DPadZone.Left.keyCode)
        assertEquals(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER, DPadZone.Center.keyCode)
    }
}
