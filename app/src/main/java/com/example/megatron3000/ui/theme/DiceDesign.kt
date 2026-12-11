package com.example.megatron3000.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.megatron3000.ui.components.GameDie
import com.example.megatron3000.model.DiceKind
import kotlin.math.PI

// Палитра из макета «Онлайн кости»
val BarPurpleTop = Color(0xFF6B3D86)
val BarPurpleBottom = Color(0xFF3B1E4C)
val TitlePurpleStart = Color(0xFF5B2179)
val TitlePurpleEnd = Color(0xFFA55BC8)
val DeepInk = Color(0xFF2A1236)
val DiceDeep = Color(0xFF3B1E4C)

/**
 * Фон тёмно-фиолетовой плашки с белой окантовкой, как в макете.
 */
fun Modifier.purpleBar(height: Dp, enabled: Boolean = true): Modifier = this
    .height(height)
    .shadow(elevation = 7.dp, shape = RoundedCornerShape(16.dp))
    .clip(RoundedCornerShape(16.dp))
    .background(
        Brush.verticalGradient(
            listOf(
                BarPurpleTop.copy(alpha = if (enabled) 1f else 0.75f),
                BarPurpleBottom.copy(alpha = if (enabled) 1f else 0.75f)
            )
        )
    )
    .border(1.5.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(16.dp))

/**
 * Тёмно-фиолетовая кнопка-плашка с белой окантовкой, как в макете.
 */
@Composable
fun PurpleBarButton(
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .purpleBar(height, enabled)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Круглый полупрозрачный бейдж с плюсом/минусом внутри плашки.
 */
@Composable
fun BarRoundBadge(
    text: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    fontSize: Int = 22,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.17f))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = fontSize.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Круглый бейдж с треугольником «пуск» для кнопки выбора типа кубика.
 */
@Composable
fun BarPlayBadge(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(Color.White.copy(alpha = 0.22f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.42f)) {
            val canvasW = this.size.width
            val canvasH = this.size.height
            val path = Path().apply {
                moveTo(canvasW * 0.18f, canvasH * 0.08f)
                lineTo(canvasW * 0.92f, canvasH * 0.5f)
                lineTo(canvasW * 0.18f, canvasH * 0.92f)
                close()
            }
            drawPath(path, Color.White)
        }
    }
}

/**
 * Заголовок «ОНЛАЙН КОСТИ» с градиентом и мини-кубиком.
 */
@Composable
fun GameTitle(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "ОНЛАЙН КОСТИ",
            style = TextStyle(
                fontFamily = Montserrat,
                fontWeight = FontWeight.Light,
                fontSize = 28.sp,
                letterSpacing = 1.sp,
                brush = Brush.horizontalGradient(
                    listOf(TitlePurpleStart, TitlePurpleEnd)
                )
            ),
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(6.dp))
        GameDie(kind = DiceKind.D6, value = 5, size = 22.dp)
    }
}

/**
 * Переключатель «ДЕНЬ / НОЧЬ» с диагональной границей.
 */
@Composable
fun DayNightSwitch(
    isNight: Boolean,
    onDaySelected: () -> Unit,
    onNightSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(196.dp)
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFFE7E3EE), Color(0xFFFAF9FC))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val slant = w * 0.05f
            val path = Path().apply {
                moveTo(w * 0.47f + slant, 0f)
                lineTo(w, 0f)
                lineTo(w, h)
                lineTo(w * 0.47f - slant, h)
                close()
            }
            drawPath(
                path,
                Brush.horizontalGradient(listOf(Color(0xFF4A2460), Color(0xFF31143F)))
            )
        }

        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDaySelected
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ДЕНЬ",
                    color = if (isNight) Color(0xFF7C5C90) else DeepInk,
                    fontSize = 14.sp,
                    fontFamily = Montserrat,
                    fontWeight = if (isNight) FontWeight.Normal else FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onNightSelected
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "НОЧЬ",
                    color = if (isNight) Color.White else Color(0xFF9A81AB),
                    fontSize = 14.sp,
                    fontFamily = Montserrat,
                    fontWeight = if (isNight) FontWeight.Medium else FontWeight.Normal,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

/**
 * Круглая иконка-раздел внизу страницы с мягким свечением.
 */
@Composable
fun OrbIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    Box(
        modifier = modifier
            .size(size + 14.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color.White.copy(alpha = 0.85f),
                            Color(0x88B98BE0),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )
    }
}

/**
 * Диагональный разделитель для списка типов кубиков.
 */
@Composable
fun SlantedDivider(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawLine(
            color = Color.White.copy(alpha = 0.06f),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width, 0f),
            strokeWidth = 1f
        )
    }
}
