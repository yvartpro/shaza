package com.giraso.shaza.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.giraso.shaza.ui.screens.SettingsScreen
import com.giraso.shaza.ui.screens.clients.ClientsScreen
import com.giraso.shaza.ui.screens.dashboard.DashboardScreen
import com.giraso.shaza.ui.screens.garments.GarmentAddScreen
import com.giraso.shaza.ui.screens.garments.GarmentsScreen
import com.giraso.shaza.ui.screens.rentals.RentalsScreen

@Composable
fun ShazaNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Dashboard.route) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }
        composable(Screen.Garments.route) {
            GarmentsScreen(navController = navController)
        }
        composable(Screen.GarmentsAdd.route) {
            GarmentAddScreen(navController = navController)
        }
        composable(Screen.Rentals.route) {
            RentalsScreen(navController = navController)
        }
        composable("rentals/add") {
            com.giraso.shaza.ui.screens.rentals.RentalAddScreen(navController = navController)
        }
        composable(Screen.Clients.route) {
            ClientsScreen(navController = navController)
        }
        composable("clients/add") {
            com.giraso.shaza.ui.screens.clients.ClientAddScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
        
        // Edit routes
        composable(
            route = Screen.GARMENT_EDIT,
            arguments = listOf(navArgument("uuid") { type = NavType.StringType })
        ) { backStackEntry ->
            val uuid = backStackEntry.arguments?.getString("uuid") ?: ""
            com.giraso.shaza.ui.screens.garments.GarmentEditScreen(
                navController = navController,
                garmentUuid = uuid
            )
        }
        
        composable(
            route = Screen.CLIENT_EDIT,
            arguments = listOf(navArgument("uuid") { type = NavType.StringType })
        ) { backStackEntry ->
            val uuid = backStackEntry.arguments?.getString("uuid") ?: ""
            com.giraso.shaza.ui.screens.clients.ClientDetailsScreen(
                navController = navController,
                clientUuid = uuid
            )
        }
        
        composable(
            route = Screen.RENTAL_EDIT,
            arguments = listOf(navArgument("uuid") { type = NavType.StringType })
        ) { backStackEntry ->
            val uuid = backStackEntry.arguments?.getString("uuid") ?: ""
            com.giraso.shaza.ui.screens.rentals.RentalEditScreen(
                navController = navController,
                rentalUuid = uuid
            )
        }
        
        composable(
            route = Screen.RENTAL_RETURN,
            arguments = listOf(navArgument("uuid") { type = NavType.StringType })
        ) { backStackEntry ->
            val uuid = backStackEntry.arguments?.getString("uuid") ?: ""
            com.giraso.shaza.ui.screens.rentals.RentalReturnScreen(
                navController = navController,
                rentalUuid = uuid
            )
        }
    }
}
