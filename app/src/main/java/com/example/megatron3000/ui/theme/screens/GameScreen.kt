package com.example.megatron3000.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.megatron3000.model.Difficulty
import com.example.megatron3000.ui.theme.AnimatedGradientBackground
import com.example.megatron3000.ui.theme.OutlinedGameText
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun GameScreen(
    words: List<String>,
    difficulty: Difficulty,
    onVictory: (timeSpentSeconds: Int, totalTimeSeconds: Int, mistakes: Int) -> Unit,
    onDefeat: (wordsCompleted: Int, totalWords: Int, mistakes: Int) -> Unit
) {
    val totalWords = words.size
    val totalTimeSeconds = remember(totalWords, difficulty) {
        totalWords * difficulty.secondsPerWord
    }

    var remainingSeconds by remember { mutableIntStateOf(totalTimeSeconds) }
    var currentWordIndex by remember { mutableIntStateOf(0) }
    var completedWordOnBackground by remember { mutableStateOf<String?>(null) }
    var typedText by remember { mutableStateOf("") }
    var mistakesCount by remember { mutableIntStateOf(0) }
    var isGameFinished by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        delay(150L)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    LaunchedEffect(remainingSeconds, isGameFinished) {
        if (isGameFinished) return@LaunchedEffect
        if (remainingSeconds <= 0) {
            isGameFinished = true
            keyboardController?.hide()
            onDefeat(currentWordIndex, totalWords, mistakesCount)
            return@LaunchedEffect
        }
        delay(1000L)
        remainingSeconds -= 1
    }

    val currentTargetWord = words.getOrElse(currentWordIndex) { "" }

    AnimatedGradientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .statusBarsPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
        ) {
            BasicTextField(
                value = typedText,
                onValueChange = { newValue ->
                    if (isGameFinished) return@BasicTextField

                    val clipped = newValue.take(currentTargetWord.length)

                    if (clipped.length > typedText.length) {
                        val addedIndex = clipped.length - 1
                        val typedChar = clipped[addedIndex].lowercaseChar()
                        val targetChar = currentTargetWord[addedIndex].lowercaseChar()
                        if (typedChar != targetChar) {
                            mistakesCount += 1
                        }
                    }

                    typedText = clipped

                    if (clipped.equals(currentTargetWord, ignoreCase = true)) {
                        completedWordOnBackground = currentTargetWord
                        typedText = ""

                        if (currentWordIndex + 1 >= totalWords) {
                            isGameFinished = true
                            keyboardController?.hide()
                            val spent = (totalTimeSeconds - remainingSeconds).coerceAtLeast(1)
                            onVictory(spent, totalTimeSeconds, mistakesCount)
                        } else {
                            currentWordIndex += 1
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    autoCorrect = false
                ),
                cursorBrush = SolidColor(Color.Transparent),
                modifier = Modifier
                    .size(1.dp)
                    .alpha(0f)
                    .focusRequester(focusRequester)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val minutes = remainingSeconds / 60
                val seconds = remainingSeconds % 60
                val formattedTime = String.format(Locale.US, "%d:%02d", minutes, seconds)

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedGameText(
                        text = formattedTime,
                        fontSize = 62.sp,
                        strokeWidth = 10f
                    )
                    Text(
                        text = "Слово ${currentWordIndex + 1} из $totalWords",
                        color = Color(0xFF5D2689).copy(alpha = 0.75f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Text(
                        text = completedWordOnBackground ?: "",
                        color = Color(0xFF7BE495).copy(alpha = 0.65f),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.height(42.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    WordTypingDisplay(
                        targetWord = currentTargetWord,
                        typedText = typedText
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun WordTypingDisplay(
    targetWord: String,
    typedText: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        val annotatedWord = buildAnnotatedString {
            targetWord.forEachIndexed { index, targetChar ->
                if (index < typedText.length) {
                    val isMatch = typedText[index].lowercaseChar() == targetChar.lowercaseChar()
                    withStyle(
                        SpanStyle(
                            color = if (isMatch) Color(0xFF2ECC71) else Color(0xFFE74C3C),
                            fontWeight = FontWeight.Black
                        )
                    ) {
                        append(targetChar)
                    }
                } else {
                    withStyle(
                        SpanStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(targetChar)
                    }
                }

                if (index == typedText.length - 1) {
                    withStyle(
                        SpanStyle(
                            color = Color(0xFF5D2689),
                            fontWeight = FontWeight.Normal
                        )
                    ) {
                        append("|")
                    }
                }
            }
        }

        if (typedText.isEmpty()) {
            Text(
                text = "|",
                color = Color(0xFF5D2689),
                fontSize = 44.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Text(
            text = annotatedWord,
            fontSize = 44.sp,
            letterSpacing = 1.sp
        )
    }
}
