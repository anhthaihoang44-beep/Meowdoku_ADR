package com.catqueens.cat_queens.features.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pattern
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catqueens.cat_queens.core.audio.SoundService
import com.catqueens.cat_queens.core.storage.SettingsRepository
import com.catqueens.cat_queens.core.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsRepo: SettingsRepository,
    onBackToHome: () -> Unit,
) {
    BackHandler { onBackToHome() }

    val settings by settingsRepo.settingsFlow.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .safeDrawingPadding(),
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "Settings",
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackToHome) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = AppColors.TextPrimary,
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            SettingsSwitchCard(
                label = "Background Music",
                subtitle = "Relaxing ambient melodies",
                icon = Icons.Rounded.MusicNote,
                checked = settings.musicEnabled,
                onCheckedChange = {
                    settingsRepo.setMusicEnabled(it)
                    SoundService.playClick()
                },
            )
            SettingsSwitchCard(
                label = "Sound Effects",
                subtitle = "Tap, pop & victory sounds",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                checked = settings.sfxEnabled,
                onCheckedChange = {
                    settingsRepo.setSfxEnabled(it)
                    SoundService.playClick()
                },
            )
            SettingsSwitchCard(
                label = "Cat Voices",
                subtitle = "Cute meows when placing cats",
                icon = Icons.Rounded.Pets,
                checked = settings.catVoiceEnabled,
                onCheckedChange = {
                    settingsRepo.setCatVoiceEnabled(it)
                    SoundService.playClick()
                },
            )
            SettingsSwitchCard(
                label = "Haptic Feedback",
                subtitle = "Subtle vibrations on interaction",
                icon = Icons.Rounded.Vibration,
                checked = settings.hapticEnabled,
                onCheckedChange = {
                    settingsRepo.setHapticEnabled(it)
                    SoundService.playClick()
                },
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            SettingsSwitchCard(
                label = "Pattern Mode",
                subtitle = "Colorblind friendly region patterns",
                icon = Icons.Rounded.Pattern,
                checked = settings.patternMode,
                onCheckedChange = {
                    settingsRepo.setPatternMode(it)
                    SoundService.playClick()
                },
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "CatQueens v1.0.0 • Cozy Puzzle",
                fontSize = 13.sp,
                color = Color(0xFF9E9E9E),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun SettingsSwitchCard(
    label: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppColors.Primary,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AppColors.Primary,
                ),
            )
        }
    }
}
