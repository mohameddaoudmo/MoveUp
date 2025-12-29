package com.example.moveup.ui.theme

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
import com.example.moveup.presentation.home.BackgroundWhite
import com.example.moveup.presentation.home.CardYellow
import com.example.moveup.presentation.home.PrimaryBlue
import com.example.moveup.presentation.home.TextBlack
import com.example.moveup.presentation.match_details.DangerRed
import com.example.moveup.presentation.match_details.LightBlueBg
import com.example.moveup.presentation.match_details.SurfaceBg
import com.example.moveup.presentation.match_details.TextGray
import com.example.moveup.presentation.match_details.YellowAccent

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
    primary = Color(0xFF47A1FF), // درجة أفتح قليلاً للأزرق لتناسب الخلفية السوداء
    onPrimary = Color.Black,

    secondary = LightBlueBg,
    onSecondary = Color.Black,

    background = Color(0xFF121212),
    onBackground = Color.White,

    surface = Color(0xFF1E1E1E),
    onSurface = Color.White,

    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFB0B0B0),

    error = Color(0xFFCF6679)
)

@Composable
fun MoveUpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
            // isAppearanceLightStatusBars = true means the status bar is light, so icons will be dark (black)
            // isAppearanceLightStatusBars = false means the status bar is dark, so icons will be light (white)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}