package com.example.megatron3000.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.megatron3000.audio.GameSound
import com.example.megatron3000.audio.SoundManager
import com.example.megatron3000.model.DiceType
import com.example.megatron3000.ui.components.PolyhedralDiceView
import com.example.megatron3000.ui.theme.AnimatedGradientBackground
import com.example.megatron3000.ui.theme.CrimsonAccent
import com.example.megatron3000.ui.theme.MegatronButton
import kotlin.random.Random

@Composable
fun DiceSelectionScreen(
    selectedDice: DiceType,
    onDiceChanged: (DiceType) -> Unit,
    onStartGameWithWordCount: (Int) -> Unit,
    onBackClick: () -> Unit,
    soundManager: SoundManager
) {
    val diceList = DiceType.entries
    val currentIndex = diceList.indexOf(selectedDice).coerceAtLeast(0)

    var isRolling by remember { mutableStateOf(false) }
    var rolledValue by remember { mutableStateOf<Int?>(null) }

    BackHandler(enabled = !isRolling) {
        soundManager.playSfx(GameSound.CLICK)
        onBackClick()
    }

    AnimatedGradientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MegatronButton(
                text = "← НАЗАД",
                onClick = {
                    if (!isRolling) {
                        onBackClick()
                    }
                },
                onSoundClick = {
                    if (!isRolling) {
                        soundManager.playSfx(GameSound.CLICK)
                    }
                },
                width = 140.dp,
                height = 46.dp,
                fontSize = 16.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 12.dp)
                    .alpha(if (isRolling) 0.4f else 1f)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "ВЫБЕРИТЕ\nДАЙС:",
                    color = CrimsonAccent,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 40.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "<",
                        color = if (isRolling) Color.Black.copy(alpha = 0.2f) else Color.Black,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .clickable(
                                enabled = !isRolling,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                soundManager.playSfx(GameSound.CLICK)
                                val prevIndex = (currentIndex - 1 + diceList.size) % diceList.size
                                onDiceChanged(diceList[prevIndex])
                            }
                    )

                    PolyhedralDiceView(
                        diceType = selectedDice,
                        isRolling = isRolling,
                        finalResult = rolledValue,
                        onRollAnimationFinished = {
                            val result = rolledValue ?: 1
                            isRolling = false
                            onStartGameWithWordCount(result)
                        },
                        size = 195.dp
                    )

                    Text(
                        text = ">",
                        color = if (isRolling) Color.Black.copy(alpha = 0.2f) else Color.Black,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .clickable(
                                enabled = !isRolling,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                soundManager.playSfx(GameSound.CLICK)
                                val nextIndex = (currentIndex + 1) % diceList.size
                                onDiceChanged(diceList[nextIndex])
                            }
                    )
                }

                Text(
                    text = "кол-во слов до: ${selectedDice.sides}",
                    color = CrimsonAccent,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                MegatronButton(
                    text = if (isRolling) "БРОСОК..." else "НАЧАТЬ",
                    onClick = {
                        if (!isRolling) {
                            soundManager.playSfx(GameSound.DICE_ROLL)
                            rolledValue = Random.nextInt(1, selectedDice.sides + 1)
                            isRolling = true
                        }
                    },
                    onSoundClick = { soundManager.playSfx(GameSound.CLICK) },
                    width = 235.dp,
                    height = 68.dp
                )
            }
        }
    }
}
