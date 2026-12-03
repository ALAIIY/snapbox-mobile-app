package com.example.snapboxmobileapp.navigation

sealed class Route(val path: String, val label: String) {
    object Home : Route("home", "Home")
    object Inventory : Route("inventory", "Inventory")
    object Activities : Route("activities", "Activity")
    object Menu : Route("menu", "Menu")
}