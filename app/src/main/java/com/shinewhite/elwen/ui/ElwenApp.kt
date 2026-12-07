package com.shinewhite.elwen.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shinewhite.elwen.ui.components.GlassBottomBar
import com.shinewhite.elwen.ui.screens.navigation.ElwenNavHost
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.Green900
import com.shinewhite.elwen.ui.theme.Green950
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun ElwenApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val hazeState = rememberHazeState()

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .background(Brush.verticalGradient(listOf(Green950, Green900)))
        ) {
            ElwenNavHost(navController = navController)
        }
        GlassBottomBar(
            currentRoute = currentRoute,
            hazeState = hazeState,
            onItemClick = { destination ->
                navController.navigate(destination.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    horizontal = ElwenDimens.bottomBarOuterPadding,
                    vertical = ElwenDimens.bottomBarOuterPadding
                )
        )
    }
}