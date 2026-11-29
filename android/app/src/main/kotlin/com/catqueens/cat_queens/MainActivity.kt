package com.catqueens.cat_queens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.catqueens.cat_queens.core.audio.SoundService
import com.catqueens.cat_queens.core.storage.DailyChallengeRepository
import com.catqueens.cat_queens.core.storage.LocalProgressRepository
import com.catqueens.cat_queens.core.storage.ProfileRepository
import com.catqueens.cat_queens.core.storage.SettingsRepository
import com.catqueens.cat_queens.core.storage.SharedPreferencesStorageService
import com.catqueens.cat_queens.core.storage.StreakRepository
import com.catqueens.cat_queens.core.theme.AppColors
import com.catqueens.cat_queens.features.daily.DailyChallengeScreen
import com.catqueens.cat_queens.features.game.GameScreen
import com.catqueens.cat_queens.features.home.HomeScreen
import com.catqueens.cat_queens.features.profile.ProfileScreen
import com.catqueens.cat_queens.features.settings.SettingsScreen
import com.catqueens.cat_queens.features.splash.SplashScreen
import com.catqueens.cat_queens.features.streak.StreakScreen

sealed interface AppRoute {
    data object Splash : AppRoute
    data object Home : AppRoute
    data class Game(val level: Int) : AppRoute
    data object Profile : AppRoute
    data object Streak : AppRoute
    data object Daily : AppRoute
    data object Settings : AppRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val storage = SharedPreferencesStorageService(this)
        val settingsRepo = SettingsRepository(storage)
        val progressRepo = LocalProgressRepository(storage)
        val profileRepo = ProfileRepository(storage)
        val streakRepo = StreakRepository(storage)
        val dailyRepo = DailyChallengeRepository(storage)

        SoundService.init(this)
        SoundService.startBgm()

        setContent {
            CatQueensApp(
                progressRepo = progressRepo,
                profileRepo = profileRepo,
                streakRepo = streakRepo,
                dailyRepo = dailyRepo,
                settingsRepo = settingsRepo,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (SoundService.isMusicEnabled) {
            SoundService.startBgm()
        }
    }

    override fun onPause() {
        SoundService.pauseBgm()
        super.onPause()
    }

    override fun onDestroy() {
        SoundService.release()
        super.onDestroy()
    }
}

@Composable
fun CatQueensApp(
    progressRepo: LocalProgressRepository,
    profileRepo: ProfileRepository,
    streakRepo: StreakRepository,
    dailyRepo: DailyChallengeRepository,
    settingsRepo: SettingsRepository,
) {
    var route by remember { mutableStateOf<AppRoute>(AppRoute.Splash) }
    val snackbarHostState = remember { SnackbarHostState() }
    val progress by progressRepo.progressFlow.collectAsState()
    val streakInfo by streakRepo.streakFlow.collectAsState()

    val colorScheme = lightColorScheme(
        primary = AppColors.Primary,
        surface = AppColors.Background,
        background = AppColors.Background,
    )

    MaterialTheme(colorScheme = colorScheme) {
        Scaffold(
            containerColor = AppColors.Background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = AppColors.TextDarkBrown,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(12.dp),
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (val current = route) {
                    AppRoute.Splash -> SplashScreen(
                        onFinished = { route = AppRoute.Home },
                    )
                    AppRoute.Home -> HomeScreen(
                        progress = progress,
                        streakInfo = streakInfo,
                        snackbarHostState = snackbarHostState,
                        onOpenProfile = { route = AppRoute.Profile },
                        onOpenStreak = { route = AppRoute.Streak },
                        onOpenSettings = { route = AppRoute.Settings },
                        onPlayLevel = { level -> route = AppRoute.Game(level) },
                        onOpenDaily = { route = AppRoute.Daily },
                    )
                    is AppRoute.Game -> GameScreen(
                        initialLevel = current.level,
                        progressRepo = progressRepo,
                        streakRepo = streakRepo,
                        settingsRepo = settingsRepo,
                        snackbarHostState = snackbarHostState,
                        onBackToHome = { route = AppRoute.Home },
                    )
                    AppRoute.Profile -> ProfileScreen(
                        profileRepo = profileRepo,
                        snackbarHostState = snackbarHostState,
                        onBackToHome = { route = AppRoute.Home },
                    )
                    AppRoute.Streak -> StreakScreen(
                        streakInfo = streakInfo,
                        progress = progress,
                        snackbarHostState = snackbarHostState,
                        onBackToHome = { route = AppRoute.Home },
                        onPlayLevel = { level -> route = AppRoute.Game(level) },
                        onOpenDaily = { route = AppRoute.Daily },
                    )
                    AppRoute.Daily -> DailyChallengeScreen(
                        progress = progress,
                        dailyRepo = dailyRepo,
                        onBackToHome = { route = AppRoute.Home },
                        onStartLevel = { level -> route = AppRoute.Game(level) },
                    )
                    AppRoute.Settings -> SettingsScreen(
                        settingsRepo = settingsRepo,
                        onBackToHome = { route = AppRoute.Home },
                    )
                }
            }
        }
    }
}
