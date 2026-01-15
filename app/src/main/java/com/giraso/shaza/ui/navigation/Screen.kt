package com.giraso.shaza.ui.navigation

import com.giraso.shaza.R

sealed class Screen(val route: String, val title: String, val  icon: Int ) {
    object Dashboard : Screen("dashboard", "Dashboard", R.drawable.dashboard)
    object Garments : Screen("garments", "Vêtements", R.drawable.inventory)
    object GarmentsAdd : Screen("garments/add", "Ajouter Vêtement", R.drawable.inventory)
    object Rentals : Screen("rentals", "Locations", R.drawable.history)
    object Clients : Screen("clients", "Clients", R.drawable.people)
    object Settings : Screen("settings", "Paramètres", R.drawable.gear)
    
    // Edit routes with parameters
    companion object {
        const val GARMENT_EDIT = "garments/edit/{uuid}"
        const val CLIENT_EDIT = "clients/edit/{uuid}"
        const val RENTAL_EDIT = "rentals/edit/{uuid}"
        const val RENTAL_RETURN = "rentals/return/{uuid}"
        
        fun garmentEdit(uuid: String) = "garments/edit/$uuid"
        fun clientEdit(uuid: String) = "clients/edit/$uuid"
        fun rentalEdit(uuid: String) = "rentals/edit/$uuid"
        fun rentalReturn(uuid: String) = "rentals/return/$uuid"
    }
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Garments,
    Screen.Rentals,
    Screen.Clients,
    Screen.Settings
)
