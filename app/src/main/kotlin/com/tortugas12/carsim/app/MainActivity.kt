package com.tortugas12.carsim.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels

/** The only Android screen. Everything inside it is Compose. */
class MainActivity : ComponentActivity() {
    private val game: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CarSimTheme { CarSimApp(game) } }
    }

    override fun onStop() {
        super.onStop()
        game.saveNow()
    }
}
