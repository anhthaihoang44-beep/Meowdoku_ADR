package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import kotlin.math.max

/**
 * Adorable vector Tuxedo Cat face matching the MeowDoku art style.
 */
@Composable
fun CatFaceCanvas(
    size: Dp,
    modifier: Modifier = Modifier,
    hasCrown: Boolean = false,
    isSilhouette: Boolean = false,
    silhouetteColor: Color = Color(0x42000000),
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        if (isSilhouette) {
            val leftEar = Path().apply {
                moveTo(w * 0.18f, h * 0.42f)
                lineTo(w * 0.12f, h * 0.08f)
                lineTo(w * 0.44f, h * 0.22f)
                close()
            }
            drawPath(leftEar, color = silhouetteColor)

            val rightEar = Path().apply {
                moveTo(w * 0.82f, h * 0.42f)
                lineTo(w * 0.88f, h * 0.08f)
                lineTo(w * 0.56f, h * 0.22f)
                close()
            }
            drawPath(rightEar, color = silhouetteColor)

            val headW = w * 0.86f
            val headH = h * 0.76f
            drawRoundRect(
                color = silhouetteColor,
                topLeft = Offset(w * 0.5f - headW / 2f, h * 0.56f - headH / 2f),
                size = Size(headW, headH),
                cornerRadius = CornerRadius(w * 0.40f, w * 0.40f),
            )
            return@Canvas
        }

        val blackColor = Color(0xFF222226)
        val whiteColor = Color.White
        val pinkColor = Color(0xFFFFB6C1)
        val noseColor = Color(0xFFFF6584)
        val blushColor = Color(0xFFFF8DA1).copy(alpha = 0.45f)
        val whiskerColor = Color(0xFF4A4A4A)
        val whiskerStroke = max(1.0f, w * 0.035f)

        // 1. Outer Ears
        val leftEar = Path().apply {
            moveTo(w * 0.18f, h * 0.42f)
            lineTo(w * 0.12f, h * 0.08f)
            lineTo(w * 0.44f, h * 0.22f)
            close()
        }
        drawPath(leftEar, color = blackColor)

        val rightEar = Path().apply {
            moveTo(w * 0.82f, h * 0.42f)
            lineTo(w * 0.88f, h * 0.08f)
            lineTo(w * 0.56f, h * 0.22f)
            close()
        }
        drawPath(rightEar, color = blackColor)

        // Inner pink ears
        val leftInnerEar = Path().apply {
            moveTo(w * 0.22f, h * 0.38f)
            lineTo(w * 0.17f, h * 0.15f)
            lineTo(w * 0.38f, h * 0.24f)
            close()
        }
        drawPath(leftInnerEar, color = pinkColor)

        val rightInnerEar = Path().apply {
            moveTo(w * 0.78f, h * 0.38f)
            lineTo(w * 0.83f, h * 0.15f)
            lineTo(w * 0.62f, h * 0.24f)
            close()
        }
        drawPath(rightInnerEar, color = pinkColor)

        // 2. Head base
        val headW = w * 0.86f
        val headH = h * 0.76f
        drawRoundRect(
            color = blackColor,
            topLeft = Offset(w * 0.5f - headW / 2f, h * 0.56f - headH / 2f),
            size = Size(headW, headH),
            cornerRadius = CornerRadius(w * 0.40f, w * 0.40f),
        )

        // 3. White Muzzle / Face Blaze
        val muzzlePath = Path().apply {
            moveTo(w * 0.50f, h * 0.36f)
            quadraticTo(w * 0.36f, h * 0.46f, w * 0.22f, h * 0.62f)
            quadraticTo(w * 0.20f, h * 0.86f, w * 0.50f, h * 0.90f)
            quadraticTo(w * 0.80f, h * 0.86f, w * 0.78f, h * 0.62f)
            quadraticTo(w * 0.64f, h * 0.46f, w * 0.50f, h * 0.36f)
            close()
        }
        drawPath(muzzlePath, color = whiteColor)

        // 4. Eyes & Catchlights
        val eyeY = h * 0.50f
        val leftEyeX = w * 0.34f
        val rightEyeX = w * 0.66f
        val eyeRadius = w * 0.11f

        drawCircle(color = blackColor, radius = eyeRadius, center = Offset(leftEyeX, eyeY))
        drawCircle(color = blackColor, radius = eyeRadius, center = Offset(rightEyeX, eyeY))

        val catch1 = eyeRadius * 0.44f
        val catch2 = eyeRadius * 0.22f
        drawCircle(
            color = whiteColor,
            radius = catch1,
            center = Offset(leftEyeX - eyeRadius * 0.25f, eyeY - eyeRadius * 0.25f),
        )
        drawCircle(
            color = whiteColor,
            radius = catch2,
            center = Offset(leftEyeX + eyeRadius * 0.28f, eyeY + eyeRadius * 0.25f),
        )
        drawCircle(
            color = whiteColor,
            radius = catch1,
            center = Offset(rightEyeX - eyeRadius * 0.25f, eyeY - eyeRadius * 0.25f),
        )
        drawCircle(
            color = whiteColor,
            radius = catch2,
            center = Offset(rightEyeX + eyeRadius * 0.28f, eyeY + eyeRadius * 0.25f),
        )

        // 5. Cheek blush ovals
        val blushW = w * 0.16f
        val blushH = h * 0.10f
        drawOval(
            color = blushColor,
            topLeft = Offset(w * 0.22f - blushW / 2f, h * 0.66f - blushH / 2f),
            size = Size(blushW, blushH),
        )
        drawOval(
            color = blushColor,
            topLeft = Offset(w * 0.78f - blushW / 2f, h * 0.66f - blushH / 2f),
            size = Size(blushW, blushH),
        )

        // 6. Nose
        val nosePath = Path().apply {
            moveTo(w * 0.46f, h * 0.61f)
            lineTo(w * 0.54f, h * 0.61f)
            lineTo(w * 0.50f, h * 0.66f)
            close()
        }
        drawPath(nosePath, color = noseColor)

        // 7. Mouth (:3)
        val mouthStroke = Stroke(width = max(1.2f, w * 0.035f), cap = StrokeCap.Round)
        val mouthColor = Color(0xFF6A3B39)
        val mouthLeft = Path().apply {
            moveTo(w * 0.50f, h * 0.66f)
            quadraticTo(w * 0.44f, h * 0.74f, w * 0.38f, h * 0.71f)
        }
        val mouthRight = Path().apply {
            moveTo(w * 0.50f, h * 0.66f)
            quadraticTo(w * 0.56f, h * 0.74f, w * 0.62f, h * 0.71f)
        }
        drawPath(mouthLeft, color = mouthColor, style = mouthStroke)
        drawPath(mouthRight, color = mouthColor, style = mouthStroke)

        // 8. Whiskers
        val whiskerY = h * 0.66f
        drawLine(whiskerColor, Offset(w * 0.20f, whiskerY - h * 0.02f), Offset(w * 0.04f, whiskerY - h * 0.06f), whiskerStroke, StrokeCap.Round)
        drawLine(whiskerColor, Offset(w * 0.20f, whiskerY + h * 0.04f), Offset(w * 0.05f, whiskerY + h * 0.06f), whiskerStroke, StrokeCap.Round)
        drawLine(whiskerColor, Offset(w * 0.80f, whiskerY - h * 0.02f), Offset(w * 0.96f, whiskerY - h * 0.06f), whiskerStroke, StrokeCap.Round)
        drawLine(whiskerColor, Offset(w * 0.80f, whiskerY + h * 0.04f), Offset(w * 0.95f, whiskerY + h * 0.06f), whiskerStroke, StrokeCap.Round)

        // 9. Optional Crown
        if (hasCrown) {
            val crownPath = Path().apply {
                moveTo(w * 0.34f, h * 0.22f)
                lineTo(w * 0.30f, h * 0.08f)
                lineTo(w * 0.42f, h * 0.15f)
                lineTo(w * 0.50f, h * 0.04f)
                lineTo(w * 0.58f, h * 0.15f)
                lineTo(w * 0.70f, h * 0.08f)
                lineTo(w * 0.66f, h * 0.22f)
                close()
            }
            drawPath(crownPath, color = Color(0xFFFFD700))
            drawPath(crownPath, color = Color(0xFFE6A800), style = Stroke(width = max(1.0f, w * 0.03f)))
        }
    }
}
