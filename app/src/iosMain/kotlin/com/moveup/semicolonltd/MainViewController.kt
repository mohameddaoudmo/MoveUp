package com.moveup.semicolonltd

import androidx.compose.ui.window.ComposeUIViewController
import com.moveup.semicolonltd.presentation.navigation.NavGraph
import androidx.navigation.compose.rememberNavController

import org.koin.core.context.GlobalContext

fun MainViewController() = ComposeUIViewController {
    if (GlobalContext.getOrNull() == null) {
        com.moveup.semicolonltd.di.initKoin()
    }
    val navController = rememberNavController()
    NavGraph(navController = navController)
}
