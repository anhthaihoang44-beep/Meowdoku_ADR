package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RoundedCrossCanvas(
    color: Color,
    size: Dp = 24.dp,
    strokeRatio: Float = 0.26f,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val strokeWidth = this.size.width * strokeRatio
        val padding = strokeWidth * 0.55f
        drawLine(
            color = color,
            start = Offset(padding, padding),
            end = Offset(this.size.width - padding, this.size.height - padding),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(this.size.width - padding, padding),
            end = Offset(padding, this.size.height - padding),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}
