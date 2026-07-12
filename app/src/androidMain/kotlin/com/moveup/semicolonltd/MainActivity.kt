package com.moveup.semicolonltd

import com.moveup.semicolonltd.di.dataStore
import android.app.Activity
import android.content.Intent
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
import com.moveup.semicolonltd.presentation.common.GlobalErrorScreen
import com.moveup.semicolonltd.util.GlobalErrorManager
import com.moveup.semicolonltd.util.GlobalErrorState
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.moveup.semicolonltd.presentation.navigation.NavGraph
import com.moveup.semicolonltd.presentation.navigation.Screen
import com.moveup.semicolonltd.service.MoveUpFirebaseMessagingService
import com.moveup.semicolonltd.ui.theme.MoveUpTheme
import com.moveup.semicolonltd.util.ConnectivityObserver
import com.moveup.semicolonltd.util.NetworkConnectivityObserver
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import android.Manifest
import android.os.Build
import android.util.Log
import androidx.compose.foundation.layout.systemBarsPadding
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.moveup.semicolonltd.util.LocaleHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/** Data class to carry a pending navigation destination from a notification tap. */
data class NotificationDestination(val route: String)


class MainActivity : ComponentActivity() {

    private val globalErrorManager: GlobalErrorManager by org.koin.java.KoinJavaComponent.inject(GlobalErrorManager::class.java)

    private val userPreferencesManager: com.moveup.semicolonltd.data.local.UserPreferencesManager by org.koin.java.KoinJavaComponent.inject(com.moveup.semicolonltd.data.local.UserPreferencesManager::class.java)

    private var currentAppLanguage: String = "en"


    override fun attachBaseContext(newBase: android.content.Context) {
        val userPrefs = com.moveup.semicolonltd.data.local.UserPreferencesManager(newBase.dataStore)
        currentAppLanguage = runBlocking { userPrefs.language.first() }
        super.attachBaseContext(LocaleHelper.wrap(newBase, currentAppLanguage))
    }

    /** Holds a pending notification navigation that Compose will consume once the NavController is ready. */
    private val pendingNotificationDestination = mutableStateOf<NotificationDestination?>(null)

    // -----------------------------------------------------------------------
    // Parse intent (from cold-start or tap-while-running)
    // -----------------------------------------------------------------------
    private fun handleNotificationIntent(intent: Intent?) {
        intent ?: return
        val type         = intent.getStringExtra(MoveUpFirebaseMessagingService.EXTRA_NOTIFICATION_TYPE) 
            ?: intent.getStringExtra("type") 
            ?: return
        val matchId      = intent.getStringExtra(MoveUpFirebaseMessagingService.EXTRA_MATCH_ID) ?: ""
        val playgroundId = intent.getStringExtra(MoveUpFirebaseMessagingService.EXTRA_PLAYGROUND_ID) ?: ""

        Log.d("FCM_NAV", "Notification type=$type matchId=$matchId playgroundId=$playgroundId")

        val route = when (type) {
            "new_playground_nearby" -> {
                if (playgroundId.isNotBlank()) Screen.PlaygroundDetails.createRoute(playgroundId) else null
            }
            "new_match_nearby",
            "matches_missing_players",
            "player_joined_match",
            "match_notification",
            "new_comment" -> {
                if (matchId.isNotBlank()) Screen.MatchDetails.createRoute(matchId) else null
            }
            "post_match_review" -> {
                // Navigate to the reviews tab for that match
                if (matchId.isNotBlank()) Screen.Reviews.createRoute("match", matchId) else null
            }
            "payout_failed" -> Screen.Wallet.route
            else -> null
        }

        if (route != null) {
            pendingNotificationDestination.value = NotificationDestination(route)
        }
    }

    // -----------------------------------------------------------------------
    // Lifecycle
    // -----------------------------------------------------------------------
    @OptIn(ExperimentalPermissionsApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        androidx.compose.foundation.ComposeFoundationFlags.isNonComposedClickableEnabled = false
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Make application context available for KMP UrlOpener
        com.moveup.semicolonltd.util.AppContextHolder.appContext = applicationContext
        com.moveup.semicolonltd.util.AppContextHolder.activity = this

        // Handle cold-start notification tap
        handleNotificationIntent(intent)

        // Log FCM Token for debugging
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_DEBUG", "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            val token = task.result
            Log.d("FCM_DEBUG", "FCM Token: $token")
        })

        setContent {
            val context = LocalContext.current
            val connectivityObserver = remember { NetworkConnectivityObserver(context) }
            val errorState by globalErrorManager.state.collectAsState()
            val currentLanguage by userPreferencesManager.language.collectAsState(initial = currentAppLanguage)
            val layoutDirection = if (currentLanguage == "ar") androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr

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

            // Request Notification Permission for Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                @OptIn(ExperimentalPermissionsApi::class)
                val notificationPermissionState = rememberPermissionState(
                    permission = Manifest.permission.POST_NOTIFICATIONS
                )

                LaunchedEffect(Unit) {
                    if (!notificationPermissionState.status.isGranted) {
                        notificationPermissionState.launchPermissionRequest()
                    }
                }
            }

            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection) {
                MoveUpTheme {
                    val darkTheme = isSystemInDarkTheme()

                val view = LocalView.current
                val window = (view.context as Activity).window

                // Hoist navController here so error screen can use it
                val navController = rememberNavController()

                val destination by pendingNotificationDestination
                LaunchedEffect(destination) {
                    destination?.let { dest ->
                        // Small delay to ensure NavGraph has set its start destination
                        kotlinx.coroutines.delay(100L)
                        try {
                            navController.navigate(dest.route)
                        } catch (e: Exception) {
                            Log.e("FCM_NAV", "Failed to navigate to ${dest.route}", e)
                        }
                        pendingNotificationDestination.value = null
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize().systemBarsPadding(),
                        containerColor = Color.White
                        // Removed SnackbarHost
                    ) { paddingValues ->
                        SideEffect {
                            // Transparent system bars (status + navigation)
                            window.statusBarColor = Color.Transparent.toArgb()
                            window.navigationBarColor = Color.Transparent.toArgb()

                            // Control icon colors in status + nav bar
                            val controller = WindowCompat.getInsetsController(window, view)
                            controller.isAppearanceLightStatusBars = true
                            controller.isAppearanceLightNavigationBars = !darkTheme
                        }

                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = Color.White
                        ) {
                            // Pass the hoisted navController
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
                                        // Connectivity retry logic
                                    }
                                    else -> {}
                                }
                            },
                            onGoHome = {
                                // Clear error and navigate to Splash to re-evaluate auth
                                globalErrorManager.clearError()
                                navController.navigate(Screen.Splash.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            }
                        )
                    }
                }
                }
            }
        }
    }

    /** Called when a notification is tapped while the app is already running (foreground/background). */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }
}
