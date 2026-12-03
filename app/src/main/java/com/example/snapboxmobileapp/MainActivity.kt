package com.example.snapboxmobileapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.snapboxmobileapp.navigation.AppNavHost
import com.example.snapboxmobileapp.navigation.BottomNavBar
import com.example.snapboxmobileapp.ui.theme.SnapBoxTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.snapboxmobileapp.navigation.ScannerSheet


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SnapBoxTheme {
                val navController = rememberNavController()
                var showScanner by remember { mutableStateOf(false) }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        BottomNavBar(
                            navController = navController,
                            scannerOpen = showScanner,
                            onScannerClick = { showScanner = true }
                        )
                    }
                ) { innerPadding ->
                    AppNavHost(navController, Modifier.padding(innerPadding))
                }
                if (showScanner) {
                    ScannerSheet(onDismiss = { showScanner = false })
                }
            }
        }
    }
}
