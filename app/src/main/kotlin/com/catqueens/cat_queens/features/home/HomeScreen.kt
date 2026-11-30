package com.catqueens.cat_queens.features.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.catqueens.cat_queens.core.audio.SoundService
import com.catqueens.cat_queens.core.storage.GameProgress
import com.catqueens.cat_queens.core.storage.StreakInfo
import com.catqueens.cat_queens.core.theme.AppColors
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    progress: GameProgress,
    streakInfo: StreakInfo,
    snackbarHostState: SnackbarHostState,
    onOpenProfile: () -> Unit,
    onOpenStreak: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayLevel: (Int) -> Unit,
    onOpenDaily: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val currentLevel = if (progress.highestLevelUnlocked > 0) progress.highestLevelUnlocked else progress.currentLevel
    val isDailyUnlocked = progress.highestLevelUnlocked > 25

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Profile Button
            Box(
                modifier = Modifier
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable {
                        SoundService.playClick()
                        onOpenProfile()
                    }
                    .padding(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Profile",
                    tint = AppColors.Primary,
                    modifier = Modifier.size(28.dp),
                )
            }

            // Streak Pill
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        SoundService.playClick()
                        onOpenStreak()
                    },
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "🧶", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${streakInfo.currentStreak}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Primary,
                    )
                }
            }

            // Settings Button
            Box(
                modifier = Modifier
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable {
                        SoundService.playClick()
                        onOpenSettings()
                    }
                    .padding(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = AppColors.TextPrimary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        Spacer(modifier = Modifier.weight(2f))

        // Game Title & Cat Logo
        Text(text = "👑", fontSize = 48.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "CatQueens",
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.2.sp,
            color = AppColors.TextPrimary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Cozy Cat Puzzle",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextSecondary,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "🐱", fontSize = 90.sp)

        Spacer(modifier = Modifier.weight(3f))

        // Primary Play Button
        Button(
            onClick = {
                SoundService.playClick()
                onPlayLevel(currentLevel)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Primary,
                contentColor = Color.White,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
        ) {
            Text(
                text = "Level $currentLevel",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Daily Challenge Button
        if (isDailyUnlocked) {
            Button(
                onClick = {
                    SoundService.playClick()
                    onOpenDaily()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = AppColors.TextPrimary,
                ),
                border = BorderStroke(1.5.dp, Color(0xFFE0E0E0)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = AppColors.Primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Daily Challenge",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Button(
                onClick = {
                    SoundService.playError()
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            "🔒 Beat Level 25 to unlock Daily Challenge! (Current: Level $currentLevel/25)"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEBE5DF),
                    contentColor = Color(0xFF757575),
                ),
                border = BorderStroke(1.5.dp, Color(0xFFE0E0E0)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Daily Challenge",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
