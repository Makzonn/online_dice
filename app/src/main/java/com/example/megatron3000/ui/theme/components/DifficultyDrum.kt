package com.example.megatron3000.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.megatron3000.model.Difficulty
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Барабан револьвера для выбора сложности:
 * поддерживает резкую прокрутку с инерцией и магнитную доводку ближайшего пункта строго в центр.
 */
@Composable
fun DifficultyDrumSelector(
    selectedDifficulty: Difficulty,
    onDifficultySelected: (Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    val difficulties = Difficulty.entries // [HARD, MEDIUM, EASY]
    val initialIndex = difficulties.indexOf(selectedDifficulty).coerceAtLeast(0)

    val density = LocalDensity.current
    val stepPx = with(density) { 58.dp.toPx() }
    val cylinderRadiusPx = with(density) { 82.dp.toPx() }

    // Позиция вращения в условных единицах (шагах)
    val rotationOffset = remember { Animatable(initialIndex.toFloat()) }
    val coroutineScope = rememberCoroutineScope()

    // Магнитная фиксация к ближайшему целому индексу
    suspend fun snapToNearest() {
        val targetIndex = rotationOffset.value.roundToInt()
        rotationOffset.animateTo(
            targetValue = targetIndex.toFloat(),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        val normalizedIndex = ((targetIndex % difficulties.size) + difficulties.size) % difficulties.size
        onDifficultySelected(difficulties[normalizedIndex])
    }

    Box(
        modifier = modifier
            .width(260.dp)
            .height(185.dp)
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    coroutineScope.launch {
                        rotationOffset.snapTo(rotationOffset.value - delta / stepPx)
                    }
                },
                onDragStopped = { velocity ->
                    coroutineScope.launch {
                        // Если пользователь сильно крутанул барабан — запускаем инерцию, затем фиксируем по центру
                        if (abs(velocity) > 150f) {
                            rotationOffset.animateDecay(
                                initialVelocity = -velocity / stepPx,
                                animationSpec = exponentialDecay(frictionMultiplier = 2.2f)
                            )
                        }
                        snapToNearest()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Отрисовываем слоты барабана вокруг текущего положения
        val centerIndex = rotationOffset.value.roundToInt()
        for (slot in (centerIndex - 2)..(centerIndex + 2)) {
            val diff = slot - rotationOffset.value
            val angleRad = (diff * 0.65f).coerceIn((-PI / 2).toFloat(), (PI / 2).toFloat())

            // 3D-проекция барабана
            val translateY = sin(angleRad) * cylinderRadiusPx
            val depthFactor = cos(angleRad).coerceIn(0f, 1f)
            val scale = 0.72f + 0.30f * depthFactor
            val alpha = (0.35f + 0.65f * depthFactor).coerceIn(0f, 1f)

            val itemIndex = ((slot % difficulties.size) + difficulties.size) % difficulties.size
            val difficulty = difficulties[itemIndex]
            val isCentered = abs(diff) < 0.35f

            DifficultySlotCard(
                difficulty = difficulty,
                isSelected = isCentered,
                modifier = Modifier
                    .graphicsLayer {
                        translationY = translateY
                        rotationX = -diff * 24f
                    }
                    .scale(scale)
                    .alpha(alpha)
            )
        }
    }
}

@Composable
private fun DifficultySlotCard(
    difficulty: Difficulty,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val brush = when (difficulty) {
        Difficulty.HARD -> Brush.horizontalGradient(
            listOf(Color(0xFFF68BA6), Color(0xFFE77593))
        )
        Difficulty.MEDIUM -> Brush.horizontalGradient(
            listOf(Color(0xFFFFB142), Color(0xFFFFCC5C))
        )
        Difficulty.EASY -> Brush.horizontalGradient(
            listOf(Color(0xFF7BE495), Color(0xFFA8F59B))
        )
    }

    val textColor = when (difficulty) {
        Difficulty.HARD -> Color(0xFF7D2E68)
        Difficulty.MEDIUM -> Color(0xFF2874A6)
        Difficulty.EASY -> Color(0xFF3E4E5E)
    }

    Box(
        modifier = modifier
            .width(if (isSelected) 236.dp else 206.dp)
            .height(if (isSelected) 50.dp else 40.dp)
            .shadow(if (isSelected) 8.dp else 2.dp, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .background(brush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = difficulty.title,
            color = textColor,
            fontSize = if (isSelected) 22.sp else 17.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
            letterSpacing = 1.sp
        )
    }
}
