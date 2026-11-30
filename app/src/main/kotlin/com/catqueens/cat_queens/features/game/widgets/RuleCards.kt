package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catqueens.cat_queens.core.theme.AppColors

@Composable
fun RuleCards(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RuleCard(
            text = "1 cat per color",
            modifier = Modifier.weight(1f),
        ) {
            Mini3x3Grid(
                centerColor = Color(0xFFF8B4D0),
                otherColor = Color(0xFF6BBBE8),
                centerContent = { CatFaceCanvas(size = 9.dp) },
            )
        }

        RuleCard(
            text = "1 cat per row & col",
            modifier = Modifier.weight(1f),
        ) {
            Mini3x3Grid(
                centerColor = Color(0xFFE5BB43),
                centerContent = { CatFaceCanvas(size = 9.dp) },
                otherContent = {
                    RoundedCrossCanvas(color = Color.White, size = 7.dp, strokeRatio = 0.30f)
                },
            )
        }

        RuleCard(
            text = "Cats cannot touch",
            modifier = Modifier.weight(1f),
        ) {
            Mini3x3Grid(
                centerColor = Color(0xFFA9D893),
                centerContent = { CatFaceCanvas(size = 9.dp) },
                otherContent = {
                    RoundedCrossCanvas(color = Color(0xFFFF6E40), size = 7.dp, strokeRatio = 0.30f)
                },
            )
        }
    }
}

@Composable
private fun RuleCard(
    text: String,
    modifier: Modifier = Modifier,
    miniGrid: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.90f),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            miniGrid()
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontSize = 10.sp,
                lineHeight = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary,
            )
        }
    }
}

@Composable
private fun Mini3x3Grid(
    centerColor: Color = Color(0xFFF0932B),
    otherColor: Color = Color(0xFFE0D7CE),
    centerContent: (@Composable () -> Unit)? = null,
    otherContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier.size(38.dp),
        verticalArrangement = Arrangement.spacedBy(1.5.dp),
    ) {
        for (r in 0 until 3) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(1.5.dp),
            ) {
                for (c in 0 until 3) {
                    val isCenter = (r == 1 && c == 1)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (isCenter) centerColor else otherColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isCenter) {
                            centerContent?.invoke()
                        } else {
                            otherContent?.invoke()
                        }
                    }
                }
            }
        }
    }
}
