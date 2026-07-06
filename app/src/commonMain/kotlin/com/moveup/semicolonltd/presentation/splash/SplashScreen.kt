package com.moveup.semicolonltd.presentation.splash

import android.content.res.Configuration
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun SplashScreen(
    onNavigateToHome: (String) -> Unit, // Changed to accept role/route logic or just generic callback
    onNavigateToLogin: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToPlayerHome: () -> Unit,
    onNavigateToManagerHome: () -> Unit,
    viewModel: SplashViewModel = org.koin.compose.viewmodel.koinViewModel()
) {
    // State to control the animation trigger
    var startAnimation by remember { mutableStateOf(false) }

    val savedLanguage by viewModel.savedLanguage.collectAsState()
    val context = LocalContext.current

    // Apply saved locale on startup
    LaunchedEffect(savedLanguage) {
        if (savedLanguage.isNotEmpty()) {
            val locale = Locale(savedLanguage)
            Locale.setDefault(locale)
            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        }
    }

    // Trigger the animation after a very short delay when the screen loads
    LaunchedEffect(Unit) {
        delay(300) // Optional small delay before animation starts
        startAnimation = true

        // Wait for animation AND check auth state
        delay(1500) // Ensure animation finishes
        viewModel.checkAuthState()
    }
    
    // Observer navigation events
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
             when(event) {
                 is SplashViewModel.SplashEvent.NavigateToOnboarding -> onNavigateToOnboarding()
                 is SplashViewModel.SplashEvent.NavigateToLogin -> onNavigateToLogin()
                 is SplashViewModel.SplashEvent.NavigateToPlayerHome -> onNavigateToPlayerHome()
                 is SplashViewModel.SplashEvent.NavigateToManagerHome -> onNavigateToManagerHome()
                 else -> onNavigateToLogin()
             }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)) // Light gray/white background
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        // We use a Column to stack "UP" on top of "MOVE"
        // We align End so the right side of UP aligns with the right side of MOVE
        Column(
            horizontalAlignment = Alignment.End, 
            verticalArrangement = Arrangement.Center
        ) {
            
            // ---------------------------------------------------------
            // 1. The "UP" Animation Component
            // ---------------------------------------------------------
            AnimatedVisibility(
                visible = startAnimation,
                enter = slideInHorizontally(
                    // Start from the full screen width to the right (off-screen)
                    initialOffsetX = { fullWidth -> fullWidth + 1000 }, 
                    animationSpec = tween(durationMillis = 800) // Animation speed
                )
            ) {
                // REPLACE THE LINE BELOW WITH YOUR IMAGE:
                // Image(painter = painterResource( Res.drawable.up_logo), contentDescription = "Up")
                
                // For this demo, I am rendering a fake "UP" text to match your screenshot
                Image(painter = painterResource(Res.drawable.up), contentDescription = "")
//                Text(
//                    text = "UP",
//                    fontSize = 60.sp,
//                    fontWeight = FontWeight.Black,
//                    fontStyle = FontStyle.Italic,
//                    color = Color.Black,
//                    modifier = Modifier.padding(bottom = 8.dp) // Space between UP and MOVE
//                )
            }

            // ---------------------------------------------------------
            // 2. The "MOVE" Static Component
            // ---------------------------------------------------------
            
            // REPLACE THE COMPOSABLE BELOW WITH YOUR IMAGE:
            // Image(painter = painterResource( Res.drawable.move_logo), contentDescription = "Move")

            // For this demo, I am creating the Move logo styling manually
            MoveLogo()
        }
    }
}

// -----------------------------------------------------------------------
// Helper Composable to draw the "MOVE" logo manually for this demo.
// You can remove this function if you are using a real PNG/SVG Image.
// -----------------------------------------------------------------------
@Composable
fun MoveLogo() {
    val moveBlue = Color(0xFF007AFF)

    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painter = painterResource(Res.drawable.moveup), contentDescription = "", modifier = Modifier.padding(horizontal = 2.dp))
//        // The Blue Box with "MO"
//        Box(
//            modifier = Modifier
//                .background(moveBlue)
//                .padding(horizontal = 8.dp, vertical = 4.dp)
//        )
//        {
//            Text(
//                text = "MO",
//                fontSize = 60.sp,
//                fontWeight = FontWeight.Black,
//                fontStyle = FontStyle.Italic,
//                color = Color.White
//            )
//        }
        
//        Spacer(modifier = Modifier.width(4.dp))
//
//        // The Black text "VE"
//        Text(
//            text = "VE",
//            fontSize = 60.sp,
//            fontWeight = FontWeight.Black,
//            fontStyle = FontStyle.Italic,
//            color = Color.Black
//        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    // Mocking checks if possible or just ignoring for preview
    // SplashScreen( ... ) - difficult to preview with Hilt ViewModel
}



