package com.moveup.semicolonltd

import androidx.compose.ui.window.ComposeUIViewController
import com.moveup.semicolonltd.presentation.navigation.NavGraph
import androidx.navigation.compose.rememberNavController

fun MainViewController() = ComposeUIViewController {
    com.moveup.semicolonltd.di.initKoin()
    val navController = rememberNavController()
    NavGraph(navController = navController)
}
