package com.tortugas12.carsim.app

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import com.tortugas12.carsim.game.engine.Key

/** Keyboard keys and gamepad buttons that work anywhere on a page, whatever has focus. Enter presses buttons. */
class GameInput(private val game: GameViewModel) {
    private val page get() = Section.withId(game.state.value.preferences.page)

    private var held = emptySet<Int>()

    /** Returns true when the key was for us. A key that is held down sends the same event again and again. */
    fun handle(event: KeyEvent): Boolean {
        val key = event.keyCode
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (key !in held && press(key)) held += key
            return key in held
        }
        val wasOurs = key in held
        held -= key
        release(key)
        return wasOurs
    }

    /** Another window came to the front, so Android won't say when a key or button is let go. */
    fun letGo() {
        held = emptySet()
        game.engine.releaseAll()
    }

    /** Returns true when the key did something. */
    fun press(key: Int): Boolean {
        when (key) {
            KeyEvent.KEYCODE_BUTTON_L1 -> turnPage(-1)
            KeyEvent.KEYCODE_BUTTON_R1 -> turnPage(1)
            else -> return page == Section.Engine && pressOnEngine(key)
        }
        return true
    }

    private fun pressOnEngine(key: Int): Boolean {
        val engine = game.engine
        when (key) {
            KeyEvent.KEYCODE_SPACE -> engine.use { toggleRun() }
            KeyEvent.KEYCODE_K, KeyEvent.KEYCODE_BUTTON_START -> engine.use { turnKey(Key.Start) }
            KeyEvent.KEYCODE_O, KeyEvent.KEYCODE_BUTTON_SELECT -> {
                val isOff = engine.screen.value.key == Key.Off
                engine.use { turnKey(if (isOff) Key.On else Key.Off) }
            }
            else -> return false
        }
        return true
    }

    fun release(key: Int): Boolean {
        val isStart = key == KeyEvent.KEYCODE_K || key == KeyEvent.KEYCODE_BUTTON_START
        if (isStart) game.engine.use { releaseStart() }
        return isStart
    }

    /** The right trigger is the throttle. Some gamepads call it gas. */
    fun move(event: MotionEvent) {
        if (page != Section.Engine || !event.isFromSource(InputDevice.SOURCE_JOYSTICK)) return
        val trigger = maxOf(event.getAxisValue(MotionEvent.AXIS_RTRIGGER), event.getAxisValue(MotionEvent.AXIS_GAS))
        game.engine.press(if (trigger > LIGHT_TOUCH) trigger else 0f)
    }

    private fun turnPage(step: Int) {
        val pages = Section.entries
        game.open(pages[(page.ordinal + step).mod(pages.size)])
    }

    private companion object {
        const val LIGHT_TOUCH = 0.05f
    }
}
