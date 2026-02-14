package com.tarun.eventfinder.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.tarun.eventfinder.ui.details.EventDetailsScreen
import com.tarun.eventfinder.ui.details.EventDetailsViewModel
import com.tarun.eventfinder.ui.home.HomeScreen
import com.tarun.eventfinder.ui.search.SearchScreen
import com.tarun.eventfinder.ui.search.SearchViewModel
import com.tarun.eventfinder.ui.splash.SplashScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    val searchViewModel: SearchViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") { SplashScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("search") { SearchScreen(navController, searchViewModel) }

        composable("details/{eventId}") { backStack ->
            val id = backStack.arguments?.getString("eventId") ?: ""
            val viewModel: EventDetailsViewModel = viewModel()

            EventDetailsScreen(
                eventId = id,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
