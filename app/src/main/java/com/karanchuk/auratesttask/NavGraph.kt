package com.karanchuk.auratesttask

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.karanchuk.auratesttask.feature.action.ActionRoute

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    Scaffold(
        modifier = Modifier,
    ) { paddingValues ->
        NavHost(
            modifier = Modifier.padding(paddingValues),
            navController = navController,
            startDestination = AuraTestTaskDestinations.ACTION_SCREEN_ROUTE
        ) {
            composable(
                route = AuraTestTaskDestinations.ACTION_SCREEN_ROUTE,
                arguments = listOf(navArgument(name = "isOpenContactChooser") { defaultValue = false })
            ) {
                ActionRoute(
                    vm = hiltViewModel(it),
                    navController = navController,
                    arguments = it.arguments
                )
            }
        }
    }
}

private object AuraTestTaskScreens {
    const val ACTION_SCREEN = "action_screen"
}

object AuraTestTaskDestinations {
    const val ACTION_SCREEN_ROUTE = AuraTestTaskScreens.ACTION_SCREEN
}

object ActionScreenDestinationArgs {
    const val IS_OPEN_CONTACT_CHOOSER = "isOpenContactChooser"
}