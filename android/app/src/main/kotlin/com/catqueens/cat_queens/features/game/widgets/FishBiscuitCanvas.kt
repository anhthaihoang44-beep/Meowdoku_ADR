package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

@Composable
fun FishBiscuitCanvas(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = size * 1.3f, height = size)) {
        val w = this.size.width
        val h = this.size.height

        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.5f)
            quadraticTo(w * 0.35f, h * 0.05f, w * 0.70f, h * 0.30f)
            lineTo(w * 0.95f, h * 0.10f)
            quadraticTo(w * 0.85f, h * 0.50f, w * 0.95f, h * 0.90f)
            lineTo(w * 0.70f, h * 0.70f)
            quadraticTo(w * 0.35f, h * 0.95f, w * 0.15f, h * 0.5f)
            close()
        }

        drawPath(path, color = Color(0xFFFFB300))
        drawPath(path, color = Color(0xFFE68A00), style = Stroke(width = 1.2f * density))

        drawCircle(
            color = Color(0xFF4E342E),
            radius = w * 0.05f,
            center = Offset(w * 0.30f, h * 0.40f),
        )

        val detailStroke = Stroke(width = 1.0f * density, cap = StrokeCap.Round)
        val detailColor = Color(0xFF5D4037)
        val smilePath = Path().apply {
            moveTo(w * 0.18f, h * 0.55f)
            quadraticTo(w * 0.24f, h * 0.65f, w * 0.28f, h * 0.58f)
        }
        drawPath(smilePath, color = detailColor, style = detailStroke)

        val finPath = Path().apply {
            moveTo(w * 0.48f, h * 0.50f)
            quadraticTo(w * 0.56f, h * 0.65f, w * 0.46f, h * 0.70f)
        }
        drawPath(finPath, color = detailColor, style = detailStroke)
    }
}
