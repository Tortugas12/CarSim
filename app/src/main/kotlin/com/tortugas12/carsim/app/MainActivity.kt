package com.tortugas12.carsim.app

import android.annotation.SuppressLint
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

    /** Our keys come before the buttons on the screen. Otherwise Space would press whichever one has focus. */
    // Reason: Android documents this override for apps. Lint mistakes it for a private part of the library.
    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent) = input.handle(event) || super.dispatchKeyEvent(event)

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        input.move(event)
        return super.onGenericMotionEvent(event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) input.letGo()
    }

    override fun onStop() {
        super.onStop()
        game.saveNow()
    }
}
