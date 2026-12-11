package com.example.megatron3000.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import com.example.megatron3000.R
import com.example.megatron3000.audio.GameSound
import com.example.megatron3000.audio.SoundManager
import com.example.megatron3000.model.DiceKind
import com.example.megatron3000.ui.components.GameDie
import com.example.megatron3000.ui.theme.BarPlayBadge
import com.example.megatron3000.ui.theme.BarRoundBadge
import com.example.megatron3000.ui.theme.DayNightSwitch
import com.example.megatron3000.ui.theme.DeepInk
import com.example.megatron3000.ui.theme.GameTitle
import com.example.megatron3000.ui.theme.Montserrat
import com.example.megatron3000.ui.theme.OrbIcon
import com.example.megatron3000.ui.theme.PurpleBarButton
import com.example.megatron3000.ui.theme.purpleBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.random.Random

private const val MIN_DICE = 1
private const val MAX_DICE = 10

/**
 * Главный экран генератора игральных костей по макету «Онлайн кости».
 */
@Composable
fun DiceRollerScreen(soundManager: SoundManager) {
    val context = LocalContext.current
    val view = LocalView.current

    var isNight by rememberSaveable { mutableStateOf(false) }
    var kindIndex by rememberSaveable { mutableIntStateOf(DiceKind.D6.ordinal) }
    var diceCount by rememberSaveable { mutableIntStateOf(2) }
    var values by remember { mutableStateOf(listOf(1, 2)) }
    var rolling by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val kind = DiceKind.entries[kindIndex.coerceIn(0, DiceKind.entries.lastIndex)]

    // Показ превью значений при смене типа или количества кубиков
    LaunchedEffect(kind, diceCount) {
        if (!rolling) {
            values = List(diceCount) { (it % kind.sides) + 1 }
        }
    }

    // Цвет иконок системных панелей под выбранную тему
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !isNight
            isAppearanceLightNavigationBars = !isNight
        }
    }

    fun roll() {
        if (rolling) return
        rolling = true
        soundManager.playSfx(GameSound.DICE_ROLL)
        scope.launch {
            val result = List(diceCount) { Random.nextInt(1, kind.sides + 1) }
            repeat(11) {
                values = List(diceCount) { Random.nextInt(1, kind.sides + 1) }
                delay(65L)
            }
            values = result
            rolling = false
            soundManager.playSfx(GameSound.CLICK, volume = 0.7f)
        }
    }

    fun changeCount(delta: Int) {
        if (rolling) return
        diceCount = (diceCount + delta).coerceIn(MIN_DICE, MAX_DICE)
        soundManager.playSfx(GameSound.CLICK, volume = 0.6f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(if (isNight) R.drawable.bg_night else R.drawable.bg_day),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (isNight) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.12f))
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 520.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                GameTitle()
                Spacer(modifier = Modifier.height(4.dp))

                DiceStage(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    kind = kind,
                    values = values,
                    diceCount = diceCount,
                    rolling = rolling,
                    isNight = isNight
                )

                Column(
                    modifier = Modifier
                        .widthIn(max = 280.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PurpleBarButton(
                        modifier = Modifier.fillMaxWidth(),
                        height = 54.dp,
                        enabled = !rolling,
                        onClick = { roll() }
                    ) {
                        Text(
                            text = if (rolling) "БРОСОК..." else "БРОСИТЬ",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.4.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    PurpleBarButton(
                        modifier = Modifier.fillMaxWidth(),
                        height = 54.dp,
                        enabled = !rolling,
                        onClick = {
                            showTypeMenu = true
                            soundManager.playSfx(GameSound.CLICK, volume = 0.6f)
                        }
                    ) {
                        Text(
                            text = "ТИП КУБИКА",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        BarPlayBadge(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            size = 36.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .purpleBar(58.dp, enabled = !rolling)
                            .padding(horizontal = 8.dp)
                    ) {
                        BarRoundBadge(
                            text = "−",
                            modifier = Modifier.align(Alignment.CenterStart),
                            size = 36.dp,
                            fontSize = 20,
                            onClick = { changeCount(-1) }
                        )

                        Text(
                            text = "КОЛИЧЕСТВО\nКУБИКОВ",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 1.1.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.Center)
                        )

                        BarRoundBadge(
                            text = "+",
                            modifier = Modifier.align(Alignment.CenterEnd),
                            size = 36.dp,
                            fontSize = 20,
                            onClick = { changeCount(1) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                DayNightSwitch(
                    isNight = isNight,
                    onDaySelected = {
                        if (isNight) {
                            isNight = false
                            soundManager.playSfx(GameSound.CLICK, volume = 0.6f)
                        }
                    },
                    onNightSelected = {
                        if (!isNight) {
                            isNight = true
                            soundManager.playSfx(GameSound.CLICK, volume = 0.6f)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val sections = listOf(
                        Triple(R.drawable.ic_online_games, "Онлайн игры", "Онлайн игры"),
                        Triple(R.drawable.ic_timer, "Секундомер", "Секундомер"),
                        Triple(R.drawable.ic_partners, "Партнёры", "Партнёры"),
                        Triple(R.drawable.ic_news, "Новости", "Новости")
                    )
                    sections.forEach { (icon, description, title) ->
                        OrbIcon(
                            iconRes = icon,
                            contentDescription = description,
                            onClick = {
                                Toast.makeText(
                                    context,
                                    "Раздел «$title» скоро появится",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showTypeMenu) {
        DiceTypeDialog(
            selected = kind,
            onSelect = { newKind ->
                if (newKind != kind) {
                    kindIndex = newKind.ordinal
                    soundManager.playSfx(GameSound.CLICK, volume = 0.6f)
                }
                showTypeMenu = false
            },
            onDismiss = { showTypeMenu = false }
        )
    }
}

@Composable
private fun DiceStage(
    modifier: Modifier,
    kind: DiceKind,
    values: List<Int>,
    diceCount: Int,
    rolling: Boolean,
    isNight: Boolean
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val perRow = when {
                diceCount <= 2 -> 2
                diceCount <= 4 -> 2
                diceCount <= 6 -> 3
                diceCount <= 9 -> 3
                else -> 5
            }
            val rows = ceil(diceCount.toDouble() / perRow).toInt().coerceAtLeast(1)
            val gap = 10.dp
            val byWidth = (maxWidth - gap * (perRow - 1)) / perRow
            val byHeight = ((maxHeight - gap * (rows - 1)) / rows) * 0.92f
            val dieSize = minOf(byWidth, byHeight, 128.dp).coerceAtLeast(34.dp)

            Column(
                verticalArrangement = Arrangement.spacedBy(gap),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                repeat(rows) { rowIndex ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        val from = rowIndex * perRow
                        val to = minOf(from + perRow, diceCount)
                        for (index in from until to) {
                            key(index) {
                                GameDie(
                                    kind = kind,
                                    value = values.getOrElse(index) { 1 },
                                    size = dieSize,
                                    rolling = rolling
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = if (rolling) {
                "БРОСОК…"
            } else {
                "$diceCount × ${kind.title} · сумма ${values.sum()}"
            },
            color = if (isNight) Color.White.copy(alpha = 0.9f) else DeepInk.copy(alpha = 0.72f),
            fontSize = 13.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
        )
    }
}

@Composable
private fun DiceTypeDialog(
    selected: DiceKind,
    onSelect: (DiceKind) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFFDFCFF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .purpleBar(50.dp)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ТИП КУБИКА",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
                BarPlayBadge(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        ),
                    size = 34.dp
                )
            }

            DiceKind.entries.forEach { item ->
                val isSelected = item == selected
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) Color(0xFFC9A8DC) else Color(0xFFFDFCFF)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(item) }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${item.title} — ${item.shapeName}",
                        color = if (isSelected) Color.White else Color(0xFF2B2B2B),
                        fontSize = 17.sp,
                        fontFamily = Montserrat,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
