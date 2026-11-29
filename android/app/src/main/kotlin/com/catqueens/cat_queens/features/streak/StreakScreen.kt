package com.catqueens.cat_queens.features.streak

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catqueens.cat_queens.core.storage.GameProgress
import com.catqueens.cat_queens.core.storage.StreakInfo
import com.catqueens.cat_queens.core.theme.AppColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreakScreen(
    streakInfo: StreakInfo,
    progress: GameProgress,
    snackbarHostState: SnackbarHostState,
    onBackToHome: () -> Unit,
    onPlayLevel: (Int) -> Unit,
    onOpenDaily: () -> Unit,
) {
    BackHandler { onBackToHome() }

    val scope = rememberCoroutineScope()
    val currentLevel = if (progress.highestLevelUnlocked > 0) progress.highestLevelUnlocked else progress.currentLevel
    val isDailyUnlocked = progress.highestLevelUnlocked > 25

    val now = LocalDate.now()
    val todayStr = now.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val hasPlayedToday = streakInfo.lastPlayedDate == todayStr
    val todayWeekdayIndex = now.dayOfWeek.value - 1 // 0..6 (Mon..Sun)
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.WarmCream)
            .safeDrawingPadding(),
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "Daily Streak",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = AppColors.TextBrown,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackToHome) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = AppColors.TextBrown,
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.Transparent,
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Yarn Ball & Feathers
            Box(
                modifier = Modifier.size(width = 140.dp, height = 120.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFB74D).copy(alpha = 0.25f)),
                )
                Text(
                    text = "🪶",
                    fontSize = 44.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 12.dp, y = 15.dp),
                )
                Text(text = "🧶", fontSize = 78.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "${streakInfo.currentStreak}",
                fontSize = 64.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.AccentOrange,
                lineHeight = 64.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Current Streak",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppColors.AccentOrange,
            )
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFFFE0B2)),
                shadowElevation = 2.dp,
            ) {
                Text(
                    text = "Best Streak: ${streakInfo.bestStreak}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextMutedBrown,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            Spacer(modifier = Modifier.weight(2f))

            // 7-day row container
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    for (i in 0 until 7) {
                        val isPastOrToday = i <= todayWeekdayIndex
                        val isToday = i == todayWeekdayIndex
                        val daysAgo = todayWeekdayIndex - i
                        val isPlayed = isPastOrToday && if (hasPlayedToday) {
                            daysAgo < streakInfo.currentStreak
                        } else {
                            daysAgo in 1..streakInfo.currentStreak
                        }
                        val isGiftDay = i == 6

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = dayLabels[i],
                                fontSize = 13.sp,
                                fontWeight = if (isToday) FontWeight.Black else FontWeight.SemiBold,
                                color = if (isToday) AppColors.AccentOrange else AppColors.TextMutedBrown,
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            when {
                                isGiftDay && !isPlayed -> {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFFF3E0))
                                            .then(
                                                if (isToday) {
                                                    Modifier.border(1.5.dp, AppColors.AccentOrange, CircleShape)
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(text = "🎁", fontSize = 20.sp)
                                    }
                                }
                                isPlayed -> {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .shadow(
                                                elevation = 4.dp,
                                                shape = CircleShape,
                                                ambientColor = AppColors.AccentOrange,
                                                spotColor = AppColors.AccentOrange,
                                            )
                                            .clip(CircleShape)
                                            .background(AppColors.AccentOrange),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Pets,
                                            contentDescription = "Played",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                else -> {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isToday) Color(0xFFF3ECE4) else Color(0xFFE8E1DA)
                                            )
                                            .then(
                                                if (isToday) {
                                                    Modifier.border(1.5.dp, AppColors.AccentOrange, CircleShape)
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Pets,
                                            contentDescription = "Unplayed",
                                            tint = if (isToday) {
                                                Color(0xFFFFB74D).copy(alpha = 0.85f)
                                            } else {
                                                Color(0xFFAFA398)
                                            },
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(3f))

            Button(
                onClick = { onPlayLevel(currentLevel) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.AccentOrange,
                    contentColor = Color.White,
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
            ) {
                Text(
                    text = if (hasPlayedToday) "Continue Level $currentLevel" else "Play Level $currentLevel",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isDailyUnlocked) {
                OutlinedButton(
                    onClick = onOpenDaily,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFFFB74D)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.TextBrown),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = AppColors.AccentOrange,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Daily Challenge",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                "🔒 Beat Level 25 to unlock Daily Challenge! (Current: Level $currentLevel/25)"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFE0E0E0)),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF9E9E9E)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Daily Challenge (Unlocks at Level 25)",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
