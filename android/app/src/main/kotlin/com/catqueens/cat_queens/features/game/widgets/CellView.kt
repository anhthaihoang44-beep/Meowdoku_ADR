package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.catqueens.cat_queens.domain.level.CellPos
import com.catqueens.cat_queens.features.game.models.CellMark
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CellView(
    pos: CellPos,
    n: Int,
    regionColor: Color,
    regionIndex: Int,
    showPattern: Boolean,
    mark: CellMark,
    isGiven: Boolean,
    isError: Boolean,
    errorKey: Int,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val radius = when {
        n <= 5 -> 12.dp
        n <= 7 -> 10.dp
        else -> 7.dp
    }
    val shape = RoundedCornerShape(radius)

    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(isError, errorKey) {
        if (isError) {
            shakeAnim.snapTo(0f)
            shakeAnim.animateTo(1f, animationSpec = tween(400))
        } else {
            shakeAnim.snapTo(0f)
        }
    }

    val dx = if (shakeAnim.isRunning && shakeAnim.value > 0f && shakeAnim.value < 1f) {
        sin(shakeAnim.value * 5.0 * PI).toFloat() * (1f - shakeAnim.value) * 8f
    } else {
        0f
    }

    val bgColor by animateColorAsState(
        targetValue = if (isError) Color(0xFFFFCDD2) else regionColor,
        animationSpec = tween(180),
        label = "cellBg",
    )
    val borderColor = when {
        isError -> Color(0xFFD32F2F)
        isHighlighted -> Color(0xFFFF9800)
        else -> Color.White.copy(alpha = 0.35f)
    }
    val borderWidth = if (isError || isHighlighted) 2.5.dp else 1.2.dp

    val shadowModifier = when {
        isHighlighted -> Modifier.shadow(
            elevation = 8.dp,
            shape = shape,
            ambientColor = Color(0xFFFF9800),
            spotColor = Color(0xFFFF9800),
        )
        isError -> Modifier.shadow(
            elevation = 6.dp,
            shape = shape,
            ambientColor = Color(0xFFD32F2F),
            spotColor = Color(0xFFD32F2F),
        )
        else -> Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer { translationX = dx * density }
            .then(shadowModifier)
            .clip(shape)
            .background(bgColor)
            .border(borderWidth, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (showPattern) {
            RegionPatternCanvas(regionIndex = regionIndex, modifier = Modifier.fillMaxSize())
        }

        when (mark) {
            CellMark.QUEEN -> {
                val catSize = when {
                    n <= 5 -> 38.dp
                    n <= 7 -> 30.dp
                    else -> 24.dp
                }
                val scaleAnim = remember(pos) { Animatable(0.2f) }
                LaunchedEffect(mark, pos) {
                    scaleAnim.snapTo(0.2f)
                    scaleAnim.animateTo(
                        1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                    )
                }
                CatFaceCanvas(
                    size = catSize,
                    hasCrown = isGiven,
                    modifier = Modifier.scale(scaleAnim.value),
                )
            }
            CellMark.X_MARK -> {
                val xSize = when {
                    n <= 5 -> 26.dp
                    n <= 7 -> 20.dp
                    else -> 16.dp
                }
                val scaleAnim = remember(pos) { Animatable(0.3f) }
                LaunchedEffect(mark, pos) {
                    scaleAnim.snapTo(0.3f)
                    scaleAnim.animateTo(1.0f, animationSpec = tween(180))
                }
                RoundedCrossCanvas(
                    color = Color(0xFFFF6E40),
                    size = xSize,
                    modifier = Modifier.scale(scaleAnim.value),
                )
            }
            CellMark.AUTO_X_MARK -> {
                val xSize = when {
                    n <= 5 -> 26.dp
                    n <= 7 -> 20.dp
                    else -> 16.dp
                }
                val scaleAnim = remember(pos) { Animatable(0.2f) }
                LaunchedEffect(mark, pos) {
                    scaleAnim.snapTo(0.2f)
                    scaleAnim.animateTo(1.0f, animationSpec = tween(220))
                }
                RoundedCrossCanvas(
                    color = Color.White,
                    size = xSize,
                    modifier = Modifier.scale(scaleAnim.value),
                )
            }
            CellMark.EMPTY -> Unit
        }
    }
}
