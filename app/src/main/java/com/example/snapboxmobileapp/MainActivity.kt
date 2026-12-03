package com.example.snapboxmobileapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.snapboxmobileapp.data.local.AppDatabase
import com.example.snapboxmobileapp.data.populateSampleDataIfNeeded
import com.example.snapboxmobileapp.navigation.AppNavHost
import com.example.snapboxmobileapp.navigation.BottomNavBar
import com.example.snapboxmobileapp.navigation.ScannerSheet
import com.example.snapboxmobileapp.ui.theme.SnapBoxTheme
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // Built once, the first time it's used
    private val db by lazy {
        Room.databaseBuilder(applicationContext, AppDatabase::class.java, "snapbox.db")
            .fallbackToDestructiveMigration(true)
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch(Dispatchers.IO) {
            populateSampleDataIfNeeded(db)
        }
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
                    AppNavHost(
                        navController = navController,
                        db = db,
                        contentPadding = innerPadding
                    )
                }
                if (showScanner) {
                    ScannerSheet(onDismiss = { showScanner = false })
                }
            }
        }
    }
}