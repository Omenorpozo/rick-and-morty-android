package com.omar.rick_and_morty.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.omar.ui_common.navigation.AppRoute
import com.omar.ui_detail.screen.DetailRoute
import com.omar.ui_home.screen.HomeRoute

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Home
    ) {
        composable<AppRoute.Home> {
            HomeRoute(
                onCharacterClick = { characterId ->
                    navController.navigate(AppRoute.CharacterDetail(characterId = characterId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.CharacterDetail> { backStackEntry ->
            DetailRoute(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}