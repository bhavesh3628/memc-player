package io.github.bhavesh3628.memcplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.bhavesh3628.memcplayer.ui.MemcPlayerApp
import io.github.bhavesh3628.memcplayer.ui.theme.MemcPlayerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MemcPlayerTheme {
                MemcPlayerApp()
            }
        }
    }
}
