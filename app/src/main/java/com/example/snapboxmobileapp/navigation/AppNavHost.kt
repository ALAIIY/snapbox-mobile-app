package com.example.snapboxmobileapp.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.snapboxmobileapp.data.local.AppDatabase
import com.example.snapboxmobileapp.screens.ActivitiesScreen
import com.example.snapboxmobileapp.screens.CustodianScreen
import com.example.snapboxmobileapp.screens.CustodianViewModel
import com.example.snapboxmobileapp.screens.HomeScreen
import com.example.snapboxmobileapp.screens.InventoryScreen
import com.example.snapboxmobileapp.screens.InventoryViewModel
import com.example.snapboxmobileapp.screens.MenuScreen

private const val CUSTODIAN_ROUTE = "custodian"

@Composable
fun AppNavHost(
    navController: NavHostController,
    db: AppDatabase,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Route.Home.path,
        modifier = modifier
    ) {
        composable(Route.Home.path) { HomeScreen() }

        composable(Route.Inventory.path) {
            val vm: InventoryViewModel = viewModel(
                factory = viewModelFactory { initializer { InventoryViewModel(db.assetDao()) } }
            )
            InventoryScreen(
                viewModel = vm,
                onOpenCustodians = { navController.navigate(CUSTODIAN_ROUTE) },
                onAssetClick = { /* asset detail screen later */ },
                contentPadding = contentPadding
            )
        }

        composable(Route.Activities.path) { ActivitiesScreen() }
        composable(Route.Menu.path) { MenuScreen() }
        composable(CUSTODIAN_ROUTE) {
            val vm: CustodianViewModel = viewModel(
                factory = viewModelFactory { initializer { CustodianViewModel(db.holderDao()) } }
            )
            CustodianScreen(
                viewModel = vm,
                onOpenInventory = { navController.popBackStack() },
                onCustodianClick = { /* custodian detail later */ },
                contentPadding = contentPadding
            )
        }
    }
}