package com.example.moveup

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.example.moveup.presentation.navigation.NavGraph
import com.example.moveup.ui.theme.MoveUpTheme
import com.example.moveup.util.ConnectivityObserver
import com.example.moveup.util.NetworkConnectivityObserver
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val connectivityObserver = remember { NetworkConnectivityObserver(context) }
            var networkStatus by remember { mutableStateOf(ConnectivityObserver.Status.Available) }
            val snackbarHostState = remember { SnackbarHostState() }

            // Observe network connectivity
            LaunchedEffect(Unit) {
                connectivityObserver.observe().collect { status ->
                    networkStatus = status
                    
                    when (status) {
                        ConnectivityObserver.Status.Lost,
                        ConnectivityObserver.Status.Unavailable -> {
                            snackbarHostState.showSnackbar(
                                message = "No internet connection",
                                withDismissAction = false
                            )
                        }
                        ConnectivityObserver.Status.Available -> {
                            snackbarHostState.currentSnackbarData?.dismiss()
                        }
                        else -> { /* Do nothing for Losing state */ }
                    }
                }
            }

            MoveUpTheme {
                val darkTheme = isSystemInDarkTheme()

                val view = LocalView.current
                val window = (view.context as Activity).window

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.White,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { snackbarData ->
                            Snackbar(
                                snackbarData = snackbarData,
                                containerColor = Color(0xFFFF5252), // Red for error
                                contentColor = Color.White
                            )
                        }
                    }
                ) { paddingValues ->
                    SideEffect {
                        // Transparent system bars (status + navigation)
                        window.statusBarColor = Color.Transparent.toArgb()
                        window.navigationBarColor = Color.Transparent.toArgb()

                        // Control icon colors in status + nav bar
                        val controller = WindowCompat.getInsetsController(window, view)
                        controller.isAppearanceLightStatusBars = !darkTheme
                        controller.isAppearanceLightNavigationBars = !darkTheme
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        color = Color.White
                    ) {
                        // Force status bar to be transparent with dark icons
                        val systemUiController = rememberSystemUiController()
                        val useDarkIcons = true

                        SideEffect {
                            systemUiController.setSystemBarsColor(
                                color = Color.Transparent,
                                darkIcons = useDarkIcons
                            )
                        }

                        val navController = rememberNavController()
                        NavGraph(navController = navController)
                    }
                }
            }
        }
    }
}
