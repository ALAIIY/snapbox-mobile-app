package com.example.snapboxmobileapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.snapboxmobileapp.screens.ActivitiesScreen
import com.example.snapboxmobileapp.screens.CustodianScreen
import com.example.snapboxmobileapp.screens.HomeScreen
import com.example.snapboxmobileapp.screens.InventoryScreen
import com.example.snapboxmobileapp.screens.MenuScreen

@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Route.Home.path,
        modifier = modifier
    ) {
        composable(Route.Home.path) { HomeScreen() }
        composable(Route.Inventory.path) { InventoryScreen() }
        composable(Route.Activities.path) { ActivitiesScreen() }
        composable(Route.Menu.path) { MenuScreen() }
        composable("custodian") { CustodianScreen() }
    }
}