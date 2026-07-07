package com.moveup.semicolonltd.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.moveup.semicolonltd.presentation.home.BackgroundWhite
import com.moveup.semicolonltd.presentation.home.PrimaryBlue
import com.moveup.semicolonltd.presentation.home.TextBlack
import com.moveup.semicolonltd.presentation.match_details.DangerRed
import com.moveup.semicolonltd.presentation.match_details.LightBlueBg
import com.moveup.semicolonltd.presentation.match_details.SurfaceBg
import com.moveup.semicolonltd.presentation.match_details.TextGray

val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = LightBlueBg,
    onPrimaryContainer = PrimaryBlue,

    secondary = LightBlueBg,
    onSecondary = TextBlack,
    secondaryContainer = LightBlueBg.copy(alpha = 0.2f),

    tertiary = TextGray,

    background = BackgroundWhite,
    onBackground = TextBlack,

    surface = Color.White,
    onSurface = TextBlack,

    surfaceVariant = SurfaceBg,
    onSurfaceVariant = TextGray,

    error = DangerRed,
    onError = Color.White,

    outline = TextGray.copy(alpha = 0.5f)
)

val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = LightBlueBg,
    onPrimaryContainer = PrimaryBlue,

    secondary = LightBlueBg,
    onSecondary = TextBlack,
    secondaryContainer = LightBlueBg.copy(alpha = 0.2f),

    tertiary = TextGray,

    background = BackgroundWhite,
    onBackground = TextBlack,

    surface = Color.White,
    onSurface = TextBlack,

    surfaceVariant = SurfaceBg,
    onSurfaceVariant = TextGray,

    error = DangerRed,
    onError = Color.White,

    outline = TextGray.copy(alpha = 0.5f)
)

@Composable
expect fun MoveUpTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
)
