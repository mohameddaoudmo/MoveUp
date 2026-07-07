package com.moveup.semicolonltd.presentation.splash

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
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToHome: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToPlayerHome: () -> Unit,
    onNavigateToManagerHome: () -> Unit,
    viewModel: SplashViewModel = org.koin.compose.viewmodel.koinViewModel()
) {
    // State to control the animation trigger
    var startAnimation by remember { mutableStateOf(false) }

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
        Column(
            horizontalAlignment = Alignment.End, 
            verticalArrangement = Arrangement.Center
        ) {
            
            // 1. The "UP" Animation Component
            AnimatedVisibility(
                visible = startAnimation,
                enter = slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth + 1000 }, 
                    animationSpec = tween(durationMillis = 800)
                )
            ) {
                Image(painter = painterResource(Res.drawable.up), contentDescription = "")
            }

            // 2. The "MOVE" Static Component
            MoveLogo()
        }
    }
}

@Composable
fun MoveLogo() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painter = painterResource(Res.drawable.moveup), contentDescription = "", modifier = Modifier.padding(horizontal = 2.dp))
    }
}
