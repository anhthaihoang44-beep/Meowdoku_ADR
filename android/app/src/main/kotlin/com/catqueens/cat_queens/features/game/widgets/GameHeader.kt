package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catqueens.cat_queens.core.theme.AppColors

@Composable
fun GameHeader(
    levelNumber: Int,
    score: Int,
    lives: Int,
    maxLives: Int,
    onBack: () -> Unit,
    onSettings: () -> Unit,
) {
    val scoreScale = remember { Animatable(1f) }
    LaunchedEffect(score) {
        scoreScale.snapTo(1.25f)
        scoreScale.animateTo(1.0f, animationSpec = tween(300, easing = FastOutSlowInEasing))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderCircleButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Level $levelNumber",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.TextPrimary,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Score $score",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.ScoreOrange,
                    modifier = Modifier.scale(scoreScale.value),
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(text = "✨", fontSize = 10.sp)
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 3.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(maxLives) { index ->
                    val isAlive = index < lives
                    val lifeScale by animateFloatAsState(
                        targetValue = if (isAlive) 1.0f else 0.85f,
                        animationSpec = tween(250),
                        label = "lifeScale",
                    )
                    val lifeAlpha by animateFloatAsState(
                        targetValue = if (isAlive) 1.0f else 0.25f,
                        animationSpec = tween(250),
                        label = "lifeAlpha",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 1.5.dp)
                            .scale(lifeScale)
                            .alpha(lifeAlpha),
                    ) {
                        FishBiscuitCanvas(size = 16.dp)
                    }
                }
            }
        }

        HeaderCircleButton(
            icon = Icons.Rounded.Settings,
            contentDescription = "Settings",
            onClick = onSettings,
        )
    }
}

@Composable
private fun HeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .shadow(elevation = 2.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = AppColors.TextPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}
