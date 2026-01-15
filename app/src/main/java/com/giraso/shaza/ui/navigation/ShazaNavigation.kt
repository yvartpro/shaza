package com.giraso.shaza.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
    }
}
