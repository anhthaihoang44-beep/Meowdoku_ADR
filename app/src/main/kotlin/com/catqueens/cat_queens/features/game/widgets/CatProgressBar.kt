package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CatProgressBar(
    n: Int,
    completedRegions: Set<Int>,
    regionColors: List<Color>,
    modifier: Modifier = Modifier,
) {
    val catSize = when {
        n <= 5 -> 26.dp
        n <= 7 -> 20.dp
        else -> 15.dp
    }
    val horizontalMargin = if (n >= 8) 10.dp else 20.dp
    val horizontalPadding = if (n >= 8) 6.dp else 14.dp
    val innerPadding = if (n >= 8) 3.dp else 5.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalMargin, vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.95f),
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (regionIdx in 0 until n) {
                val isCompleted = completedRegions.contains(regionIdx)
                val color = regionColors[regionIdx % regionColors.size]

                val scale by animateFloatAsState(
                    targetValue = if (isCompleted) 1.15f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                    label = "catProgressScale",
                )
                val bgColor by animateColorAsState(
                    targetValue = if (isCompleted) color.copy(alpha = 0.28f) else Color.Gray.copy(alpha = 0.08f),
                    animationSpec = tween(250),
                    label = "catProgressBg",
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isCompleted) color else Color.Gray.copy(alpha = 0.30f),
                    animationSpec = tween(250),
                    label = "catProgressBorder",
                )

                Box(
                    modifier = Modifier
                        .scale(scale)
                        .then(
                            if (isCompleted) {
                                Modifier.shadow(
                                    elevation = 4.dp,
                                    shape = CircleShape,
                                    ambientColor = color,
                                    spotColor = color,
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clip(CircleShape)
                        .background(bgColor)
                        .border(
                            width = if (isCompleted) 2.2.dp else 1.0.dp,
                            color = borderColor,
                            shape = CircleShape,
                        )
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCompleted) {
                        CatFaceCanvas(size = catSize)
                    } else {
                        CatFaceCanvas(
                            size = catSize,
                            isSilhouette = true,
                            silhouetteColor = color.copy(alpha = 0.40f),
                        )
                    }
                }
            }
        }
    }
}
