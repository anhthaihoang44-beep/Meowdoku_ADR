package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

@Composable
fun RegionPatternCanvas(
    regionIndex: Int,
    patternColor: Color = Color(0x60FFFFFF),
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val pattern = regionIndex % 9
        val w = size.width
        val h = size.height
        val strokeWidth = 1.6f * density
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

        val clip = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = w,
                    bottom = h,
                    cornerRadius = CornerRadius(8f * density, 8f * density),
                )
            )
        }

        clipPath(clip) {
            when (pattern) {
                0 -> {
                    val rows = 3
                    val cols = 3
                    val dx = w / (cols + 1)
                    val dy = h / (rows + 1)
                    val r = max(1.8f * density, w * 0.05f)
                    for (rIdx in 1..rows) {
                        for (cIdx in 1..cols) {
                            drawCircle(
                                color = patternColor,
                                radius = r,
                                center = Offset(cIdx * dx, rIdx * dy),
                            )
                        }
                    }
                }
                1 -> {
                    val step = max(8f * density, w / 4f)
                    var d = -w
                    while (d <= w + h) {
                        drawLine(patternColor, Offset(d, 0f), Offset(d + h, h), strokeWidth, StrokeCap.Round)
                        d += step
                    }
                }
                2 -> {
                    val step = max(9f * density, w / 3.5f)
                    var x = step
                    while (x < w) {
                        drawLine(patternColor, Offset(x, 0f), Offset(x, h), strokeWidth, StrokeCap.Round)
                        x += step
                    }
                    var y = step
                    while (y < h) {
                        drawLine(patternColor, Offset(0f, y), Offset(w, y), strokeWidth, StrokeCap.Round)
                        y += step
                    }
                }
                3 -> {
                    val y1 = h * 0.35f
                    val y2 = h * 0.65f
                    val path1 = Path().apply { moveTo(0f, y1) }
                    val path2 = Path().apply { moveTo(0f, y2) }
                    val steps = max(16, w.toInt())
                    for (i in 0..steps) {
                        val x = (i.toFloat() / steps) * w
                        val sine = sin((x / w) * 2.0 * PI * 2.0).toFloat() * (h * 0.08f)
                        path1.lineTo(x, y1 + sine)
                        path2.lineTo(x, y2 + sine)
                    }
                    drawPath(path1, patternColor, style = stroke)
                    drawPath(path2, patternColor, style = stroke)
                }
                4 -> {
                    val triSize = max(5f * density, w * 0.16f)
                    fun drawTri(cx: Float, cy: Float) {
                        val path = Path().apply {
                            moveTo(cx, cy - triSize / 2f)
                            lineTo(cx + triSize / 2f, cy + triSize / 2f)
                            lineTo(cx - triSize / 2f, cy + triSize / 2f)
                            close()
                        }
                        drawPath(path, patternColor, style = stroke)
                    }
                    drawTri(w * 0.3f, h * 0.35f)
                    drawTri(w * 0.7f, h * 0.35f)
                    drawTri(w * 0.5f, h * 0.75f)
                }
                5 -> {
                    val step = h / 4f
                    val lineStroke = 2.0f * density
                    for (i in 1..3) {
                        val y = i * step
                        drawLine(patternColor, Offset(w * 0.15f, y), Offset(w * 0.85f, y), lineStroke, StrokeCap.Round)
                    }
                }
                6 -> {
                    val dSize = max(4.5f * density, w * 0.13f)
                    fun drawDiamond(cx: Float, cy: Float) {
                        val path = Path().apply {
                            moveTo(cx, cy - dSize)
                            lineTo(cx + dSize, cy)
                            lineTo(cx, cy + dSize)
                            lineTo(cx - dSize, cy)
                            close()
                        }
                        drawPath(path, patternColor, style = stroke)
                    }
                    drawDiamond(w * 0.5f, h * 0.28f)
                    drawDiamond(w * 0.26f, h * 0.72f)
                    drawDiamond(w * 0.74f, h * 0.72f)
                }
                7 -> {
                    val pSize = max(3.5f * density, w * 0.1f)
                    val plusStroke = 2.0f * density
                    fun drawPlus(cx: Float, cy: Float) {
                        drawLine(patternColor, Offset(cx - pSize, cy), Offset(cx + pSize, cy), plusStroke, StrokeCap.Round)
                        drawLine(patternColor, Offset(cx, cy - pSize), Offset(cx, cy + pSize), plusStroke, StrokeCap.Round)
                    }
                    drawPlus(w * 0.32f, h * 0.35f)
                    drawPlus(w * 0.68f, h * 0.35f)
                    drawPlus(w * 0.5f, h * 0.72f)
                }
                8 -> {
                    val center = Offset(w / 2f, h / 2f)
                    drawCircle(patternColor, radius = w * 0.15f, center = center, style = stroke)
                    drawCircle(patternColor, radius = w * 0.32f, center = center, style = stroke)
                }
            }
        }
    }
}
