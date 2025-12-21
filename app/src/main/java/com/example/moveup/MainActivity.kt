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
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Box
import com.example.moveup.presentation.common.GlobalErrorScreen
import com.example.moveup.util.GlobalErrorManager
import com.example.moveup.util.GlobalErrorState
import javax.inject.Inject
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

    @Inject
    lateinit var globalErrorManager: GlobalErrorManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val connectivityObserver = remember { NetworkConnectivityObserver(context) }
            val errorState by globalErrorManager.state.collectAsState()

            // Observe network connectivity
            LaunchedEffect(Unit) {
                connectivityObserver.observe().collect { status ->
                    when (status) {
                        ConnectivityObserver.Status.Lost,
                        ConnectivityObserver.Status.Unavailable -> {
                            globalErrorManager.showConnectivityError()
                        }
                        ConnectivityObserver.Status.Available -> {
                            globalErrorManager.clearError()
                        }
                        else -> {}
                    }
                }
            }

            MoveUpTheme {
                val darkTheme = isSystemInDarkTheme()

                val view = LocalView.current
                val window = (view.context as Activity).window

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.White
                        // Removed SnackbarHost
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
                            modifier = Modifier.fillMaxSize(),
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

                    // Global Error Overlay
                    if (errorState !is GlobalErrorState.None) {
                        GlobalErrorScreen(
                            isConnectivityError = errorState is GlobalErrorState.ConnectivityError,
                            onRetry = {
                                when (val state = errorState) {
                                    is GlobalErrorState.ApiError -> state.retryAction()
                                    is GlobalErrorState.ConnectivityError -> {
                                        // For connectivity, we just check if we are online?
                                        // Or we can try to reload the current screen?
                                        // Generally, if net is back, the observer would have cleared it.
                                        // If user clicks retry, maybe we just wait or double check?
                                        // We can't easily force observer to check.
                                        // But if we are truly offline, it stays.
                                        // If we want to simulate a retry, maybe just no-op or clear and let it come back?
                                        // Let's implement a "refresh" triggered by user?
                                        // For now, if it's connectivity, the observer drives it.
                                        // But users expect 'Retry' to do something.
                                        // Maybe we can expose a 'retry' generic action?
                                        // Or just leave it as is, waiting for observer.
                                        // BUT if I am in ApiError state, I have a custom action.
                                        // Use case: user has net, but server fails. Retry -> runs action.
                                    }
                                    else -> {}
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

