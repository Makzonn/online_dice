package com.example.megatron3000.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.megatron3000.model.DiceKind
import com.example.megatron3000.ui.theme.Montserrat
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Р¤РёРѕР»РµС‚РѕРІР°СЏ РёРіСЂР°Р»СЊРЅР°СЏ РєРѕСЃС‚СЊ РёР· РјР°РєРµС‚Р° В«РћРЅР»Р°Р№РЅ РєРѕСЃС‚РёВ».
 * d6 СЂРёСЃСѓРµС‚СЃСЏ РіСЂР°РЅСЏРјРё СЃ С‚РѕС‡РєР°РјРё, РѕСЃС‚Р°Р»СЊРЅС‹Рµ С‚РёРїС‹ вЂ” РјРЅРѕРіРѕРіСЂР°РЅРЅРёРєР°РјРё СЃ С‡РёСЃР»РѕРј.
 */
@Composable
fun GameDie(
    kind: DiceKind,
    value: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    rolling: Boolean = false
) {
    val spin = remember(kind) { Animatable(0f) }
    val bob = remember(kind) { Animatable(0f) }
    val squeeze = remember(kind) { Animatable(1f) }
    val liftPx = with(LocalDensity.current) { (size * 0.16f).toPx() }

    LaunchedEffect(rolling) {
        if (!rolling) return@LaunchedEffect

        val turns = 2 + Random.nextInt(0, 2)
        val target = ((spin.value / 360f).toInt() + turns) * 360f
        launch {
            spin.animateTo(target, tween(durationMillis = 720, easing = LinearOutSlowInEasing))
        }
        launch {
            squeeze.animateTo(1.1f, tween(150, easing = FastOutSlowInEasing))
            squeeze.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            bob.animateTo(-liftPx, tween(200, easing = FastOutSlowInEasing))
            bob.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
        }
    }

    val numberFraction = when (kind) {
        DiceKind.D10 -> 0.32f
        DiceKind.D20, DiceKind.D12 -> 0.34f
        else -> 0.38f
    }
    val fontSize = with(LocalDensity.current) { (size * numberFraction).toSp() }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = spin.value
                translationY = bob.value
                scaleX = squeeze.value
                scaleY = squeeze.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = this.size.minDimension
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f

            drawShadow(s, cx, cy)
            drawDiceShape(kind, s, cx, cy)
            if (kind == DiceKind.D6) drawPips(value, s, cx, cy)
        }

        Text(
            text = value.toString(),
            color = if (kind == DiceKind.D6) Color.Transparent else Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            fontFamily = Montserrat,
            modifier = Modifier.offset(y = if (kind == DiceKind.D4) size * 0.11f else 0.dp)
        )
    }
}

private val diceBrush = listOf(
    Color(0xFFC47CFF),
    Color(0xFF9B4DEE),
    Color(0xFF6B21C8)
)

private fun DrawScope.diceGradient(cx: Float, cy: Float, s: Float): Brush =
    Brush.linearGradient(
        colors = diceBrush,
        start = Offset(cx - s * 0.42f, cy - s * 0.45f),
        end = Offset(cx + s * 0.42f, cy + s * 0.45f)
    )

private fun DrawScope.drawShadow(s: Float, cx: Float, cy: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x44000000), Color(0x11000000), Color.Transparent),
            center = Offset(cx, cy + s * 0.46f),
            radius = s * 0.42f
        ),
        radius = s * 0.42f,
        center = Offset(cx, cy + s * 0.46f)
    )
}

private fun DrawScope.drawDiceShape(kind: DiceKind, s: Float, cx: Float, cy: Float) {
    val brush = diceGradient(cx, cy, s)
    val rim = Color.White.copy(alpha = 0.55f)
    val rimWidth = s * 0.018f

    when (kind) {
        DiceKind.D6 -> {
            val half = s * 0.415f
            val topLeft = Offset(cx - half, cy - half)
            val boxSize = Size(half * 2, half * 2)
            val corner = CornerRadius(s * 0.19f, s * 0.19f)

            drawRoundRect(
                color = Color(0xFF2A0B3F),
                topLeft = topLeft + Offset(0f, s * 0.045f),
                size = boxSize,
                cornerRadius = corner
            )
            drawRoundRect(
                brush = brush,
                topLeft = topLeft,
                size = boxSize,
                cornerRadius = corner
            )
            drawRoundRect(
                color = rim,
                topLeft = topLeft,
                size = boxSize,
                cornerRadius = corner,
                style = Stroke(width = rimWidth)
            )
        }

        DiceKind.D4 -> {
            val path = Path().apply {
                moveTo(cx, cy - s * 0.47f)
                lineTo(cx + s * 0.47f, cy + s * 0.40f)
                lineTo(cx - s * 0.47f, cy + s * 0.40f)
                close()
            }
            drawPath(path, brush)
            drawPath(path, rim, style = Stroke(width = rimWidth))
            // РІРЅСѓС‚СЂРµРЅРЅСЏСЏ РіСЂР°РЅСЊ
            val inner = Path().apply {
                moveTo(cx, cy - s * 0.26f)
                lineTo(cx + s * 0.30f, cy + s * 0.30f)
                lineTo(cx - s * 0.30f, cy + s * 0.30f)
                close()
            }
            drawPath(inner, Color.White.copy(alpha = 0.07f))
            drawPath(inner, Color.White.copy(alpha = 0.35f), style = Stroke(width = rimWidth * 0.8f))
        }

        DiceKind.D8 -> {
            val path = Path().apply {
                moveTo(cx, cy - s * 0.48f)
                lineTo(cx + s * 0.43f, cy)
                lineTo(cx, cy + s * 0.48f)
                lineTo(cx - s * 0.43f, cy)
                close()
            }
            drawPath(path, brush)
            drawPath(path, rim, style = Stroke(width = rimWidth))

            val inner = Path().apply {
                moveTo(cx, cy - s * 0.27f)
                lineTo(cx + s * 0.24f, cy)
                lineTo(cx, cy + s * 0.27f)
                lineTo(cx - s * 0.24f, cy)
                close()
            }
            drawPath(inner, Color.White.copy(alpha = 0.08f))
            drawPath(inner, Color.White.copy(alpha = 0.38f), style = Stroke(width = rimWidth * 0.8f))
        }

        DiceKind.D10 -> {
            val path = Path().apply {
                moveTo(cx, cy - s * 0.48f)
                lineTo(cx + s * 0.44f, cy - s * 0.10f)
                lineTo(cx + s * 0.27f, cy + s * 0.47f)
                lineTo(cx - s * 0.27f, cy + s * 0.47f)
                lineTo(cx - s * 0.44f, cy - s * 0.10f)
                close()
            }
            drawPath(path, brush)
            drawPath(path, rim, style = Stroke(width = rimWidth))

            val inner = Path().apply {
                moveTo(cx, cy - s * 0.29f)
                lineTo(cx + s * 0.25f, cy - s * 0.05f)
                lineTo(cx + s * 0.16f, cy + s * 0.32f)
                lineTo(cx - s * 0.16f, cy + s * 0.32f)
                lineTo(cx - s * 0.25f, cy - s * 0.05f)
                close()
            }
            drawPath(inner, Color.White.copy(alpha = 0.08f))
            drawPath(inner, Color.White.copy(alpha = 0.38f), style = Stroke(width = rimWidth * 0.8f))
        }

        DiceKind.D12 -> {
            val outerRadius = s * 0.48f
            val innerRadius = s * 0.29f
            val start = -PI.toFloat() / 2f
            val path = polygonPath(cx, cy, outerRadius, 5, startAngle = start)
            drawPath(path, brush)
            drawPath(path, rim, style = Stroke(width = rimWidth))

            val inner = polygonPath(cx, cy, innerRadius, 5, startAngle = start)
            drawPath(inner, Color.White.copy(alpha = 0.08f))
            drawPath(inner, Color.White.copy(alpha = 0.38f), style = Stroke(width = rimWidth * 0.8f))

            // Рёбра граней
            for (i in 0 until 5) {
                val angle = start + (2 * PI * i / 5).toFloat()
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(cx + outerRadius * cos(angle), cy + outerRadius * sin(angle)),
                    end = Offset(cx + innerRadius * cos(angle), cy + innerRadius * sin(angle)),
                    strokeWidth = rimWidth * 0.7f
                )
            }
        }

        DiceKind.D20 -> {
            val outerRadius = s * 0.48f
            val innerRadius = s * 0.29f
            val outerStart = -PI.toFloat() / 2f
            val innerStart = outerStart + PI.toFloat() / 6f
            val path = polygonPath(cx, cy, outerRadius, 6, startAngle = outerStart)
            drawPath(path, brush)
            drawPath(path, rim, style = Stroke(width = rimWidth))

            val inner = polygonPath(cx, cy, innerRadius, 6, startAngle = innerStart)
            drawPath(inner, Color.White.copy(alpha = 0.08f))
            drawPath(inner, Color.White.copy(alpha = 0.38f), style = Stroke(width = rimWidth * 0.8f))

            // Треугольные грани икосаэдра
            for (i in 0 until 6) {
                val innerAngle = innerStart + (2 * PI * i / 6).toFloat()
                val innerPoint = Offset(
                    cx + innerRadius * cos(innerAngle),
                    cy + innerRadius * sin(innerAngle)
                )
                for (delta in floatArrayOf(-PI.toFloat() / 6f, PI.toFloat() / 6f)) {
                    val outerAngle = innerAngle + delta
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(
                            cx + outerRadius * cos(outerAngle),
                            cy + outerRadius * sin(outerAngle)
                        ),
                        end = innerPoint,
                        strokeWidth = rimWidth * 0.7f
                    )
                }
            }
        }
    }

    // РњСЏРіРєРёР№ Р±Р»РёРє РЅР° РІРµСЂС…РЅРµР№ РіСЂР°РЅРё
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
            center = Offset(cx - s * 0.14f, cy - s * 0.20f),
            radius = s * 0.30f
        ),
        radius = s * 0.30f,
        center = Offset(cx - s * 0.14f, cy - s * 0.20f)
    )
}

private fun polygonPath(
    cx: Float,
    cy: Float,
    radius: Float,
    vertices: Int,
    startAngle: Float
): Path {
    val path = Path()
    for (i in 0 until vertices) {
        val angle = startAngle + (2 * PI * i / vertices).toFloat()
        val x = cx + radius * cos(angle)
        val y = cy + radius * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.drawPips(value: Int, s: Float, cx: Float, cy: Float) {
    val grid = s * 0.235f
    val positions = when (value.coerceIn(1, 6)) {
        1 -> listOf(0f to 0f)
        2 -> listOf(-1f to -1f, 1f to 1f)
        3 -> listOf(-1f to -1f, 0f to 0f, 1f to 1f)
        4 -> listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)
        5 -> listOf(-1f to -1f, 1f to -1f, 0f to 0f, -1f to 1f, 1f to 1f)
        else -> listOf(
            -1f to -1.15f, -1f to 0f, -1f to 1.15f,
            1f to -1.15f, 1f to 0f, 1f to 1.15f
        )
    }

    val radius = s * 0.082f
    positions.forEach { (gx, gy) ->
        val center = Offset(cx + gx * grid, cy + gy * grid)
        drawCircle(
            color = Color(0x66000000),
            radius = radius * 1.06f,
            center = center + Offset(0f, s * 0.012f)
        )
        drawCircle(color = Color.White, radius = radius, center = center)
        drawCircle(
            color = Color(0xFFE9D9F7),
            radius = radius * 0.45f,
            center = center + Offset(-radius * 0.22f, -radius * 0.22f)
        )
    }
}
