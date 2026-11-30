package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class StarParticle(
    val angle: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val rotationSpeed: Float,
)

@Composable
fun SparkleBurstEffect(
    centerPx: Offset,
    scoreText: String = "+100",
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    val density = LocalDensity.current.density
    val particles = remember {
        val rng = Random.Default
        List(10) { index ->
            val angle = (index / 10f) * 2f * PI.toFloat() + rng.nextFloat() * 0.4f
            val speed = (35f + rng.nextFloat() * 45f) * density
            val size = (10f + rng.nextFloat() * 12f) * density
            val color = when (index % 3) {
                0 -> Color.White
                1 -> Color(0xFFFFD54F)
                else -> Color(0xFFFFB300)
            }
            StarParticle(
                angle = angle,
                speed = speed,
                size = size,
                color = color,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 4f,
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(900))
        onComplete()
    }

    val t = progress.value
    val ease = FastOutSlowInEasing.transform(t)
    val fadeOut = (1f - t).coerceIn(0f, 1f)
    val scoreOffsetYPx = -50f * density * ease
    val scoreScale = 0.5f + 0.8f * ((t * 2f).coerceIn(0f, 1f))

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (p in particles) {
                val dist = p.speed * ease
                val px = centerPx.x + cos(p.angle) * dist
                val py = centerPx.y + sin(p.angle) * dist
                val currentSize = p.size * (1f - t * 0.4f)
                val r = currentSize * 0.5f
                val inner = r * 0.28f

                translate(left = px, top = py) {
                    rotate(degrees = ((p.angle + p.rotationSpeed * t) * 180f / PI.toFloat()), pivot = Offset.Zero) {
                        val star = Path()
                        for (i in 0 until 4) {
                            val a1 = i * PI.toFloat() / 2f
                            val a2 = a1 + PI.toFloat() / 4f
                            if (i == 0) {
                                star.moveTo(cos(a1) * r, sin(a1) * r)
                            } else {
                                star.lineTo(cos(a1) * r, sin(a1) * r)
                            }
                            star.lineTo(cos(a2) * inner, sin(a2) * inner)
                        }
                        star.close()
                        drawPath(star, color = p.color.copy(alpha = fadeOut))
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (centerPx.x - 40f * density).roundToInt(),
                        y = (centerPx.y + scoreOffsetYPx - 20f * density).roundToInt(),
                    )
                }
                .alpha((fadeOut * 1.5f).coerceIn(0f, 1f))
                .scale(scoreScale)
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .background(Color(0xFFFFF8E1).copy(alpha = 0.95f), RoundedCornerShape(12.dp))
                .border(1.5.dp, Color(0xFFFFB300), RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                text = scoreText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFE65100),
                    shadow = Shadow(color = Color.White, blurRadius = 4f),
                ),
            )
        }
    }
}
