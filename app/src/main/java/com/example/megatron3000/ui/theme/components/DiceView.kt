package com.example.megatron3000.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.megatron3000.model.DiceType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 2.5D векторный многогранник с честной физикой броска:
 * подскок, вращение, отскок с отклонением от центра,
 * затем плавное возвращение в середину экрана и фиксация итогового числа.
 */
@Composable
fun PolyhedralDiceView(
    diceType: DiceType,
    isRolling: Boolean,
    finalResult: Int?,
    onRollAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 190.dp
) {
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }

    var displayedNumber by remember(diceType) { mutableStateOf(diceType.sides) }

    LaunchedEffect(diceType) {
        if (!isRolling && finalResult == null) {
            displayedNumber = diceType.sides
        }
    }

    LaunchedEffect(isRolling, finalResult) {
        if (isRolling && finalResult != null) {
            // Быстрая смена случайных чисел на грани во время вращения
            val scrambleJob = launch {
                while (true) {
                    displayedNumber = Random.nextInt(1, diceType.sides + 1)
                    delay(65L)
                }
            }

            // Фаза 1: Подброс вверх и раскрутка
            launch {
                offsetY.animateTo(-130f, tween(320, easing = FastOutSlowInEasing))
                // Падение с отскоками
                offsetY.animateTo(35f, tween(240, easing = FastOutLinearInEasing))
                offsetY.animateTo(-35f, tween(180, easing = FastOutSlowInEasing))
                offsetY.animateTo(18f, tween(150, easing = LinearEasing))
            }

            // Отклонение в сторону при падении (как будто упал не в центре)
            val randomSideShift = if (Random.nextBoolean()) 75f else -75f
            launch {
                offsetX.animateTo(randomSideShift, tween(550, easing = FastOutSlowInEasing))
            }

            // Вращение и остановка под кривым углом
            val crookedAngle = if (Random.nextBoolean()) 738f else -738f // 2 оборота + наклон 18 градусов
            launch {
                rotation.animateTo(crookedAngle, tween(880, easing = FastOutSlowInEasing))
            }

            launch {
                scale.animateTo(1.18f, tween(320))
                scale.animateTo(0.95f, tween(450))
            }

            delay(920L)
            scrambleJob.cancel()
            displayedNumber = finalResult

            // Фаза 2: Выравнивание кубика строго в середину экрана и фиксация итогового числа
            val centerX = launch {
                offsetX.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
            }
            val centerY = launch {
                offsetY.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
            }
            val straightRot = launch {
                rotation.animateTo(720f * if (crookedAngle > 0) 1 else -1, spring(dampingRatio = 0.65f))
            }
            val normalScale = launch {
                scale.animateTo(1.08f, tween(180))
                scale.animateTo(1.0f, tween(180))
            }

            centerX.join()
            centerY.join()
            straightRot.join()
            normalScale.join()

            // Небольшая пауза, чтобы игрок чётко увидел выпавшее число
            delay(650L)
            onRollAnimationFinished()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationX = offsetX.value
                translationY = offsetY.value
                rotationZ = rotation.value
                scaleX = scale.value
                scaleY = scale.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerRadius = minOf(w, h) * 0.45f
            val innerRadius = outerRadius * 0.56f

            val verticesCount = when (diceType) {
                DiceType.D6 -> 4
                DiceType.D10 -> 6
                DiceType.D12 -> 10
                DiceType.D20 -> 6
                DiceType.D100 -> 12
            }

            val startAngle = when (diceType) {
                DiceType.D6 -> (-PI / 4).toFloat()
                else -> (-PI / 2).toFloat()
            }

            fun polygonPath(radius: Float, angleOffset: Float = 0f): Path {
                val path = Path()
                for (i in 0 until verticesCount) {
                    val angle = startAngle + angleOffset + (2 * PI * i / verticesCount).toFloat()
                    val x = cx + radius * cos(angle)
                    val y = cy + radius * sin(angle)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                return path
            }

            val outerPath = polygonPath(outerRadius)
            val innerPath = polygonPath(innerRadius, angleOffset = if (diceType == DiceType.D20) (PI / 6).toFloat() else 0f)

            // Тень под кубиком
            drawCircle(
                color = Color.Black.copy(alpha = 0.16f),
                radius = outerRadius * 0.92f,
                center = Offset(cx + 8f, cy + 14f)
            )

            // Основной рубиново-бордовый градиент многогранника (в стиле макета)
            drawPath(
                path = outerPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFA62626), Color(0xFF4F0E0E)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            // Боковые рёбра граней
            for (i in 0 until verticesCount) {
                val outerAngle = startAngle + (2 * PI * i / verticesCount).toFloat()
                val innerAngle = startAngle + (if (diceType == DiceType.D20) (PI / 6).toFloat() else 0f) +
                        (2 * PI * i / verticesCount).toFloat()

                drawLine(
                    color = Color(0xFFFFD6A5).copy(alpha = 0.45f),
                    start = Offset(cx + outerRadius * cos(outerAngle), cy + outerRadius * sin(outerAngle)),
                    end = Offset(cx + innerRadius * cos(innerAngle), cy + innerRadius * sin(innerAngle)),
                    strokeWidth = 3f
                )
            }

            // Центральная грань (подложка под цифру)
            drawPath(
                path = innerPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF8C1D1D), Color(0xFF631111))
                )
            )
            drawPath(
                path = innerPath,
                color = Color(0xFFFFE5B4).copy(alpha = 0.65f),
                style = Stroke(width = 3f)
            )
            drawPath(
                path = outerPath,
                color = Color(0xFF330606),
                style = Stroke(width = 4f)
            )
        }

        // Число на центральной грани
        Text(
            text = displayedNumber.toString(),
            color = Color.White,
            fontSize = if (displayedNumber >= 100) 34.sp else 42.sp,
            fontWeight = FontWeight.Black
        )
    }
}
