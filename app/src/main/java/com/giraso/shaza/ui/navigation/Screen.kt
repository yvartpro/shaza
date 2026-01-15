package com.giraso.shaza.ui.navigation

import com.giraso.shaza.R

sealed class Screen(val route: String, val title: String, val  icon: Int ) {
    object Dashboard : Screen("dashboard", "Dashboard", R.drawable.dashboard)
    object Garments : Screen("garments", "Vêtements", R.drawable.inventory)
    object GarmentsAdd : Screen("garments/add", "Ajouter Vêtement", R.drawable.inventory)
    object Rentals : Screen("rentals", "Locations", R.drawable.history)
    object Clients : Screen("clients", "Clients", R.drawable.people)
    object Settings : Screen("settings", "Paramètres", R.drawable.gear)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Garments,
    Screen.Rentals,
    Screen.Clients,
    Screen.Settings
)
