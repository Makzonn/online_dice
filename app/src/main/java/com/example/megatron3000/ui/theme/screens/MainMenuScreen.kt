package com.example.megatron3000.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.megatron3000.audio.GameSound
import com.example.megatron3000.audio.SoundManager
import com.example.megatron3000.model.Difficulty
import com.example.megatron3000.ui.components.DifficultyDrumSelector
import com.example.megatron3000.ui.theme.AnimatedGradientBackground
import com.example.megatron3000.ui.theme.MegatronButton
import com.example.megatron3000.ui.theme.OutlinedGameText

@Composable
fun MainMenuScreen(
    selectedDifficulty: Difficulty,
    onDifficultyChanged: (Difficulty) -> Unit,
    onPlayClick: () -> Unit,
    soundManager: SoundManager
) {
    AnimatedGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            OutlinedGameText(
                text = "МЕГАТРОН-\n3000",
                fontSize = 44.sp,
                italic = true,
                strokeWidth = 11f
            )

            MegatronButton(
                text = "ИГРАТЬ",
                onClick = onPlayClick,
                onSoundClick = { soundManager.playSfx(GameSound.CLICK) },
                width = 235.dp,
                height = 72.dp,
                textColor = Color(0xFFA569BD),
                fontSize = 28.sp
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Text(
                    text = "СЛОЖНОСТЬ:",
                    color = Color(0xFF1F9D97),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                DifficultyDrumSelector(
                    selectedDifficulty = selectedDifficulty,
                    onDifficultySelected = {
                        soundManager.playSfx(GameSound.CLICK, volume = 0.5f)
                        onDifficultyChanged(it)
                    }
                )
            }
        }
    }
}
