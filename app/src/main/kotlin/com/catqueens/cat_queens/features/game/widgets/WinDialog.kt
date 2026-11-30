package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.catqueens.cat_queens.core.audio.SoundService
import com.catqueens.cat_queens.core.theme.AppColors
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val x: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val rotation: Float,
    val rotationSpeed: Float,
    val swingFreq: Float,
    val swingAmp: Float,
)

@Composable
fun WinDialog(
    levelNumber: Int,
    score: Int,
    elapsedSeconds: Int,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
) {
    LaunchedEffect(Unit) {
        SoundService.playWin()
    }

    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60
    val timeStr = "$minutes:${seconds.toString().padLeft(2, '0')}"

    val transition = rememberInfiniteTransition(label = "winAnim")
    val raysProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "raysRotation",
    )
    val confettiProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confettiFall",
    )

    val confetti = remember {
        val rng = Random.Default
        val colors = listOf(
            Color(0xFFFF5252),
            Color(0xFF448AFF),
            Color(0xFFFFD740),
            Color(0xFF69F0AE),
            Color(0xFFFF7043),
            Color(0xFFE040FB),
        )
        List(40) { index ->
            ConfettiPiece(
                x = rng.nextFloat(),
                speed = 0.3f + rng.nextFloat() * 0.7f,
                size = 7f + rng.nextFloat() * 7f,
                color = colors[index % colors.size],
                rotation = rng.nextFloat() * 2f * PI.toFloat(),
                rotationSpeed = (rng.nextFloat() - 0.5f) * 6f,
                swingFreq = 2f + rng.nextFloat() * 3f,
                swingAmp = 0.05f + rng.nextFloat() * 0.08f,
            )
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            // 1. Rotating Sunburst Rays
            Canvas(modifier = Modifier.size(420.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.width / 2f
                val count = 16
                val sweep = 360f / count
                rotate(degrees = raysProgress * 360f, pivot = center) {
                    for (i in 0 until count step 2) {
                        val path = Path().apply {
                            moveTo(center.x, center.y)
                            arcTo(
                                rect = androidx.compose.ui.geometry.Rect(
                                    center.x - radius,
                                    center.y - radius,
                                    center.x + radius,
                                    center.y + radius,
                                ),
                                startAngleDegrees = i * sweep,
                                sweepAngleDegrees = sweep,
                                forceMoveTo = false,
                            )
                            close()
                        }
                        drawPath(path, color = Color(0xFFFFD54F).copy(alpha = 0.22f))
                    }
                }
            }

            // 2. Falling Confetti
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (c in confetti) {
                    val y = ((confettiProgress * c.speed + c.x) % 1f) * (size.height + 40f) - 20f
                    val x = (c.x + sin(confettiProgress * 2f * PI.toFloat() * c.swingFreq) * c.swingAmp) * size.width
                    val pieceW = c.size * density
                    val pieceH = c.size * 0.55f * density
                    translate(left = x, top = y) {
                        rotate(
                            degrees = ((c.rotation + confettiProgress * 2f * PI.toFloat() * c.rotationSpeed) * 180f / PI.toFloat()),
                            pivot = Offset.Zero,
                        ) {
                            drawRoundRect(
                                color = c.color,
                                topLeft = Offset(-pieceW / 2f, -pieceH / 2f),
                                size = Size(pieceW, pieceH),
                                cornerRadius = CornerRadius(2f * density, 2f * density),
                            )
                        }
                    }
                }
            }

            // 3. Central Celebration Card
            Column(
                modifier = Modifier
                    .width(320.dp)
                    .shadow(16.dp, RoundedCornerShape(32.dp))
                    .background(AppColors.CardCream, RoundedCornerShape(32.dp))
                    .border(3.dp, Color(0xFFFFE0B2), RoundedCornerShape(32.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Awesome!",
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = AppColors.AccentOrange,
                        shadow = Shadow(
                            color = Color(0xFFBF360C),
                            offset = Offset(0f, 3f),
                            blurRadius = 4f,
                        ),
                    ),
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Cheering Cat Illustration
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFE082).copy(alpha = 0.8f),
                                        Color(0xFFFFCA28).copy(alpha = 0f),
                                    )
                                ),
                                shape = CircleShape,
                            ),
                    )
                    CatFaceCanvas(size = 88.dp, hasCrown = true)
                    Text(
                        text = "✨",
                        fontSize = 22.sp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(y = 10.dp),
                    )
                    Text(
                        text = "👍",
                        fontSize = 24.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = 2.dp, y = (-12).dp),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Tricky puzzle, but you\nsolved it beautifully!",
                    textAlign = TextAlign.Center,
                    fontSize = 15.sp,
                    lineHeight = 19.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF8D5B4C),
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Score & Time Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF3E0), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFFFCC80), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatColumn(label = "Score", value = "+$score", color = AppColors.ScoreOrange)
                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .height(26.dp)
                            .background(Color(0xFFFFCC80)),
                    )
                    StatColumn(label = "Time", value = timeStr, color = Color(0xFF5C6BC0))
                }
                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        SoundService.playClick()
                        onNextLevel()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.AccentOrange,
                        contentColor = Color.White,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                ) {
                    Text(
                        text = "Next Level",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        SoundService.playClick()
                        onReplay()
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = "Replay",
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Replay",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF9E9E9E),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = AppColors.TextMutedBrown,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            color = color,
        )
    }
}

private fun String.padLeft(length: Int, padChar: Char): String =
    padStart(length, padChar)
