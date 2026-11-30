package com.catqueens.cat_queens.features.game.widgets

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catqueens.cat_queens.core.audio.SoundService
import com.catqueens.cat_queens.domain.level.CellPos
import com.catqueens.cat_queens.features.game.models.GameState
import com.catqueens.cat_queens.features.game.models.GameStatus
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.hypot

private data class ActiveBurst(
    val id: Long,
    val pos: CellPos,
    val scoreText: String,
)

@Composable
fun BoardView(
    state: GameState,
    regionColors: List<Color>,
    showPattern: Boolean,
    onTapCell: (CellPos) -> Unit,
    onDoubleTapCell: (CellPos) -> Unit,
    onDragCell: (CellPos) -> Unit,
    modifier: Modifier = Modifier,
) {
    val n = state.level.n
    val activeBursts = remember { mutableStateListOf<ActiveBurst>() }
    var showGreatBanner by remember { mutableStateOf(false) }
    var lastObservedSuccess by remember { mutableStateOf<CellPos?>(null) }
    var lastTapTimeMs by remember { mutableLongStateOf(0L) }
    var lastTappedCell by remember { mutableStateOf<CellPos?>(null) }

    val currentOnTapCell by rememberUpdatedState(onTapCell)
    val currentOnDoubleTapCell by rememberUpdatedState(onDoubleTapCell)
    val currentOnDragCell by rememberUpdatedState(onDragCell)

    LaunchedEffect(state.level.levelNumber) {
        activeBursts.clear()
        lastObservedSuccess = null
        showGreatBanner = false
        lastTapTimeMs = 0L
        lastTappedCell = null
    }

    LaunchedEffect(state.lastSuccessCell, state.level.levelNumber) {
        val cell = state.lastSuccessCell
        if (cell != null && cell != lastObservedSuccess) {
            lastObservedSuccess = cell
            activeBursts.add(
                ActiveBurst(
                    id = System.nanoTime(),
                    pos = cell,
                    scoreText = if (state.status == GameStatus.WON) "+${state.score}" else "+100",
                )
            )
            showGreatBanner = true
        } else if (cell == null) {
            lastObservedSuccess = null
            showGreatBanner = false
        }
    }

    LaunchedEffect(showGreatBanner) {
        if (showGreatBanner) {
            delay(1400L)
            showGreatBanner = false
        }
    }

    val bannerScale by animateFloatAsState(
        targetValue = if (showGreatBanner) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "greatBannerScale",
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 6.dp,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
            ) {
                val density = LocalDensity.current
                val boardWidthPx = with(density) { maxWidth.toPx() }
                val cellSpacingDp = when {
                    n <= 5 -> 6.dp
                    n <= 7 -> 4.5.dp
                    else -> 3.dp
                }
                val cellSpacingPx = with(density) { cellSpacingDp.toPx() }
                val totalSpacingPx = cellSpacingPx * (n - 1)
                val cellSizePx = (boardWidthPx - totalSpacingPx) / n

                fun cellAt(offset: Offset): CellPos? {
                    val step = cellSizePx + cellSpacingPx
                    if (step <= 0f) return null
                    val c = floor(offset.x / step).toInt()
                    val r = floor(offset.y / step).toInt()
                    return if (r in 0 until n && c in 0 until n) CellPos(r, c) else null
                }

                fun handleTap(pos: CellPos) {
                    val now = System.currentTimeMillis()
                    if (lastTappedCell == pos && (now - lastTapTimeMs) < 320L) {
                        lastTapTimeMs = 0L
                        lastTappedCell = null
                        currentOnDoubleTapCell(pos)
                    } else {
                        lastTapTimeMs = now
                        lastTappedCell = pos
                        SoundService.playTap()
                        currentOnTapCell(pos)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(state.level.levelNumber, n, boardWidthPx) {
                                val touchSlop = viewConfiguration.touchSlop
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val startPos = down.position
                                    val startCell = cellAt(startPos)
                                    var isDragging = false
                                    var lastDraggedCell: CellPos? = null

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull() ?: break
                                        if (!change.pressed) {
                                            if (!isDragging && startCell != null) {
                                                handleTap(startCell)
                                            }
                                            break
                                        }
                                        val currentCell = cellAt(change.position)
                                        val dist = hypot(
                                            change.position.x - startPos.x,
                                            change.position.y - startPos.y,
                                        )
                                        if (!isDragging && (dist > touchSlop || (currentCell != null && currentCell != startCell))) {
                                            isDragging = true
                                            if (startCell != null) {
                                                lastDraggedCell = startCell
                                                SoundService.playTap()
                                                currentOnDragCell(startCell)
                                            }
                                        }
                                        if (isDragging && currentCell != null && currentCell != lastDraggedCell) {
                                            lastDraggedCell = currentCell
                                            SoundService.playTap()
                                            currentOnDragCell(currentCell)
                                        }
                                    }
                                }
                            },
                        verticalArrangement = Arrangement.spacedBy(cellSpacingDp),
                    ) {
                        for (r in 0 until n) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(cellSpacingDp),
                            ) {
                                for (c in 0 until n) {
                                    key(state.level.levelNumber, r, c) {
                                        val pos = CellPos(r, c)
                                        val reg = state.level.getRegionAt(pos)
                                        val color = regionColors[reg % regionColors.size]
                                        val mark = state.getMarkAt(pos)
                                        val isGiven = state.isGiven(pos)
                                        val isError = state.lastErrorCell == pos
                                        val isHighlighted = state.highlightedCell == pos

                                        CellView(
                                            pos = pos,
                                            n = n,
                                            regionColor = color,
                                            regionIndex = reg,
                                            showPattern = showPattern,
                                            mark = mark,
                                            isGiven = isGiven,
                                            isError = isError,
                                            errorKey = state.errorKey,
                                            isHighlighted = isHighlighted,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize(),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    activeBursts.toList().forEach { burst ->
                        val cx = burst.pos.col * (cellSizePx + cellSpacingPx) + cellSizePx / 2f
                        val cy = burst.pos.row * (cellSizePx + cellSpacingPx) + cellSizePx / 2f
                        SparkleBurstEffect(
                            centerPx = Offset(cx, cy),
                            scoreText = burst.scoreText,
                            onComplete = {
                                activeBursts.removeAll { it.id == burst.id }
                            },
                        )
                    }

                    if (showGreatBanner) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-8).dp, y = (-14).dp)
                                .scale(bannerScale)
                                .shadow(4.dp, RoundedCornerShape(16.dp))
                                .background(Color(0xFF4CAF50), RoundedCornerShape(16.dp))
                                .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "✨ ", fontSize = 12.sp)
                            Text(
                                text = "Great!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}
