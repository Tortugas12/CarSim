package com.tortugas12.carsim.app

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels

/** The only Android screen. Everything inside it is Compose. */
class MainActivity : ComponentActivity() {
    private val game: GameViewModel by viewModels()
    private val input by lazy { GameInput(game) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CarSimTheme { CarSimApp(game) } }
    }

    // These three get what no button on the screen wanted.
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val isHeldDown = event.repeatCount > 0
        return !isHeldDown && input.press(keyCode) || super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent) = input.release(keyCode) || super.onKeyUp(keyCode, event)

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        input.move(event)
        return super.onGenericMotionEvent(event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) game.engine.releaseAll()
    }

    override fun onStop() {
        super.onStop()
        game.saveNow()
    }
}
