package com.example.megatron3000.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val NeonCyan = Color(0xFF1CE8E0)
val DeepPurpleText = Color(0xFF5D2689)
val CrimsonAccent = Color(0xFFD91E48)
val MintButtonBg = Color(0xFFC4F59B)

@Composable
fun AnimatedGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_gradient")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradient_phase"
    )

    val shiftX = cos(phase) * 0.35f
    val shiftY = sin(phase) * 0.35f

    val colors = listOf(
        Color(0xFFFF7EB3),
        Color(0xFFFFA896),
        Color(0xFFFFF3B8),
        Color(0xFFD2F5C8)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = colors,
                    start = Offset(200f + shiftX * 500f, 0f),
                    end = Offset(800f - shiftX * 500f, 1800f + shiftY * 400f)
                )
            ),
        content = content
    )
}

@Composable
fun OutlinedGameText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 42.sp,
    fillColor: Color = DeepPurpleText,
    outlineColor: Color = NeonCyan,
    strokeWidth: Float = 10f,
    italic: Boolean = false,
    textAlign: TextAlign = TextAlign.Center
) {
    val baseStyle = TextStyle(
        fontSize = fontSize,
        fontWeight = FontWeight.Black,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        textAlign = textAlign,
        letterSpacing = 1.5.sp
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = baseStyle.copy(
                color = outlineColor,
                drawStyle = Stroke(width = strokeWidth, join = StrokeJoin.Round)
            )
        )
        Text(
            text = text,
            style = baseStyle.copy(color = fillColor)
        )
    }
}

@Composable
fun MegatronButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 240.dp,
    height: Dp = 68.dp,
    backgroundBrush: Brush = Brush.horizontalGradient(
        listOf(Color(0xFFBDF794), Color(0xFFD8F9A8))
    ),
    textColor: Color = CrimsonAccent,
    fontSize: TextUnit = 26.sp,
    onSoundClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(backgroundBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    onSoundClick?.invoke()
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}
