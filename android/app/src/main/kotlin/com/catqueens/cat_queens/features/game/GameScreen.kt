package com.catqueens.cat_queens.features.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catqueens.cat_queens.core.storage.ProgressRepository
import com.catqueens.cat_queens.core.storage.SettingsRepository
import com.catqueens.cat_queens.core.storage.StreakRepository
import com.catqueens.cat_queens.core.theme.AppColors
import com.catqueens.cat_queens.domain.generator.LevelGenerator
import com.catqueens.cat_queens.features.game.controllers.GameController
import com.catqueens.cat_queens.features.game.models.GameStatus
import com.catqueens.cat_queens.features.game.widgets.BoardView
import com.catqueens.cat_queens.features.game.widgets.BoosterRow
import com.catqueens.cat_queens.features.game.widgets.CatProgressBar
import com.catqueens.cat_queens.features.game.widgets.GameHeader
import com.catqueens.cat_queens.features.game.widgets.GameOverDialog
import com.catqueens.cat_queens.features.game.widgets.RuleCards
import com.catqueens.cat_queens.features.game.widgets.WinDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    initialLevel: Int,
    progressRepo: ProgressRepository,
    streakRepo: StreakRepository,
    settingsRepo: SettingsRepository,
    snackbarHostState: SnackbarHostState,
    onBackToHome: () -> Unit,
) {
    BackHandler { onBackToHome() }

    var currentLevel by remember(initialLevel) { mutableIntStateOf(initialLevel) }
    var showQuickSettings by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val controller = remember(currentLevel) {
        val level = LevelGenerator.generateLevel(levelNumber = currentLevel)
        GameController(
            initialLevel = level,
            progressRepo = progressRepo,
            streakRepo = streakRepo,
        )
    }

    DisposableEffect(controller) {
        onDispose {
            controller.dispose()
        }
    }

    val state by controller.state.collectAsState()
    val settings by settingsRepo.settingsFlow.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .safeDrawingPadding(),
    ) {
        GameHeader(
            levelNumber = currentLevel,
            score = state.score,
            lives = state.lives,
            maxLives = state.maxLives,
            onBack = onBackToHome,
            onSettings = { showQuickSettings = true },
        )

        RuleCards()

        CatProgressBar(
            n = state.level.n,
            completedRegions = state.completedRegions,
            regionColors = AppColors.RegionColors,
        )

        if (state.hintExplanation != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFFFB74D), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "💡", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = state.hintExplanation!!,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.ScoreOrange,
                )
            }
        }

        BoardView(
            state = state,
            regionColors = AppColors.RegionColors,
            showPattern = settings.patternMode,
            onTapCell = { pos -> controller.tapCell(pos) },
            onDoubleTapCell = { pos -> controller.doubleTapCell(pos) },
            onDragCell = { pos -> controller.dragMarkX(pos) },
            modifier = Modifier.weight(1f),
        )

        BoosterRow(
            autoPlaceCount = state.autoPlaceRemaining,
            hintCount = state.hintsRemaining,
            onAutoPlace = {
                val success = controller.useAutoPlace()
                if (!success && state.autoPlaceRemaining <= 0) {
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar("No Auto Place boosters remaining!")
                    }
                }
            },
            onHint = {
                val success = controller.useHint()
                if (!success && state.hintsRemaining <= 0) {
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar("No Hint boosters remaining!")
                    }
                }
            },
            onUndoLocked = {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar("Undo booster unlocks at Level 21")
                }
            },
        )
    }

    if (state.status == GameStatus.WON) {
        WinDialog(
            levelNumber = currentLevel,
            score = state.score,
            elapsedSeconds = state.elapsedSeconds,
            onNextLevel = { currentLevel += 1 },
            onReplay = { controller.restartLevel() },
        )
    } else if (state.status == GameStatus.LOST) {
        GameOverDialog(
            levelNumber = currentLevel,
            onRetry = { controller.restartLevel() },
            onHome = onBackToHome,
        )
    }

    if (showQuickSettings) {
        ModalBottomSheet(
            onDismissRequest = { showQuickSettings = false },
            containerColor = AppColors.Background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Game Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-fill X",
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextPrimary,
                        )
                        Text(
                            text = "Automatically cross out invalid cells when placing a cat",
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary,
                        )
                    }
                    Switch(
                        checked = state.autoXAfterQueen,
                        onCheckedChange = { controller.toggleAutoX(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AppColors.Primary,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pattern Mode",
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextPrimary,
                        )
                        Text(
                            text = "Colorblind friendly region patterns on board",
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary,
                        )
                    }
                    Switch(
                        checked = settings.patternMode,
                        onCheckedChange = { settingsRepo.setPatternMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AppColors.Primary,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedButton(
                    onClick = {
                        showQuickSettings = false
                        controller.restartLevel()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AppColors.TextPrimary),
                ) {
                    Text(
                        text = "Replay This Level",
                        color = AppColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
