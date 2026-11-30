package com.catqueens.cat_queens.features.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catqueens.cat_queens.core.theme.AppColors
import kotlinx.coroutines.delay

private val SPLASH_QUOTES = listOf(
    "You will win!",
    "Patience brings victory.",
    "Cats always lead the way.",
    "Keep trying, success will come.",
    "Every move is a discovery.",
)

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    val quote = remember { SPLASH_QUOTES.random() }

    LaunchedEffect(Unit) {
        delay(2000L)
        onFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Text(
                text = quote,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = "- CatQueens",
                fontSize = 14.sp,
                color = AppColors.TextSecondary,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        LinearProgressIndicator(
            progress = { 0.6f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = AppColors.ProgressFill,
            trackColor = AppColors.ProgressBg,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Icon(
            imageVector = Icons.Rounded.Pets,
            contentDescription = "Cat Paw",
            tint = AppColors.CatHead,
            modifier = Modifier.size(48.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Icon(
            imageVector = Icons.Rounded.Gamepad,
            contentDescription = "CatQueens Logo",
            tint = AppColors.Logo,
            modifier = Modifier.size(96.dp),
        )

        Spacer(modifier = Modifier.height(48.dp))
    }
}
