package com.example.snapboxmobileapp.navigation

import androidx.annotation.DrawableRes
import com.example.snapboxmobileapp.R
sealed class Route(
    val path: String,
    val label: String,
    @param:DrawableRes val icon: Int
) {
    object Home : Route("home", "Home", R.drawable.ic_home)
    object Inventory : Route("inventory", "Inventory", R.drawable.ic_assets)
    object Activities : Route("activities", "Activity", R.drawable.ic_history)
    object Menu : Route("menu", "Menu", R.drawable.ic_menu)
}