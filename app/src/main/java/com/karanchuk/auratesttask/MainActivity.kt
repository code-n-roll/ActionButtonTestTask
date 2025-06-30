package com.karanchuk.auratesttask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.karanchuk.auratesttask.feature.action.ActionRoute
import com.karanchuk.auratesttask.ui.theme.AuraTestTaskTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            AuraTestTaskTheme {
                NavGraph()
            }
        }
    }
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    Scaffold(
        modifier = Modifier,
    ) { paddingValues ->
        NavHost(
            modifier = Modifier.padding(paddingValues),
            navController = navController,
            startDestination = AuraTestTaskDestinations.TEST_SCREEN_ROUTE
        ) {
            composable(AuraTestTaskDestinations.TEST_SCREEN_ROUTE) {
                ActionRoute(vm = hiltViewModel(it))
            }
        }
    }
}

private object AuraTestTaskScreens {
    const val TEST_SCREEN = "test_screen"
}

object AuraTestTaskDestinations {
    const val TEST_SCREEN_ROUTE = AuraTestTaskScreens.TEST_SCREEN
}