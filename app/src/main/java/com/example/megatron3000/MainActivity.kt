package com.example.megatron3000

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.megatron3000.audio.SoundManager
import com.example.megatron3000.ui.screens.DiceRollerScreen
import com.example.megatron3000.ui.theme.Megatron3000Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Megatron3000Theme(dynamicColor = false) {
                val context = LocalContext.current
                val soundManager = remember { SoundManager(context) }

                DisposableEffect(Unit) {
                    onDispose { soundManager.release() }
                }

                DiceRollerScreen(soundManager = soundManager)
            }
        }
    }
}
