package com.example.snapboxmobileapp.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.snapboxmobileapp.ui.theme.Accent
import com.example.snapboxmobileapp.ui.theme.Border
import com.example.snapboxmobileapp.ui.theme.SurfaceColor
import com.example.snapboxmobileapp.ui.theme.TextPrimary

@Composable
fun BottomNavBar(navController: NavController, scannerOpen: Boolean, onScannerClick: () -> Unit) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    fun go(path: String) {
        navController.navigate(path) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Outer box = pill (56dp) + the part of the scanner button that sticks out above it (26dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(82.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(56.dp)
                .shadow(8.dp, RoundedCornerShape(32.dp), ambientColor = Border, spotColor = Border)
                .background(SurfaceColor, RoundedCornerShape(32.dp))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NavItem(Route.Home, currentRoute == Route.Home.path) { go(Route.Home.path) }
            NavItem(Route.Inventory, currentRoute == Route.Inventory.path) { go(Route.Inventory.path) }
            Spacer(Modifier.width(64.dp)) // gap under the scanner button
            NavItem(Route.Activities, currentRoute == Route.Activities.path) { go(Route.Activities.path) }
            NavItem(Route.Menu, currentRoute == Route.Menu.path) { go(Route.Menu.path) }
        }

        ScannerButton(
            selected = scannerOpen,
            onClick = onScannerClick,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun RowScope.NavItem(route: Route, selected: Boolean, onClick: () -> Unit) {
    val tint = if (selected) Accent else TextPrimary

    Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (selected) TextPrimary else Color.Transparent)
                .border(
                    width = if (selected) 1.dp else 0.dp,
                    color = if (selected) Accent else Color.Transparent,
                    shape = CircleShape
                )
                .clickable(onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(route.icon),
                contentDescription = route.label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = route.label,
                style = MaterialTheme.typography.bodySmall, // Inter Light Italic 8sp from your Typography
                color = tint
            )
        }
    }
}