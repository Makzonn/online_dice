package com.example.megatron3000.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.megatron3000.audio.GameSound
import com.example.megatron3000.audio.SoundManager
import com.example.megatron3000.ui.theme.*
import java.util.Locale

@Composable
fun VictoryScreen(
    timeSpentSeconds: Int,
    totalTimeSeconds: Int,
    mistakes: Int,
    onExitClick: () -> Unit,
    soundManager: SoundManager
) {
    val spentFormatted = formatSeconds(timeSpentSeconds)
    val totalFormatted = formatSeconds(totalTimeSeconds)

    AnimatedGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedGameText(
                text = "ПОБЕДА!!!",
                fontSize = 46.sp,
                italic = true,
                strokeWidth = 10f
            )

            StatsCard(
                leftTitle = "Времени\nзатрачено:",
                leftValue = "$spentFormatted/$totalFormatted",
                rightTitle = "Ошибок:",
                rightValue = mistakes.toString()
            )

            MegatronButton(
                text = "ВЫЙТИ",
                onClick = onExitClick,
                onSoundClick = { soundManager.playSfx(GameSound.CLICK) },
                width = 240.dp,
                height = 72.dp,
                backgroundBrush = Brush.horizontalGradient(
                    listOf(Color(0xFFBDF794), Color(0xFFD8F9A8))
                ),
                textColor = DeepPurpleText,
                fontSize = 28.sp
            )
        }
    }
}

@Composable
fun DefeatScreen(
    wordsCompleted: Int,
    totalWords: Int,
    mistakes: Int,
    onPlayAgainClick: () -> Unit,
    onExitClick: () -> Unit,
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
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedGameText(
                text = "ВЫ ПРОИГРАЛИ",
                fontSize = 36.sp,
                fillColor = CrimsonAccent,
                outlineColor = Color.White,
                strokeWidth = 9f
            )

            StatsCard(
                leftTitle = "Написано\nслов:",
                leftValue = "$wordsCompleted/$totalWords",
                rightTitle = "Ошибок:",
                rightValue = mistakes.toString()
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                MegatronButton(
                    text = "ИГРАТЬ СНОВА",
                    onClick = onPlayAgainClick,
                    onSoundClick = { soundManager.playSfx(GameSound.CLICK) },
                    width = 260.dp,
                    height = 68.dp,
                    backgroundBrush = Brush.horizontalGradient(
                        listOf(Color(0xFFBDF794), Color(0xFFD8F9A8))
                    ),
                    textColor = DeepPurpleText,
                    fontSize = 23.sp
                )

                MegatronButton(
                    text = "ВЫЙТИ",
                    onClick = onExitClick,
                    onSoundClick = { soundManager.playSfx(GameSound.CLICK) },
                    width = 260.dp,
                    height = 68.dp,
                    backgroundBrush = Brush.horizontalGradient(
                        listOf(Color(0xFFF68BA6), Color(0xFFFFB142))
                    ),
                    textColor = Color.White,
                    fontSize = 24.sp
                )
            }
        }
    }
}

@Composable
private fun StatsCard(
    leftTitle: String,
    leftValue: String,
    rightTitle: String,
    rightValue: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.55f))
            .padding(vertical = 24.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "РЕЗУЛЬТАТЫ:",
            color = DeepPurpleText,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = leftTitle,
                    color = CrimsonAccent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = leftValue,
                    color = DeepPurpleText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = rightTitle,
                    color = CrimsonAccent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = rightValue,
                    color = DeepPurpleText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

private fun formatSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}
