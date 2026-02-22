package com.moveup.semicolonltd.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.moveup.semicolonltd.presentation.home.BackgroundWhite
import com.moveup.semicolonltd.presentation.home.CardYellow
import com.moveup.semicolonltd.presentation.home.PrimaryBlue
import com.moveup.semicolonltd.presentation.home.TextBlack
import com.moveup.semicolonltd.presentation.match_details.DangerRed
import com.moveup.semicolonltd.presentation.match_details.LightBlueBg
import com.moveup.semicolonltd.presentation.match_details.SurfaceBg
import com.moveup.semicolonltd.presentation.match_details.TextGray
import com.moveup.semicolonltd.presentation.match_details.YellowAccent

private val LightColorScheme = lightColorScheme(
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

    surfaceVariant = SurfaceBg, // مفيد جداً لخلفية الـ Cards
    onSurfaceVariant = TextGray,

    error = DangerRed,
    onError = Color.White,

    outline = TextGray.copy(alpha = 0.5f) // للحدود (Borders)
)
private val DarkColorScheme = darkColorScheme(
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
fun MoveUpTheme(
    darkTheme: Boolean = false, // Always light mode
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Since dark mode now uses light colors (same as light mode),
            // we always want dark icons in the status bar.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
