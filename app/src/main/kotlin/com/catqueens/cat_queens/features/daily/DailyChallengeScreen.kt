package com.catqueens.cat_queens.features.daily

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catqueens.cat_queens.core.storage.DailyChallengeRepository
import com.catqueens.cat_queens.core.storage.GameProgress
import com.catqueens.cat_queens.core.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengeScreen(
    progress: GameProgress,
    dailyRepo: DailyChallengeRepository,
    onBackToHome: () -> Unit,
    onStartLevel: (Int) -> Unit,
) {
    BackHandler { onBackToHome() }

    val currentLevel = if (progress.highestLevelUnlocked > 0) progress.highestLevelUnlocked else progress.currentLevel
    val isUnlocked = progress.highestLevelUnlocked > 25

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.WarmCream)
            .safeDrawingPadding(),
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "Daily Challenge",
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

        if (!isUnlocked) {
            val progressVal = (currentLevel / 25f).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFECB3).copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "🔒", fontSize = 54.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Unlocks After Level 25",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = AppColors.TextDarkBrown,
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "You need to beat Level 25 in the main mode to unlock Daily Challenge!",
                    textAlign = TextAlign.Center,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TextMutedBrown,
                )

                Spacer(modifier = Modifier.height(32.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Unlock Progress",
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextBrown,
                            )
                            Text(
                                text = "Level $currentLevel / 25",
                                fontWeight = FontWeight.Black,
                                color = AppColors.AccentOrange,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { progressVal },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = AppColors.AccentOrange,
                            trackColor = Color(0xFFEFEBE9),
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { onStartLevel(currentLevel) },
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
                        text = "Continue Level $currentLevel",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(onClick = onBackToHome) {
                    Text(
                        text = "Back to Home",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.TextMutedBrown,
                    )
                }
            }
        } else {
            val challenge = remember { dailyRepo.loadTodayChallenge() }
            val bestTimeText = challenge.bestTimeSeconds?.let { sec ->
                "${sec / 60}:${(sec % 60).toString().padStart(2, '0')}"
            } ?: "None yet"

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "🗓️", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Today's Challenge",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Special daily puzzle. Sharpen your mind every day!",
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary,
                )
                Spacer(modifier = Modifier.height(32.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 4.dp,
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(text = "Level:", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Level ${challenge.levelNumber}",
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Primary,
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(text = "Best Record:", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = bestTimeText,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Primary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { onStartLevel(challenge.levelNumber) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Primary,
                        contentColor = Color.White,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                ) {
                    Text(
                        text = "Start Challenge",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
